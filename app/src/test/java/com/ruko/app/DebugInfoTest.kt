package com.ruko.app

import com.ruko.app.core.DebugInfo
import com.ruko.app.core.Language
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The text on the Debug info page: facts for the developer, nothing personal. */
class DebugInfoTest {

    private fun text(
        accessibilityOn: Boolean = true,
        overlayAllowed: Boolean = false,
        batteryOk: Boolean = true,
        notificationsOn: Boolean = false,
        notes: String = ""
    ) = DebugInfo.text(
        versionName = "1.0",
        versionCode = 7,
        packageName = "com.ruko.app",
        phoneLine = "phone: TEST X1, Android 14 (SDK 34)",
        language = Language.HINGLISH,
        accessibilityOn = accessibilityOn,
        overlayAllowed = overlayAllowed,
        batteryOk = batteryOk,
        notificationsOn = notificationsOn,
        recentNotes = notes
    )

    @Test
    fun holdsVersionPackagePhoneAndLanguage() {
        val t = text()
        assertTrue(t.contains("Ruko 1.0 (7)"))
        assertTrue(t.contains("package: com.ruko.app"))
        assertTrue(t.contains("phone: TEST X1, Android 14 (SDK 34)"))
        assertTrue(t.contains("language: hinglish"))
    }

    @Test
    fun showsEachPermissionState() {
        val t = text(accessibilityOn = true, overlayAllowed = false, batteryOk = true, notificationsOn = false)
        assertTrue(t.contains("Accessibility on: yes"))
        assertTrue(t.contains("Show over other apps: no"))
        assertTrue(t.contains("Battery exemption: yes"))
        assertTrue(t.contains("Notification toggle: no"))
    }

    @Test
    fun noNotesMeansNoNotesHeading() {
        assertFalse(text(notes = "").contains("recent notes"))
        assertFalse(text(notes = "  \n \n").contains("recent notes"))
    }

    @Test
    fun notesAreAddedUnderAHeading() {
        val t = text(notes = "10:00:00 service connected\n10:00:01 service setup ok")
        assertTrue(t.contains("recent notes:"))
        assertTrue(t.endsWith("10:00:01 service setup ok"))
    }

    @Test
    fun onlyTheNewestNotesAreKept() {
        val many = (1..40).joinToString("\n") { "line $it" }
        val kept = DebugInfo.tail(many).lines()
        assertEquals(DebugInfo.MAX_NOTE_LINES, kept.size)
        assertEquals("line 40", kept.last())
        assertEquals("line ${40 - DebugInfo.MAX_NOTE_LINES + 1}", kept.first())
    }

    @Test
    fun longNotesAreCut() {
        val long = "x".repeat(DebugInfo.MAX_NOTE_CHARS * 3)
        assertTrue(DebugInfo.tail(long).length <= DebugInfo.MAX_NOTE_CHARS)
    }
}
