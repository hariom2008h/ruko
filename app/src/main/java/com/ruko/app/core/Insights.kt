package com.ruko.app.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/** The time span a screen looks at. [days] is null for "all the history there is". */
enum class Range(val days: Int?) { TODAY(1), WEEK(7), MONTH(30), ALL(null) }

/** Morning 6-12, afternoon 12-17, evening 17-21, night 21-6. */
enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

/** One day of the chart. */
data class DayBucket(val date: LocalDate, val wentBack: Int, val sentBack: Int, val passes: Int) {
    val stops: Int get() = wentBack + sentBack + passes
}

/**
 * The numbers for the habit screen and the Home card.
 * A "stop" is every time the pause screen came up or Ruko sent the user back: wentBack + sentBack + passes.
 */
data class Summary(
    val stops: Int,
    val wentBack: Int,
    val sentBack: Int,
    val passes: Int,
    val passWatchedMs: Long,
    val reliefWatchedMs: Long,
    /** One bucket per day, oldest first. Empty for [Range.ALL]. */
    val days: List<DayBucket>,
    val dayParts: Map<DayPart, Int>,
    /** The one part of the day with the most stops, or null when there is none or two are level. */
    val peakPart: DayPart?,
    val perApp: Map<TargetApp, Int>,
    /** Passes whose time is over, the minutes asked for them and the minutes really watched (never above asked). */
    val finishedPasses: Int,
    val askedMs: Long,
    val watchedOfAskedMs: Long,
    val previousStops: Int,
    /** True only when the history is old enough for a fair comparison with the span before. */
    val comparable: Boolean
) {
    val watchedMs: Long get() = passWatchedMs + reliefWatchedMs
}

/** One row of the reasons screen. [avgWatchedMs] is null until there are enough finished passes for this reason. */
data class ChipRow(val chip: ReasonChip, val count: Int, val percent: Int, val avgWatchedMs: Long?)

data class ReasonStats(
    val rows: List<ChipRow>,
    val withChip: Int,
    val withoutChip: Int,
    /** The reason after which the user watched the most (and the least), or null when it cannot be said. */
    val longest: ReasonChip?,
    val shortest: ReasonChip?
)

/** A reason the user wrote, for the list. [watchedMs] is null while the pass is still running. */
data class ReasonEntry(
    val at: Long,
    val app: TargetApp,
    val chip: ReasonChip?,
    val text: String,
    val askedMinutes: Int,
    val watchedMs: Long?
)

enum class InsightKind { NONE, LESS_THAN_BEFORE, MORE_THAN_BEFORE, PEAK_PART, SELF_STOPPED }

/** One sentence for the Home card. [number] and [part] fill the sentence for the kinds that need them. */
data class Insight(val kind: InsightKind, val number: Int = 0, val part: DayPart? = null)

/** All the sums. Pure functions over the history: no Android, no clock of their own (the zone and "now" come in). */
object Insights {
    /** A reason needs this many finished passes before its average is shown. */
    const val MIN_FINISHED_FOR_AVERAGE = 2

    /** The peak part of the day is only named with at least this many stops, and this share of them. */
    const val PEAK_MIN_STOPS = 5
    const val PEAK_MIN_PERCENT = 40

    /** A change from the span before is only worth a sentence from this many stops. */
    const val MIN_CHANGE = 2

    private const val DAY_MS = 86_400_000L
    private const val MINUTE_MS = 60_000L

    fun dayPart(hour: Int): DayPart = when (hour) {
        in 6..11 -> DayPart.MORNING
        in 12..16 -> DayPart.AFTERNOON
        in 17..20 -> DayPart.EVENING
        else -> DayPart.NIGHT
    }

