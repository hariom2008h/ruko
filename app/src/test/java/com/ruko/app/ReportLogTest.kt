package com.ruko.app

import com.ruko.app.core.Language
import com.ruko.app.core.ReportLog
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportLogTest {

    private fun scan(time: String, app: String, vararg lines: String) =
        "$time $app app v1, rules v0, screen 720x1650\n" + lines.joinToString("") { "  $it\n" }

    @Test
    fun splitAndJoinGiveTheSameText() {
        val text = scan("03:28:35", "YouTube Shorts", "A | id=x | 1x1 | OTHER", "-> no player") +
            scan("03:28:37", "YouTube Shorts", "-> no player")
        val parts = ReportLog.split(text)
        assertEquals(2, parts.size)
        assertEquals(text, parts.joinToString(""))
    }

    @Test
    fun linesBeforeTheFirstTimeLineAreDropped() {
        val cut = "  ViewGroup | id=- | 720x1507 | OTHER\n  -> no player\n" + scan("03:28:37", "YouTube Shorts", "-> no player")
        assertEquals(1, ReportLog.split(cut).size)
    }

    @Test
    fun theSameScreenSeenAgainOnlyRefreshesTheTime() {
        val first = scan("03:28:35", "YouTube Shorts", "-> no player")
        val again = scan("03:28:37", "YouTube Shorts", "-> no player")
        val kept = ReportLog.add(listOf(first), again)
        assertEquals(listOf(again), kept)
    }

    @Test
    fun aDifferentScreenIsAdded() {
        val first = scan("03:28:35", "YouTube Shorts", "-> no player")
        val other = scan("03:28:37", "YouTube Shorts", "-> PLAYER found")
        assertEquals(listOf(first, other), ReportLog.add(listOf(first), other))
    }

    @Test
    fun onlyTheLastFewScansOfAnAppAreKept() {
        var kept = emptyList<String>()
        for (i in 1..12) kept = ReportLog.add(kept, scan("03:00:%02d".format(i), "YouTube Shorts", "id=screen$i"))
        assertEquals(ReportLog.SCANS_PER_APP, kept.size)
        assertTrue(kept.last().contains("screen12"))
        assertTrue(kept.first().contains("screen${12 - ReportLog.SCANS_PER_APP + 1}"))
    }

    @Test
    fun aLongVisitToOneAppDoesNotPushOutAnother() {
        // Each app has its own list, so this is what the data layer relies on.
        val snap = ReportLog.add(emptyList(), scan("03:10:00", "Snapchat Spotlight", "-> no player"))
        var yt = emptyList<String>()
        for (i in 1..30) yt = ReportLog.add(yt, scan("03:20:%02d".format(i % 60), "YouTube Shorts", "id=screen$i"))
        val text = (yt + snap).joinToString("")
        val counts = ReportLog.counts(text)
        assertEquals(1, counts[TargetApp.SNAPCHAT])
        assertEquals(ReportLog.SCANS_PER_APP, counts[TargetApp.YOUTUBE])
        assertEquals(0, counts[TargetApp.INSTAGRAM])
    }

    @Test
    fun aScanWithNoScreenContentCountsForItsApp() {
        val text = "03:30:11 Snapchat Spotlight app v?, rules v0, Android gave no screen content\n"
        assertEquals(1, ReportLog.counts(text)[TargetApp.SNAPCHAT])
    }

    @Test
    fun reportCountsTextExistsInEveryLanguage() {
        Language.entries.forEach {
            assertTrue(Strings.of(it).reportHas("YouTube Shorts 3").contains("YouTube Shorts 3"))
        }
    }
}
