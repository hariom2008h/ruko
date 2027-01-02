package com.ruko.app

import com.ruko.app.core.History
import com.ruko.app.core.Language
import com.ruko.app.core.Licenses
import com.ruko.app.core.Logo
import com.ruko.app.core.Strings
import com.ruko.app.data.RemoteRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The pages under Settings: words in every language, the privacy text, and the license files. */
class SettingsPagesTest {

    private fun everyLanguage(check: (Language, Strings) -> Unit) =
        Language.entries.forEach { check(it, Strings.of(it)) }

    @Test
    fun everyTitleAndLabelHasWords() {
        everyLanguage { language, s ->
            listOf(
                s.appearanceTitle, s.permissionsTitle, s.permissionsIntro, s.permissionsNote, s.aboutTitle,
                s.howTitle, s.debugTitle, s.debugIntro, s.debugCopy, s.debugCopied, s.versionLabel,
                s.packageLabel, s.licensesTitle, s.licenseTextMissing, s.privacyTitle, s.privacyUpdated
            ).forEach { assertTrue("$language", it.isNotBlank()) }
        }
    }

    @Test
    fun howRukoWorksHasFourFilledSteps() {
        everyLanguage { language, s ->
            assertEquals("$language", 4, s.howSteps.size)
            s.howSteps.forEach { assertTrue("$language", it.isNotBlank()) }
        }
    }

    @Test
    fun appearancePermissionsAndDebugWordsExistInEveryLanguage() {
        everyLanguage { language, s ->
            listOf(
                s.colorSchemeLabel, s.colorSystem, s.colorLight, s.colorDark, s.logoLabel, s.language,
                s.statusOn, s.allOn, s.off, s.notifSettingsText, s.permOpenSettings, s.permAllowBattery,
                s.permOpenShort, s.permAccessibilityText, s.permOverlayText, s.permNotifText, s.permBatteryTitle,
                s.permBatteryText, s.xiaomiGroup, s.permAutostartTitle, s.permAutostartText, s.permSaverTitle,
                s.permSaverText, s.licensesIntro, s.debugNote
            ).forEach { assertTrue("$language", it.isNotBlank()) }
        }
    }

    @Test
    fun everyLogoHasAName() {
        everyLanguage { language, s ->
            assertEquals("$language", Logo.entries.size, s.logoNames.size)
            s.logoNames.forEach { assertTrue("$language", it.isNotBlank()) }
            assertEquals("$language", s.logoNames.size, s.logoNames.toSet().size)
        }
    }

    @Test
    fun threeColorSchemeChoicesHaveDifferentNames() {
        everyLanguage { language, s ->
            val names = listOf(s.colorSystem, s.colorLight, s.colorDark)
            assertEquals("$language", 3, names.toSet().size)
        }
    }

    /** The Hinglish labels are the ones of the design canvas. */
    @Test
    fun hinglishLabelsAreTheOnesOfTheDesign() {
        val s = Strings.of(Language.HINGLISH)
        assertEquals("Appearance", s.appearanceTitle)
        assertEquals("Permissions", s.permissionsTitle)
        assertEquals("Detection tools", s.detectionTitle)
        assertEquals("About Ruko", s.aboutTitle)
        assertEquals("Debug info", s.debugTitle)
        assertEquals("Color scheme", s.colorSchemeLabel)
        assertEquals("Language", s.language)
        assertEquals("Logo", s.logoLabel)
        assertEquals("सब चालू", s.allOn)
    }

    @Test
    fun privacyPolicyHasTheSameSevenSectionsInEveryLanguage() {
        everyLanguage { language, s ->
            assertEquals("$language", 7, s.privacySections.size)
            s.privacySections.forEach { (title, text) ->
                assertTrue("$language", title.isNotBlank() && text.isNotBlank())
            }
        }
    }

    @Test
    fun privacyPolicyStatesTheRealHistoryLimits() {
        // Section 3 is "what is saved on the phone": its numbers must match the code.
        everyLanguage { language, s ->
            val saved = s.privacySections[2].second
            assertTrue("$language 90", saved.contains("${History.RETENTION_DAYS}"))
            assertTrue("$language 200", saved.contains("${History.MAX_REASON_CHARS}"))
        }
    }

    /**
     * The Privacy policy and the How Ruko works page say that this version downloads nothing from the Internet.
     * That is true only while there is no signing key. When you set [RemoteRules.PUBLIC_KEY], change the
     * "What leaves the phone" section (Strings.kt, all three languages) first, then update this test.
     */
    @Test
    fun privacyPolicyIsTrueAboutTheInternetWhileThereIsNoSigningKey() {
        assertTrue(
            "RemoteRules.PUBLIC_KEY is set now: update the Privacy policy (section 4) and then this test",
            RemoteRules.PUBLIC_KEY.isBlank()
        )
    }

    @Test
    fun englishNames() {
        val s = Strings.of(Language.ENGLISH)
        assertEquals("About Ruko", s.aboutTitle)
        assertEquals("How Ruko works", s.howTitle)
        assertEquals("Privacy policy", s.privacyTitle)
        assertEquals("Open source licenses", s.licensesTitle)
    }

    @Test
    fun everyLicenseHasItsTextFile() {
        assertTrue(Licenses.all.isNotEmpty())
        Licenses.all.forEach { entry ->
            val file = File("src/main/assets/licenses/${entry.asset}")
            assertTrue("${entry.asset} is missing", file.isFile && file.length() > 1000)
        }
    }

    @Test
    fun licenseNamesAreDifferent() {
        assertEquals(Licenses.all.size, Licenses.all.map { it.name }.toSet().size)
    }

    @Test
    fun apacheFileIsTheApacheLicense() {
        val text = File("src/main/assets/licenses/${Licenses.APACHE}").readText()
        assertTrue(text.contains("Apache License"))
        assertTrue(text.contains("Version 2.0, January 2004"))
        assertTrue(text.contains("END OF TERMS AND CONDITIONS"))
    }

    @Test
    fun fontFileIsTheOpenFontLicense() {
        val text = File("src/main/assets/licenses/${Licenses.OFL}").readText()
        assertTrue(text.contains("SIL OPEN FONT LICENSE Version 1.1"))
    }
}