    fun summarize(events: List<HistoryEvent>, range: Range, now: Long, zone: ZoneId): Summary {
        val today = dateOf(now, zone)
        val (from, to) = bounds(range, now, zone)
        val mine = events.filter { it.at in from..to }
        val stops = mine.filter { it.kind != EventKind.WATCH }

        val byDate = stops.groupBy { dateOf(it.at, zone) }
        val days = range.days?.let { n ->
            (0 until n).map { i ->
                val date = today.minusDays(n - 1L - i)
                val ofDay = byDate[date].orEmpty()
                DayBucket(
                    date = date,
                    wentBack = ofDay.count { it.kind == EventKind.WENT_BACK },
                    sentBack = ofDay.count { it.kind == EventKind.SENT_BACK },
                    passes = ofDay.count { it.kind == EventKind.PASS }
                )
            }
        }.orEmpty()

        val partCounts = DayPart.entries.associateWith { part ->
            stops.count { dayPart(hourOf(it.at, zone)) == part }
        }
        val perApp = TargetApp.entries.associateWith { app -> stops.count { it.app == app } }

        val watches = mine.filter { it.kind == EventKind.WATCH }
        val byPass = watchedByPass(events)
        val finished = mine.filter { it.kind == EventKind.PASS && isFinished(it, now) }

        var previousStops = 0
        var comparable = false
        val n = range.days
        if (n != null && range != Range.TODAY) {
            val previousFrom = startMs(today.minusDays(2L * n - 1L), zone)
            previousStops = events.count { it.kind != EventKind.WATCH && it.at >= previousFrom && it.at < from }
            val oldest = events.minOfOrNull { it.at }
            // The history must reach back to the start of the earlier span, or the comparison would be unfair.
            comparable = oldest != null && oldest < previousFrom + DAY_MS
        }

        return Summary(
            stops = stops.size,
            wentBack = stops.count { it.kind == EventKind.WENT_BACK },
            sentBack = stops.count { it.kind == EventKind.SENT_BACK },
            passes = stops.count { it.kind == EventKind.PASS },
            passWatchedMs = watches.filter { it.passAt != 0L }.sumOf { it.watchedMs },
            reliefWatchedMs = watches.filter { it.passAt == 0L }.sumOf { it.watchedMs },
            days = days,
            dayParts = partCounts,
            peakPart = peak(partCounts),
            perApp = perApp,
            finishedPasses = finished.size,
            askedMs = finished.sumOf { it.askedMinutes * MINUTE_MS },
            watchedOfAskedMs = finished.sumOf { passWatched(it, byPass) },
            previousStops = previousStops,
            comparable = comparable
        )
    }

    /** The reasons screen: how often each quick reason was chosen and how long the user watched after it. */
    fun reasonStats(events: List<HistoryEvent>, range: Range, now: Long, zone: ZoneId): ReasonStats {
        val (from, to) = bounds(range, now, zone)
        val passes = events.filter { it.kind == EventKind.PASS && it.at in from..to }
        val chosen = passes.filter { it.chip != null }
        val byPass = watchedByPass(events)

        val rows = ReasonChip.entries.mapNotNull { chip ->
            val ofChip = chosen.filter { it.chip == chip }
            if (ofChip.isEmpty()) return@mapNotNull null
            val finished = ofChip.filter { isFinished(it, now) }
            val average = if (finished.size >= MIN_FINISHED_FOR_AVERAGE) {
                finished.sumOf { passWatched(it, byPass) } / finished.size
            } else null
            ChipRow(chip, ofChip.size, percent(ofChip.size, chosen.size), average)
        }.sortedByDescending { it.count }

        val withAverage = rows.filter { it.avgWatchedMs != null }
        val most = withAverage.maxByOrNull { it.avgWatchedMs ?: 0L }
        val least = withAverage.minByOrNull { it.avgWatchedMs ?: 0L }
        val canCompare = withAverage.size >= 2 && most != null && least != null && most.avgWatchedMs != least.avgWatchedMs

        return ReasonStats(
            rows = rows,
            withChip = chosen.size,
            withoutChip = passes.size - chosen.size,
            longest = if (canCompare) most?.chip else null,
            shortest = if (canCompare) least?.chip else null
        )
    }

