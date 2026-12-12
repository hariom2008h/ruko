package com.ruko.app.core

/**
 * Keeps the Detection report short but fair: the last few different screens of EACH app, so a long
 * visit to one app cannot push out what was seen in another.
 *
 * A scan is the text the scanner writes for one look at the screen. It starts with a line that begins
 * with the time (`03:28:35 YouTube Shorts app v...`), followed by indented lines.
 */
object ReportLog {

    const val SCANS_PER_APP = 5

    private val timeLine = Regex("^\\d{2}:\\d{2}:\\d{2} ")

    /** Cuts stored text into scans. Lines before the first time line are dropped. */
    fun split(text: String): List<String> {
        val scans = mutableListOf<StringBuilder>()
        for (line in text.trimEnd('\n').lineSequence()) {
            if (timeLine.containsMatchIn(line)) scans.add(StringBuilder())
            scans.lastOrNull()?.append(line)?.append('\n')
        }
        return scans.map { it.toString() }
    }

    /**
     * [scans] are the ones already kept for an app, [scan] is the new one. The same screen seen again
     * (everything but the first line is equal) replaces the last scan, so only its time is refreshed.
     */
    fun add(scans: List<String>, scan: String): List<String> {
        val fresh = if (scan.endsWith("\n")) scan else scan + "\n"
        val last = scans.lastOrNull()
        val next = if (last != null && body(last) == body(fresh)) scans.dropLast(1) + fresh else scans + fresh
        return next.takeLast(SCANS_PER_APP)
    }

    /** How many scans of each app the report holds, found by the app's name in the first line of each scan. */
    fun counts(text: String): Map<TargetApp, Int> {
        val scans = split(text)
        return TargetApp.entries.associateWith { app ->
            scans.count { it.substringBefore('\n').contains(" ${app.label} app v") }
        }
    }

    private fun body(scan: String): String = scan.substringAfter('\n', "")
}
