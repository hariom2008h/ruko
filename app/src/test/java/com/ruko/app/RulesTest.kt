package com.ruko.app

import com.ruko.app.core.Detection
import com.ruko.app.core.Detection.Kind
import com.ruko.app.core.RuleSet
import com.ruko.app.core.RulesVerifier
import com.ruko.app.core.TargetApp
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for the signed rules file, its signature and the report's pager hint. */
class RulesTest {

    private val good = """
        # a comment
        version 3

        youtube player new_pager
        youtube player new_pager
        instagram safe direct_thread
        snapchat player spotlight_feed
    """.trimIndent()

    @Test
    fun goodFileIsParsed() {
        val rules = RuleSet.parse(good)!!
        assertEquals(3, rules.version)
        assertEquals(listOf("new_pager"), rules.playerIds[TargetApp.YOUTUBE])
        assertEquals(listOf("direct_thread"), rules.safeIds[TargetApp.INSTAGRAM])
        assertEquals(listOf("spotlight_feed"), rules.playerIds[TargetApp.SNAPCHAT])
        assertNull(rules.safeIds[TargetApp.YOUTUBE])
    }

    @Test
    fun oneWrongLineRefusesTheWholeFile() {
        assertNull(RuleSet.parse("youtube player new_pager"))
        assertNull(RuleSet.parse("version 0\nyoutube player new_pager"))
        assertNull(RuleSet.parse("version x\nyoutube player new_pager"))
        assertNull(RuleSet.parse("version 1\nversion 2"))
        assertNull(RuleSet.parse("version 1\ntiktok player new_pager"))
        assertNull(RuleSet.parse("version 1\nyoutube remove reel_recycler"))
        assertNull(RuleSet.parse("version 1\nyoutube player abc"))
        assertNull(RuleSet.parse("version 1\nyoutube player Bad-Id!"))
        assertNull(RuleSet.parse("version 1\nyoutube player new_pager extra"))
        assertNotNull(RuleSet.parse("version 1"))
    }

    @Test
    fun tooManyIdsAreRefused() {
        val many = (1..RuleSet.MAX_PER_LIST + 1).joinToString("\n") { "youtube player pager_$it" }
        assertNull(RuleSet.parse("version 1\n$many"))
        val enough = (1..RuleSet.MAX_PER_LIST).joinToString("\n") { "youtube player pager_$it" }
        assertNotNull(RuleSet.parse("version 1\n$enough"))
    }

    @Test
    fun extraSafeIdsStopAPause() {
        val id = "com.google.android.youtube:id/story_card"
        assertEquals(Kind.OTHER, Detection.classify(TargetApp.YOUTUBE, id, ""))
        assertEquals(Kind.SAFE, Detection.classify(TargetApp.YOUTUBE, id, "", extraSafeIds = listOf("story_card")))
    }

    @Test
    fun extraSafeIdsBeatExtraPlayerIds() {
        val id = "com.google.android.youtube:id/story_pager"
        val kind = Detection.classify(TargetApp.YOUTUBE, id, "", extraPlayerIds = listOf("pager"), extraSafeIds = listOf("story_"))
        assertEquals(Kind.SAFE, kind)
    }

    @Test
    fun rulesCanNeverTurnABuiltInSafeScreenIntoAPlayer() {
        val id = "com.instagram.android:id/direct_thread_list"
        assertEquals(Kind.SAFE, Detection.classify(TargetApp.INSTAGRAM, id, "", extraPlayerIds = listOf("thread")))
    }

    private fun newKey() = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    private fun sign(data: ByteArray, key: java.security.PrivateKey): String {
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(key)
        signature.update(data)
        return Base64.getEncoder().encodeToString(signature.sign())
    }

    @Test
    fun signatureMustMatchFileAndKey() {
        val pair = newKey()
        val other = newKey()
        val publicKey = Base64.getEncoder().encodeToString(pair.public.encoded)
        val data = good.toByteArray()
        val signature = sign(data, pair.private)

        assertTrue(RulesVerifier.verify(data, signature, publicKey))
        assertTrue(RulesVerifier.verify(data, signature + "\n", publicKey))
        assertFalse(RulesVerifier.verify((good + "\nyoutube player evil_one").toByteArray(), signature, publicKey))
        assertFalse(RulesVerifier.verify(data, sign(data, other.private), publicKey))
        assertFalse(RulesVerifier.verify(data, "not a signature", publicKey))
        assertFalse(RulesVerifier.verify(data, signature, "not a key"))
    }

    @Test
    fun noKeyMeansNothingIsEverValid() {
        val pair = newKey()
        val data = good.toByteArray()
        assertFalse(RulesVerifier.verify(data, sign(data, pair.private), ""))
        assertFalse(RulesVerifier.verify(data, "", Base64.getEncoder().encodeToString(pair.public.encoded)))
    }

    private val screenW = 1080
    private val screenH = 2400

    @Test
    fun onePageAtATimeLooksLikeAPager() {
        assertTrue(Detection.looksLikePager(1080, 2300, screenW, screenH, listOf(1080 to 2300)))
        assertTrue(Detection.looksLikePager(1080, 2300, screenW, screenH, listOf(1080 to 2300, 1080 to 300)))
    }

    @Test
    fun feedsAndSmallViewsDoNotLookLikeAPager() {
        // A feed shows several cards.
        assertFalse(Detection.looksLikePager(1080, 2300, screenW, screenH, listOf(1080 to 800, 1080 to 800, 1080 to 700)))
        // Mid-swipe: two half pages.
        assertFalse(Detection.looksLikePager(1080, 2300, screenW, screenH, listOf(1080 to 1200, 1080 to 1100)))
        // Two full pages at once is not a pager that shows one page.
        assertFalse(Detection.looksLikePager(1080, 2300, screenW, screenH, listOf(1080 to 2300, 1080 to 2300)))
        // Not full screen.
        assertFalse(Detection.looksLikePager(1080, 900, screenW, screenH, listOf(1080 to 900)))
        // No children.
        assertFalse(Detection.looksLikePager(1080, 2300, screenW, screenH, emptyList()))
    }
}