    /** The reasons the user wrote, newest first. Pass a [chip] to see only that reason. */
    fun reasonEntries(events: List<HistoryEvent>, range: Range, chip: ReasonChip?, now: Long, zone: ZoneId): List<ReasonEntry> {
        val (from, to) = bounds(range, now, zone)
        val byPass = watchedByPass(events)
        return events
            .filter { it.kind == EventKind.PASS && it.at in from..to && (chip == null || it.chip == chip) }
            .filter { it.reason.isNotBlank() || it.chip != null }
            .sortedByDescending { it.at }
            .map {
                ReasonEntry(
                    at = it.at,
                    app = it.app,
                    chip = it.chip,
                    text = it.reason,
                    askedMinutes = it.askedMinutes,
                    watchedMs = if (isFinished(it, now)) passWatched(it, byPass) else null
                )
            }
    }

    /** The one sentence under the Home card, from the week's [summary]. */
    fun insight(summary: Summary): Insight {
        if (summary.stops == 0) return Insight(InsightKind.NONE)
        if (summary.comparable && summary.previousStops > 0) {
            val change = summary.stops - summary.previousStops
            if (change <= -MIN_CHANGE) return Insight(InsightKind.LESS_THAN_BEFORE, -change)
            if (change >= MIN_CHANGE) return Insight(InsightKind.MORE_THAN_BEFORE, change)
        }
        val peak = summary.peakPart
        if (peak != null && summary.stops >= PEAK_MIN_STOPS &&
            percent(summary.dayParts[peak] ?: 0, summary.stops) >= PEAK_MIN_PERCENT
        ) {
            return Insight(InsightKind.PEAK_PART, part = peak)
        }
        if (summary.wentBack > 0) return Insight(InsightKind.SELF_STOPPED, summary.wentBack)
        return Insight(InsightKind.NONE)
    }

    /** Whether the habit screen should point at the night block: the peak is at night and there are enough stops. */
    fun nightTip(summary: Summary): Boolean =
        summary.peakPart == DayPart.NIGHT && summary.stops >= PEAK_MIN_STOPS

    /** Milliseconds as whole minutes, rounded to the nearest one. */
    fun wholeMinutes(ms: Long): Int = ((ms + MINUTE_MS / 2) / MINUTE_MS).toInt()

    /** The day and time for the reasons list, like "Sat 19/12 22:42". [weekdays] has seven names, Monday first. */
    fun stamp(ms: Long, zone: ZoneId, weekdays: List<String>): String {
        val time = Instant.ofEpochMilli(ms).atZone(zone)
        val day = weekdays.getOrElse(time.dayOfWeek.value - 1) { "" }
        return String.format(Locale.ROOT, "%s %02d/%02d %02d:%02d", day, time.dayOfMonth, time.monthValue, time.hour, time.minute).trim()
    }

    // ---- helpers ----

    private fun peak(counts: Map<DayPart, Int>): DayPart? {
        val sorted = counts.entries.sortedByDescending { it.value }
        val top = sorted.firstOrNull() ?: return null
        if (top.value == 0) return null
        if (sorted.size > 1 && sorted[1].value == top.value) return null
        return top.key
    }

    private fun percent(part: Int, whole: Int): Int = if (whole <= 0) 0 else (part * 100 + whole / 2) / whole

    private fun isFinished(pass: HistoryEvent, now: Long): Boolean = pass.at + pass.askedMinutes * MINUTE_MS <= now

    private fun watchedByPass(events: List<HistoryEvent>): Map<Long, Long> =
        events.filter { it.kind == EventKind.WATCH && it.passAt != 0L }
            .groupBy { it.passAt }
            .mapValues { entry -> entry.value.sumOf { it.watchedMs } }

    /** The watching time of a pass, never more than what was asked. */
    private fun passWatched(pass: HistoryEvent, byPass: Map<Long, Long>): Long =
        minOf(byPass[pass.at] ?: 0L, pass.askedMinutes * MINUTE_MS)

    private fun bounds(range: Range, now: Long, zone: ZoneId): Pair<Long, Long> {
        val today = dateOf(now, zone)
        val from = range.days?.let { startMs(today.minusDays(it - 1L), zone) } ?: Long.MIN_VALUE
        return from to startMs(today.plusDays(1), zone) - 1L
    }

    private fun startMs(date: LocalDate, zone: ZoneId): Long = date.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun dateOf(ms: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate()

    private fun hourOf(ms: Long, zone: ZoneId): Int = Instant.ofEpochMilli(ms).atZone(zone).hour
}
