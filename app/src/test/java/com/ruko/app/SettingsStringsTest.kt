package com.ruko.app

import com.ruko.app.core.Language
import com.ruko.app.core.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The name of the Settings page (Language and Notification are there, not in the Rules page). */
class SettingsStringsTest {

    @Test
    fun settingsHasAName() {
        Language.entries.forEach { assertTrue("$it", Strings.of(it).settings.isNotBlank()) }
    }

    @Test
    fun settingsIsNotTheSameWordAsRules() {
        Language.entries.forEach {
            val s = Strings.of(it)
            assertNotEquals("$it", s.rules, s.settings)
        }
    }

    @Test
    fun englishCallsItSettings() {
        assertEquals("Settings", Strings.of(Language.ENGLISH).settings)
    }
}
