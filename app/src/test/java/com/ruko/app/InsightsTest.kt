package com.ruko.app

import com.ruko.app.core.DayPart
import com.ruko.app.core.EventKind
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Insights
import com.ruko.app.core.Range
import com.ruko.app.core.Summary
import com.ruko.app.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** The sums behind the habit screen, the reasons screen and the Home card. */
class InsightsTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private val minute = 60_000L

    private fun ms(date: String, time: String): Long =
        LocalDateTime.parse("${date}T$time").atZone(zone).toInstant().toEpochMilli()

    /** Wednesday 23 December 2026, noon. */
    private val now = ms("2026-12-23", "12:00:00")

    private fun back(date: String, time: String, app: TargetApp = TargetApp.YOUTUBE) =
        HistoryEvent(ms(date, time), EventKind.WENT_BACK, app)

    private fun sent(date: String, time: String, app: TargetApp = TargetApp.YOUTUBE) =
        HistoryEvent(ms(date, time), EventKind.SENT_BACK, app)

    private fun pass(
        date: String,
        time: String,
        asked: Int = 2,
        app: TargetApp = TargetApp.YOUTUBE,
        reason: String = "kuch likha hai yahan"
    ) = HistoryEvent(ms(date, time), EventKind.PASS, app, asked, reason)

    private fun watch(of: HistoryEvent, watchedMs: Long) =
        HistoryEvent(of.at + 1000, EventKind.WATCH, of.app, watchedMs = watchedMs, passAt = of.at)

    private fun freeWatch(date: String, time: String, watchedMs: Long) =
        HistoryEvent(ms(date, time), EventKind.WATCH, TargetApp.YOUTUBE, watchedMs = watchedMs, passAt = 0L)

    private fun summary(
        stops: Int = 0,
        wentBack: Int = 0,
        previousStops: Int = 0,
        comparable: Boolean = false,
        parts: Map<DayPart, Int> = emptyMap(),
        peak: DayPart? = null
    ) = Summary(
        stops = stops, wentBack = wentBack, sentBack = 0, passes = stops - wentBack,
        passWatchedMs = 0, reliefWatchedMs = 0, days = emptyList(),
        dayParts = DayPart.entries.associateWith { parts[it] ?: 0 }, peakPart = peak,
        perApp = TargetApp.entries.associateWith { 0 },
        finishedPasses = 0, askedMs = 0, watchedOfAskedMs = 0,
        previousStops = previousStops, comparable = comparable
    )

    // --- parts of the day ---

    @Test
    fun partsOfTheDay() {
        assertEquals(DayPart.NIGHT, Insights.dayPart(0))
        assertEquals(DayPart.NIGHT, Insights.dayPart(5))
        assertEquals(DayPart.MORNING, Insights.dayPart(6))
        assertEquals(DayPart.MORNING, Insights.dayPart(11))
        assertEquals(DayPart.AFTERNOON, Insights.dayPart(12))
        assertEquals(DayPart.AFTERNOON, Insights.dayPart(16))
        assertEquals(DayPart.EVENING, Insights.dayPart(17))
        assertEquals(DayPart.EVENING, Insights.dayPart(20))
        assertEquals(DayPart.NIGHT, Insights.dayPart(21))
        assertEquals(DayPart.NIGHT, Insights.dayPart(23))
    }

    // --- counting and ranges ---

    @Test
    fun weekCountsEachKindAndLeavesOlderDaysOut() {
        val events = listOf(
            back("2026-12-23", "09:00:00"),
            sent("2026-12-23", "10:00:00"),
            pass("2026-12-23", "11:00:00"),
            back("2026-12-17", "23:00:00"),   // first day of the week, still in
            back("2026-12-16", "23:59:00")    // one minute too old
        )
        val s = Insights.summarize(events, Range.WEEK, now, zone)
        assertEquals(4, s.stops)
        assertEquals(2, s.wentBack)
        assertEquals(1, s.sentBack)
        assertEquals(1, s.passes)
        assertEquals(7, s.days.size)
        assertEquals(LocalDate.parse("2026-12-17"), s.days.first().date)
        assertEquals(1, s.days.first().wentBack)
        assertEquals(LocalDate.parse("2026-12-23"), s.days.last().date)
        assertEquals(3, s.days.last().stops)
        assertEquals(4, s.days.sumOf { it.stops })
    }

    @Test
    fun todayLooksOnlyAtToday() {
        val events = listOf(back("2026-12-23", "08:00:00"), back("2026-12-22", "20:00:00"))
        val s = Insights.summarize(events, Range.TODAY, now, zone)
        assertEquals(1, s.stops)
        assertEquals(1, s.days.size)
    }

    @Test
    fun allTakesEverythingAndHasNoDayChart() {
        val events = listOf(back("2026-12-23", "08:00:00"), back("2026-09-01", "20:00:00"))
        val s = Insights.summarize(events, Range.ALL, now, zone)
        assertEquals(2, s.stops)
        assertTrue(s.days.isEmpty())
        assertFalse(s.comparable)
    }

    @Test
    fun nothingRecordedGivesZerosNotCrashes() {
        val s = Insights.summarize(emptyList(), Range.MONTH, now, zone)
        assertEquals(0, s.stops)
        assertEquals(30, s.days.size)
        assertNull(s.peakPart)
        assertEquals(0L, s.watchedMs)
    }

    @Test
    fun eventsAfterTodayAreIgnored() {
        val s = Insights.summarize(listOf(back("2026-12-24", "00:30:00")), Range.WEEK, now, zone)
        assertEquals(0, s.stops)
    }

    @Test
    fun dayBordersFollowTheZone() {
        // 00:10 in India on the 23rd is still the 22nd in UTC. It must count for the 23rd.
        val s = Insights.summarize(listOf(back("2026-12-23", "00:10:00")), Range.TODAY, now, zone)
        assertEquals(1, s.stops)
    }

    @Test
    fun appsAreCountedSeparately() {
        val events = listOf(
            back("2026-12-23", "08:00:00", TargetApp.YOUTUBE),
            back("2026-12-23", "08:10:00", TargetApp.YOUTUBE),
            sent("2026-12-23", "08:20:00", TargetApp.SNAPCHAT)
        )
        val s = Insights.summarize(events, Range.TODAY, now, zone)
        assertEquals(2, s.perApp[TargetApp.YOUTUBE])
        assertEquals(0, s.perApp[TargetApp.INSTAGRAM])
        assertEquals(1, s.perApp[TargetApp.SNAPCHAT])
    }

    // --- comparison with the span before ---

    @Test
    fun comparesWithTheWeekBeforeWhenHistoryReachesBack() {
        val events = listOf(
            back("2026-12-10", "00:30:00"),   // the oldest line is from the start of the earlier week
            back("2026-12-12", "10:00:00"), back("2026-12-13", "10:00:00"),
            back("2026-12-14", "10:00:00"), back("2026-12-15", "10:00:00"),
            back("2026-12-16", "10:00:00"),
            back("2026-12-20", "10:00:00"), back("2026-12-21", "10:00:00"), back("2026-12-22", "10:00:00")
        )
        val s = Insights.summarize(events, Range.WEEK, now, zone)
        assertEquals(3, s.stops)
        assertEquals(6, s.previousStops)
        assertTrue(s.comparable)
    }

    @Test
    fun noComparisonWhenHistoryIsTooShort() {
        val events = listOf(back("2026-12-20", "10:00:00"), back("2026-12-22", "10:00:00"))
        val s = Insights.summarize(events, Range.WEEK, now, zone)
        assertEquals(0, s.previousStops)
        assertFalse(s.comparable)
    }

    @Test
    fun todayIsNeverComparedWithYesterday() {
        val events = listOf(back("2026-12-01", "10:00:00"), back("2026-12-22", "10:00:00"), back("2026-12-23", "10:00:00"))
        assertFalse(Insights.summarize(events, Range.TODAY, now, zone).comparable)
    }

    // --- time of day ---

    @Test
    fun namesThePeakPartOfTheDay() {
        val events = listOf(
            back("2026-12-23", "07:00:00"),
            back("2026-12-22", "22:00:00"), back("2026-12-21", "23:30:00"), sent("2026-12-20", "01:15:00")
        )
        val s = Insights.summarize(events, Range.WEEK, now, zone)
        assertEquals(3, s.dayParts[DayPart.NIGHT])
        assertEquals(1, s.dayParts[DayPart.MORNING])
        assertEquals(DayPart.NIGHT, s.peakPart)
    }

    @Test
    fun noPeakWhenTwoPartsAreLevelOrThereIsNothing() {
        val level = listOf(back("2026-12-23", "07:00:00"), back("2026-12-22", "22:00:00"))
        assertNull(Insights.summarize(level, Range.WEEK, now, zone).peakPart)
        assertNull(Insights.summarize(emptyList(), Range.WEEK, now, zone).peakPart)
    }

    // --- watched time ---

    @Test
    fun watchingTimeIsSplitBetweenPassesAndFreeMinutes() {
        val p = pass("2026-12-23", "08:00:00", asked = 2)
        val events = listOf(p, watch(p, 60_000L), watch(p, 20_000L), freeWatch("2026-12-23", "09:00:00", 30_000L))
        val s = Insights.summarize(events, Range.TODAY, now, zone)
        assertEquals(80_000L, s.passWatchedMs)
        assertEquals(30_000L, s.reliefWatchedMs)
        assertEquals(110_000L, s.watchedMs)
    }

    @Test
    fun askedVersusWatchedUsesOnlyFinishedPassesAndNeverCountsMoreThanAsked() {
        val done = pass("2026-12-23", "08:00:00", asked = 5)
        val over = pass("2026-12-23", "09:00:00", asked = 1)
        val running = HistoryEvent(now - 30_000L, EventKind.PASS, TargetApp.YOUTUBE, 2, "abhi chal raha hai")
        val events = listOf(
            done, watch(done, 2 * minute), watch(done, 1 * minute),
            over, watch(over, 90_000L),            // more than the minute asked: counted as one minute
            running, watch(running, 10_000L)
        )
        val s = Insights.summarize(events, Range.TODAY, now, zone)
        assertEquals(2, s.finishedPasses)
        assertEquals(6 * minute, s.askedMs)
        assertEquals(4 * minute, s.watchedOfAskedMs)
    }

    // --- the list of written reasons ---

    @Test
    fun reasonListIsNewestFirstAndSkipsEmptyOnes() {
        val a = pass("2026-12-20", "10:00:00", reason = "pehli wajah likhi")
        val b = pass("2026-12-22", "10:00:00", reason = "doosri wajah likhi")
        val c = pass("2026-12-21", "10:00:00", reason = "teesri wajah likhi")
        val blank = pass("2026-12-21", "11:00:00", reason = "")
        val running = HistoryEvent(now - 10_000L, EventKind.PASS, TargetApp.YOUTUBE, 5, "chal raha hai abhi")
        val events = listOf(a, b, c, blank, running, watch(b, 90_000L))

        val all = Insights.reasonEntries(events, Range.WEEK, now, zone)
        assertEquals(listOf(running.at, b.at, c.at, a.at), all.map { it.at })
        assertEquals("doosri wajah likhi", all[1].text)
        assertNull(all.first().watchedMs)             // still running
        assertEquals(90_000L, all[1].watchedMs)       // finished: what was really watched
        assertEquals(0L, all[2].watchedMs)            // finished, nothing watched
    }

    @Test
    fun reasonsFollowTheRange() {
        val old = pass("2026-12-01", "10:00:00")
        val fresh = pass("2026-12-22", "10:00:00")
        val events = listOf(old, fresh)
        assertEquals(1, Insights.reasonEntries(events, Range.WEEK, now, zone).size)
        assertEquals(2, Insights.reasonEntries(events, Range.MONTH, now, zone).size)
        assertEquals(2, Insights.reasonEntries(events, Range.ALL, now, zone).size)
    }

    // --- small helpers ---

    @Test
    fun minutesAreRoundedToTheNearestOne() {
        assertEquals(0, Insights.wholeMinutes(0L))
        assertEquals(0, Insights.wholeMinutes(29_999L))
        assertEquals(1, Insights.wholeMinutes(30_000L))
        assertEquals(1, Insights.wholeMinutes(89_999L))
        assertEquals(2, Insights.wholeMinutes(90_000L))
        assertEquals(60, Insights.wholeMinutes(3_600_000L))
    }

    @Test
    fun stampShowsWeekdayDateAndTime() {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        assertEquals("Wed 23/12 09:05", Insights.stamp(ms("2026-12-23", "09:05:30"), zone, days))
        assertEquals("Sat 19/12 22:42", Insights.stamp(ms("2026-12-19", "22:42:00"), zone, days))
    }

    @Test
    fun nightTipNeedsANightPeakAndEnoughStops() {
        assertTrue(Insights.nightTip(summary(stops = 6, peak = DayPart.NIGHT)))
        assertFalse(Insights.nightTip(summary(stops = 4, peak = DayPart.NIGHT)))
        assertFalse(Insights.nightTip(summary(stops = 8, peak = DayPart.EVENING)))
        assertFalse(Insights.nightTip(summary(stops = 8, peak = null)))
    }
}
