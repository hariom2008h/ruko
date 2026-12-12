package com.ruko.app

import com.ruko.app.core.Installed
import com.ruko.app.core.Language
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InstalledTest {

    @Test
    fun onlyInstalledAppsAreShownInTheUsualOrder() {
        val phone = setOf(TargetApp.SNAPCHAT, TargetApp.YOUTUBE)
        assertEquals(listOf(TargetApp.YOUTUBE, TargetApp.SNAPCHAT), Installed.shown(phone))
        assertEquals(listOf(TargetApp.INSTAGRAM), Installed.missing(phone))
    }

    @Test
    fun allInstalledMeansNothingMissing() {
        val all = TargetApp.entries.toSet()
        assertEquals(TargetApp.entries.toList(), Installed.shown(all))
        assertTrue(Installed.missing(all).isEmpty())
    }

    @Test
    fun nothingInstalledShowsNothing() {
        assertTrue(Installed.shown(emptySet()).isEmpty())
        assertEquals(TargetApp.entries.toList(), Installed.missing(emptySet()))
        assertNull(Installed.practiceApp(emptySet()))
    }

    @Test
    fun practiceUsesTheFirstInstalledApp() {
        assertEquals(TargetApp.INSTAGRAM, Installed.practiceApp(setOf(TargetApp.INSTAGRAM, TargetApp.SNAPCHAT)))
        assertEquals(TargetApp.YOUTUBE, Installed.practiceApp(TargetApp.entries.toSet()))
    }

    @Test
    fun newTextsExistInEveryLanguage() {
        Language.entries.forEach {
            val s = Strings.of(it)
            assertTrue(s.noAppsInstalled.isNotBlank())
            assertTrue(s.shortVideo.isNotBlank())
            assertTrue(s.hideKeyboard.isNotBlank())
            assertTrue(s.alsoSupported("Snapchat Spotlight").contains("Snapchat Spotlight"))
            assertTrue(s.opened(s.shortVideo).isNotBlank())
        }
    }
}
