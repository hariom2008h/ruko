package com.ruko.app.core

/**
 * The text of the Debug info page: what the user can copy and send when asking for help.
 * It is for the developer, so the labels stay in English (like the phone line of the Detection report).
 * It holds no name, number, history or screen text.
 */
object DebugInfo {

    const val MAX_NOTE_LINES = 12
    const val MAX_NOTE_CHARS = 1500

    fun text(
        versionName: String,
        versionCode: Long,
        packageName: String,
        phoneLine: String,
        language: Language,
        accessibilityOn: Boolean,
        overlayAllowed: Boolean,
        batteryOk: Boolean,
        notificationsOn: Boolean,
        recentNotes: String
    ): String {
        val lines = mutableListOf(
            "Ruko $versionName ($versionCode)",
            "package: $packageName",
            phoneLine,
            "language: ${language.name.lowercase()}",
            "Accessibility on: ${yesNo(accessibilityOn)}",
            "Show over other apps: ${yesNo(overlayAllowed)}",
            "Battery exemption: ${yesNo(batteryOk)}",
            "Notification toggle: ${yesNo(notificationsOn)}"
        )
        val notes = tail(recentNotes)
        if (notes.isNotBlank()) {
            lines += ""
            lines += "recent notes:"
            lines += notes
        }
        return lines.joinToString("\n")
    }

    /** The newest part of the notes: at most [MAX_NOTE_LINES] lines and [MAX_NOTE_CHARS] characters. */
    fun tail(notes: String): String {
        val lines = notes.lines().filter { it.isNotBlank() }.takeLast(MAX_NOTE_LINES)
        return lines.joinToString("\n").takeLast(MAX_NOTE_CHARS).trim()
    }

    private fun yesNo(value: Boolean) = if (value) "yes" else "no"
}
