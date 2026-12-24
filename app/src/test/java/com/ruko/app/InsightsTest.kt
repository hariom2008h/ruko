package com.ruko.app

import com.ruko.app.core.DayPart
import com.ruko.app.core.EventKind
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Insight
import com.ruko.app.core.InsightKind
import com.ruko.app.core.Insights
import com.ruko.app.core.Range
import com.ruko.app.core.ReasonChip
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
        chip: ReasonChip? = null,
        app: TargetApp = TargetApp.YOUTUBE,
        reason: String = "kuch likha hai yahan"
    ) = HistoryEvent(ms(date, time), EventKind.PASS, app, asked, chip, reason)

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
        assertEquals(Insight(InsightKind.NONE), Insights.insight(s))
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
        val running = HistoryEvent(now - 30_000L, EventKind.PASS, TargetApp.YOUTUBE, 2, null, "abhi chal raha hai")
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

    // --- reasons ---

    private fun finishedPasses(count: Int, chip: ReasonChip?, asked: Int, watched: Long, hour: Int): List<HistoryEvent> =
        (0 until count).flatMap { i ->
            val p = pass("2026-12-22", "%02d:%02d:00".format(hour, i), asked = asked, chip = chip)
            listOf(p, watch(p, watched))
        }

    @Test
    fun countsEveryReasonAndFindsWhereTheUserWatchesLongest() {
        val events = finishedPasses(3, ReasonChip.BORED, 5, 4 * minute, 20) +
            finishedPasses(2, ReasonChip.WORK, 1, 1 * minute, 15) +
            finishedPasses(1, ReasonChip.HABIT, 2, 2 * minute, 10) +
            finishedPasses(1, null, 2, 1 * minute, 9)
        val stats = Insights.reasonStats(events, Range.WEEK, now, zone)

        assertEquals(6, stats.withChip)
        assertEquals(1, stats.withoutChip)
        assertEquals(listOf(ReasonChip.BORED, ReasonChip.WORK, ReasonChip.HABIT), stats.rows.map { it.chip })
        assertEquals(listOf(50, 33, 17), stats.rows.map { it.percent })
        assertEquals(4 * minute, stats.rows[0].avgWatchedMs)
        assertEquals(1 * minute, stats.rows[1].avgWatchedMs)
        assertNull(stats.rows[2].avgWatchedMs)   // only one finished pass: too little to say
        assertEquals(ReasonChip.BORED, stats.longest)
        assertEquals(ReasonChip.WORK, stats.shortest)
    }

    @Test
    fun noLongestOrShortestWhenAveragesAreEqualOrMissing() {
        val level = finishedPasses(2, ReasonChip.BORED, 2, minute, 20) + finishedPasses(2, ReasonChip.WORK, 2, minute, 15)
        val a = Insights.reasonStats(level, Range.WEEK, now, zone)
        assertNull(a.longest)
        assertNull(a.shortest)

        val single = finishedPasses(3, ReasonChip.BORED, 2, minute, 20)
        val b = Insights.reasonStats(single, Range.WEEK, now, zone)
        assertNull(b.longest)
        assertNull(b.shortest)
    }

    @Test
    fun aRunningPassDoesNotCountForTheAverage() {
        val running = HistoryEvent(now - 10_000L, EventKind.PASS, TargetApp.YOUTUBE, 5, ReasonChip.BORED, "abhi chal raha")
        val events = finishedPasses(2, ReasonChip.BORED, 2, 2 * minute, 20) + running + watch(running, 5_000L)
        val row = Insights.reasonStats(events, Range.WEEK, now, zone).rows.single()
        assertEquals(3, row.count)
        assertEquals(2 * minute, row.avgWatchedMs)
    }

    @Test
    fun reasonListIsNewestFirstAndCanBeFilteredByChip() {
        val a = pass("2026-12-20", "10:00:00", chip = ReasonChip.BORED, reason = "pehli wajah likhi")
        val b = pass("2026-12-22", "10:00:00", chip = ReasonChip.WORK, reason = "doosri wajah likhi")
        val c = pass("2026-12-21", "10:00:00", chip = null, reason = "teesri wajah likhi")
        val blank = pass("2026-12-21", "11:00:00", chip = null, reason = "")
        val running = HistoryEvent(now - 10_000L, EventKind.PASS, TargetApp.YOUTUBE, 5, null, "chal raha hai abhi")
        val events = listOf(a, b, c, blank, running, watch(b, 90_000L))

        val all = Insights.reasonEntries(events, Range.WEEK, null, now, zone)
        assertEquals(listOf(running.at, b.at, c.at, a.at), all.map { it.at })
        assertNull(all.first().watchedMs)             // still running
        assertEquals(90_000L, all[1].watchedMs)

        val bored = Insights.reasonEntries(events, Range.WEEK, ReasonChip.BORED, now, zone)
        assertEquals(listOf(a.at), bored.map { it.at })
    }

    @Test
    fun reasonsFollowTheRange() {
        val old = pass("2026-12-01", "10:00:00", chip = ReasonChip.BORED)
        val fresh = pass("2026-12-22", "10:00:00", chip = ReasonChip.BORED)
        val events = listOf(old, fresh)
        assertEquals(1, Insights.reasonStats(events, Range.WEEK, now, zone).withChip)
        assertEquals(2, Insights.reasonStats(events, Range.ALL, now, zone).withChip)
        assertEquals(1, Insights.reasonEntries(events, Range.WEEK, null, now, zone).size)
        assertEquals(2, Insights.reasonEntries(events, Range.MONTH, null, now, zone).size)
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

    // --- the sentence on Home ---

    @Test
    fun noStopsNoSentence() {
        assertEquals(Insight(InsightKind.NONE), Insights.insight(summary()))
    }

    @Test
    fun saysWhenThereWereClearlyFewerOrMoreStopsThanBefore() {
        assertEquals(
            Insight(InsightKind.LESS_THAN_BEFORE, 5),
            Insights.insight(summary(stops = 4, wentBack = 4, previousStops = 9, comparable = true))
        )
        assertEquals(
            Insight(InsightKind.MORE_THAN_BEFORE, 6),
            Insights.insight(summary(stops = 10, wentBack = 5, previousStops = 4, comparable = true))
        )
    }

    @Test
    fun aChangeOfOneIsNotWorthASentence() {
        val s = summary(stops = 4, wentBack = 3, previousStops = 5, comparable = true)
        assertEquals(Insight(InsightKind.SELF_STOPPED, 3), Insights.insight(s))
    }

    @Test
    fun noComparisonSentenceWhenTheSpanIsNotComparable() {
        val s = summary(stops = 4, wentBack = 3, previousStops = 20, comparable = false)
        assertEquals(Insight(InsightKind.SELF_STOPPED, 3), Insights.insight(s))
    }

    @Test
    fun namesThePeakPartWhenItIsClear() {
        val s = summary(stops = 10, wentBack = 4, parts = mapOf(DayPart.NIGHT to 6, DayPart.MORNING to 4), peak = DayPart.NIGHT)
        assertEquals(Insight(InsightKind.PEAK_PART, part = DayPart.NIGHT), Insights.insight(s))
    }

    @Test
    fun doesNotNameAWeakPeak() {
        val weak = summary(stops = 10, wentBack = 4, parts = mapOf(DayPart.NIGHT to 3, DayPart.MORNING to 2, DayPart.EVENING to 2, DayPart.AFTERNOON to 3), peak = DayPart.NIGHT)
        assertEquals(Insight(InsightKind.SELF_STOPPED, 4), Insights.insight(weak))
        val few = summary(stops = 4, wentBack = 2, parts = mapOf(DayPart.NIGHT to 4), peak = DayPart.NIGHT)
        assertEquals(Insight(InsightKind.SELF_STOPPED, 2), Insights.insight(few))
    }

    @Test
    fun noSelfStoppedSentenceWhenTheUserNeverWentBack() {
        assertEquals(Insight(InsightKind.NONE), Insights.insight(summary(stops = 3, wentBack = 0)))
    }

    @Test
    fun nightTipNeedsANightPeakAndEnoughStops() {
        assertTrue(Insights.nightTip(summary(stops = 6, peak = DayPart.NIGHT)))
        assertFalse(Insights.nightTip(summary(stops = 4, peak = DayPart.NIGHT)))
        assertFalse(Insights.nightTip(summary(stops = 8, peak = DayPart.EVENING)))
        assertFalse(Insights.nightTip(summary(stops = 8, peak = null)))
    }
}
