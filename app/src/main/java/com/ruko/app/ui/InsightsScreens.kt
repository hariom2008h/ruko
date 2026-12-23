package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.DayBucket
import com.ruko.app.core.DayPart
import com.ruko.app.core.History
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Insight
import com.ruko.app.core.InsightKind
import com.ruko.app.core.Insights
import com.ruko.app.core.Range
import com.ruko.app.core.ReasonChip
import com.ruko.app.core.ReasonEntry
import com.ruko.app.core.Strings
import com.ruko.app.core.Summary
import com.ruko.app.core.TargetApp
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val Danger = Color(0xFFB3261E)

/** How many reasons the list shows before "show all". */
private const val RECENT_LIMIT = 5

// ---------------------------------------------------------------------------------------------
// Home: the "this week" card
// ---------------------------------------------------------------------------------------------

/** The week on Home: three numbers, a small chart, one sentence, and the way to the two screens. */
@Composable
fun WeekCard(
    strings: Strings,
    week: Summary?,
    insight: Insight,
    onHabit: () -> Unit,
    onReasons: () -> Unit
) {
    // Still reading the history: show nothing rather than a card that flashes "nothing yet".
    if (week == null) return
    Card {
        Text(strings.weekTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        if (week.stops == 0) {
            Text(strings.weekEmpty, fontSize = 16.sp, color = BodyText)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(week.stops.toString(), strings.statStops, Modifier.weight(1f))
                StatTile(week.wentBack.toString(), strings.statSelf, Modifier.weight(1f))
                StatTile(Insights.wholeMinutes(week.watchedMs).toString(), strings.statMinutes, Modifier.weight(1f))
            }
            DayChart(strings, week.days, chartHeight = 56.dp, showCounts = false)
            insightText(strings, insight)?.let { Text(it, fontSize = 16.sp, color = BodyText) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(
                    text = strings.seeHabit,
                    onClick = onHabit,
                    modifier = Modifier.weight(1f),
                    height = 48.dp,
                    fontSize = 16.sp
                )
                PillButton(
                    text = strings.seeReasons,
                    onClick = onReasons,
                    modifier = Modifier.weight(1f),
                    background = Color.Transparent,
                    color = Ink,
                    border = BorderStroke(2.dp, Ink),
                    height = 48.dp,
                    fontSize = 16.sp
                )
            }
        }
    }
}

private fun insightText(strings: Strings, insight: Insight): String? = when (insight.kind) {
    InsightKind.NONE -> null
    InsightKind.LESS_THAN_BEFORE -> strings.lessThanBefore(insight.number)
    InsightKind.MORE_THAN_BEFORE -> strings.moreThanBefore(insight.number)
    InsightKind.PEAK_PART -> insight.part?.let { strings.insightPeak(strings.partName(it)) }
    InsightKind.SELF_STOPPED -> strings.insightSelf(insight.number)
}

// ---------------------------------------------------------------------------------------------
// Habit screen
// ---------------------------------------------------------------------------------------------

@Composable
fun HabitScreen(
    strings: Strings,
    /** null while the history is still being read. */
    events: List<HistoryEvent>?,
    zone: ZoneId,
    onReasons: () -> Unit,
    onBack: () -> Unit
) {
    var range by remember { mutableStateOf(Range.WEEK) }
    val summary = remember(events, range) { events?.let { Insights.summarize(it, range, System.currentTimeMillis(), zone) } }

    Screen(
        bottom = {
            if (summary != null && summary.stops > 0) {
                PillButton(
                    text = strings.seeReasons,
                    onClick = onReasons,
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    ) {
        BackAndTitle(strings, strings.habitTitle, onBack)
        RangePicker(strings, listOf(Range.TODAY, Range.WEEK, Range.MONTH), range) { range = it }
        if (summary != null) {
            if (summary.stops == 0 && summary.watchedMs == 0L) {
                Text(strings.habitEmpty, fontSize = 16.sp, color = BodyText)
            } else {
                HabitBody(strings, summary)
            }
        }
    }
}

@Composable
private fun HabitBody(strings: Strings, s: Summary) {
    // The headline: how often Ruko stopped the user, and how often the user left on their own.
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Ink)
            .padding(24.dp)
    ) {
        Text(strings.habitStopsLabel, fontSize = 17.sp, color = MutedOnInk)
        val count = strings.times(s.stops)
        Text(
            count,
            fontSize = if (count.length > 7) 56.sp else 72.sp,
            lineHeight = 80.sp,
            fontWeight = FontWeight.ExtraBold,
            color = OrangeLight
        )
        Text(strings.habitSelfOf(s.wentBack), fontSize = 16.sp, color = Paper)
        val change = s.stops - s.previousStops
        if (s.comparable && s.previousStops > 0 && change != 0) {
            Text(
                if (change < 0) strings.lessThanBefore(-change) else strings.moreThanBefore(change),
                fontSize = 15.sp,
                color = MutedOnInk
            )
        }
        if (s.sentBack > 0) Text(strings.habitSentBack(s.sentBack), fontSize = 15.sp, color = MutedOnInk)
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile(s.wentBack.toString(), strings.statSelf, Modifier.weight(1f), white = true)
        StatTile(s.passes.toString(), strings.statPasses, Modifier.weight(1f), white = true)
        StatTile(Insights.wholeMinutes(s.watchedMs).toString(), strings.statMinutes, Modifier.weight(1f), white = true)
    }

    // One bar per day. A single day has nothing to compare, so there is no chart for "today".
    if (s.days.size > 1) {
        Card {
            Text(strings.chartDaily, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            DayChart(strings, s.days, chartHeight = 120.dp, showCounts = s.days.size <= 7)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LegendItem(Green, strings.legendSelf)
                if (s.sentBack > 0) LegendItem(Muted, strings.legendSent)
                LegendItem(Orange, strings.legendPass)
            }
        }
    }

    Card {
        Text(strings.chartParts, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        val maxPart = (s.dayParts.values.maxOrNull() ?: 0).coerceAtLeast(1)
        DayPart.entries.forEach { part ->
            val n = s.dayParts[part] ?: 0
            BarRow(strings.partName(part), n, maxPart, if (part == s.peakPart) Orange else Ink, n.toString())
        }
        s.peakPart?.let {
            Text(strings.peakLine(strings.partName(it)), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = BodyText)
        }
        if (Insights.nightTip(s)) {
            Text(strings.nightTip(strings.nightBlock), fontSize = 15.sp, color = BodyText)
        }
    }

    Card {
        Text(strings.chartApps, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        val maxApp = (s.perApp.values.maxOrNull() ?: 0).coerceAtLeast(1)
        TargetApp.entries.forEach { app ->
            val n = s.perApp[app] ?: 0
            if (n > 0) BarRow(app.label, n, maxApp, Ink, n.toString())
        }
    }

    Card {
        Text(strings.askedTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        if (s.finishedPasses == 0) {
            Text(strings.askedNone, fontSize = 16.sp, color = BodyText)
        } else {
            Text(
                strings.askedLine(
                    strings.duration(Insights.wholeMinutes(s.askedMs)),
                    strings.duration(Insights.wholeMinutes(s.watchedOfAskedMs))
                ),
                fontSize = 16.sp,
                color = BodyText
            )
        }
        if (s.reliefWatchedMs >= 30_000L) {
            Text(strings.freeLine(strings.duration(Insights.wholeMinutes(s.reliefWatchedMs))), fontSize = 16.sp, color = BodyText)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Reasons screen
// ---------------------------------------------------------------------------------------------

@Composable
fun ReasonsScreen(
    strings: Strings,
    /** null while the history is still being read. */
    events: List<HistoryEvent>?,
    zone: ZoneId,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    var range by remember { mutableStateOf(Range.WEEK) }
    var filter by remember { mutableStateOf<ReasonChip?>(null) }
    var showAll by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val now = remember(events) { System.currentTimeMillis() }
    val stats = remember(events, range) { events?.let { Insights.reasonStats(it, range, now, zone) } }
    val entries = remember(events, range, filter) {
        (events?.let { Insights.reasonEntries(it, range, filter, now, zone) }).orEmpty()
    }

    Screen {
        BackAndTitle(strings, strings.reasonsTitle, onBack)
        RangePicker(strings, listOf(Range.WEEK, Range.MONTH, Range.ALL), range) {
            range = it
            showAll = false
        }
        if (stats != null) {
            if (stats.withChip + stats.withoutChip == 0) {
                Text(strings.reasonsEmpty, fontSize = 16.sp, color = BodyText)
            } else {
                Card {
                    Text(strings.reasonsCountTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    val maxCount = (stats.rows.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
                    stats.rows.forEach { row ->
                        BarRow(strings.chipLabel(row.chip), row.count, maxCount, Ink, "${row.count} · ${row.percent}%")
                    }
                    if (stats.withoutChip > 0) {
                        Text(strings.reasonsNoChip(stats.withoutChip), fontSize = 14.sp, color = Muted)
                    }
                }

                if (stats.rows.isNotEmpty()) {
                    Card {
                        Text(strings.reasonsAvgTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        val maxAverage = (stats.rows.maxOfOrNull { it.avgWatchedMs ?: 0L } ?: 0L).coerceAtLeast(1L)
                        if (stats.rows.all { it.avgWatchedMs == null }) {
                            Text(strings.reasonsAvgNeeds, fontSize = 15.sp, color = Muted)
                        } else {
                            stats.rows.forEach { row ->
                                val average = row.avgWatchedMs
                                BarRow(
                                    label = strings.chipLabel(row.chip),
                                    value = ((average ?: 0L) / 1000L).toInt(),
                                    max = (maxAverage / 1000L).toInt().coerceAtLeast(1),
                                    color = if (row.chip == stats.longest) Orange else Ink,
                                    valueText = if (average == null) "—" else strings.duration(Insights.wholeMinutes(average))
                                )
                            }
                        }
                        stats.longest?.let {
                            Text(strings.reasonsLongest(strings.chipLabel(it)), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = BodyText)
                        }
                        stats.shortest?.let {
                            Text(strings.reasonsShortest(strings.chipLabel(it)), fontSize = 15.sp, color = BodyText)
                        }
                        // The 1-minute tip only makes sense when the user really watches longer than that.
                        val longest = stats.rows.firstOrNull { it.chip == stats.longest }
                        if (longest != null && Insights.wholeMinutes(longest.avgWatchedMs ?: 0L) >= 2) {
                            Text(strings.reasonsTip(strings.chipLabel(longest.chip)), fontSize = 15.sp, color = BodyText)
                        }
                    }
                }

                Card {
                    Text(strings.reasonsRecent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    val options: List<ReasonChip?> = listOf(null) + ReasonChip.entries
                    options.chunked(3).forEach { rowOptions ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowOptions.forEach { option ->
                                FilterPill(
                                    label = option?.let { strings.chipLabel(it) } ?: strings.chipAll,
                                    on = filter == option,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    filter = option
                                    showAll = false
                                }
                            }
                            repeat(3 - rowOptions.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    if (entries.isEmpty()) {
                        Text(strings.habitEmpty, fontSize = 15.sp, color = Muted)
                    }
                    val shown = if (showAll) entries else entries.take(RECENT_LIMIT)
                    shown.forEachIndexed { index, entry ->
                        if (index > 0) HorizontalDivider(color = Line)
                        ReasonRow(strings, entry, zone)
                    }
                    if (entries.size > RECENT_LIMIT) {
                        PillButton(
                            text = if (showAll) strings.reasonsShowLess else strings.reasonsShowAll(entries.size),
                            onClick = { showAll = !showAll },
                            modifier = Modifier.fillMaxWidth(),
                            background = Color.Transparent,
                            color = Ink,
                            border = BorderStroke(2.dp, Ink),
                            height = 48.dp,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            if (!events.isNullOrEmpty()) {
                if (confirmClear) {
                    Card {
                        Text(strings.clearHistoryAsk, fontSize = 16.sp, color = BodyText)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillButton(
                                text = strings.clearHistoryYes,
                                onClick = {
                                    confirmClear = false
                                    onClear()
                                },
                                modifier = Modifier.weight(1f),
                                background = Danger,
                                color = Color.White,
                                height = 48.dp,
                                fontSize = 16.sp
                            )
                            PillButton(
                                text = strings.clearHistoryNo,
                                onClick = { confirmClear = false },
                                modifier = Modifier.weight(1f),
                                background = Color.Transparent,
                                color = Ink,
                                border = BorderStroke(2.dp, Ink),
                                height = 48.dp,
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    PillButton(
                        text = strings.clearHistory,
                        onClick = { confirmClear = true },
                        modifier = Modifier.fillMaxWidth(),
                        background = Color.Transparent,
                        color = Danger,
                        border = BorderStroke(2.dp, Danger),
                        height = 52.dp,
                        fontSize = 17.sp
                    )
                }
            }
            Text(strings.historyStaysHere(History.RETENTION_DAYS), fontSize = 14.sp, color = Muted)
        }
    }
}

@Composable
private fun ReasonRow(strings: Strings, entry: ReasonEntry, zone: ZoneId) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        entry.chip?.let { Text(strings.chipLabel(it), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Green) }
        if (entry.text.isNotBlank()) Text("“${entry.text}”", fontSize = 17.sp, color = BodyText)
        val parts = buildList<String> {
            add(Insights.stamp(entry.at, zone, strings.weekdays))
            add(entry.app.label)
            add(strings.entryAsked(entry.askedMinutes))
            entry.watchedMs?.let { add(strings.entryWatched(strings.duration(Insights.wholeMinutes(it)))) }
        }
        Text(parts.joinToString(" · "), fontSize = 14.sp, color = Muted)
    }
}

// ---------------------------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------------------------

@Composable
private fun BackAndTitle(strings: Strings, title: String, onBack: () -> Unit) {
    PillButton(
        text = "← ${strings.back}",
        onClick = onBack,
        background = Color.Transparent,
        color = Ink,
        height = 48.dp,
        fontSize = 17.sp
    )
    Text(title, fontSize = 36.sp, lineHeight = 45.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun RangePicker(strings: Strings, options: List<Range>, selected: Range, onSelect: (Range) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val on = option == selected
            val shape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (on) Ink else Color.Transparent)
                    .border(2.dp, Ink, shape)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(option) }
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    strings.rangeLabel(option),
                    color = if (on) Color.White else Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (on) Ink else Color.Transparent)
            .border(1.5.dp, Ink, shape)
            .selectable(selected = on, role = Role.RadioButton) { onClick() }
            .heightIn(min = 40.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (on) Color.White else Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier, white: Boolean = false) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (white) Color.White else Paper)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center)
    }
}

/** A horizontal bar with a name at the left and a number at the right. */
@Composable
private fun BarRow(label: String, value: Int, max: Int, color: Color, valueText: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(label, Modifier.width(112.dp), fontSize = 15.sp)
        Box(
            Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(EmptySlot)
        ) {
            if (value > 0 && max > 0) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth((value.toFloat() / max).coerceIn(0.04f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
        }
        Text(valueText, Modifier.widthIn(min = 40.dp), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, fontSize = 14.sp, color = BodyText)
    }
}

/**
 * One stacked bar per day: green is "left on my own", grey is "sent back by Ruko", orange is "pass used".
 * Up to a week each day gets its weekday name; for longer spans only the first and the last date are named.
 */
@Composable
private fun DayChart(strings: Strings, days: List<DayBucket>, chartHeight: Dp, showCounts: Boolean) {
    val maxStops = (days.maxOfOrNull { it.stops } ?: 0).coerceAtLeast(1)
    val gap = if (days.size > 7) 2.dp else 6.dp
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.Bottom) {
            days.forEach { day ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (showCounts) Text(if (day.stops > 0) day.stops.toString() else " ", fontSize = 12.sp, color = Muted)
                    DayBar(day, maxStops, chartHeight)
                }
            }
        }
        if (days.size <= 7) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                days.forEach { day ->
                    Text(
                        strings.weekdays.getOrElse(day.date.dayOfWeek.value - 1) { "" },
                        Modifier.weight(1f),
                        fontSize = 12.sp,
                        color = Muted,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        } else if (days.isNotEmpty()) {
            val format = DateTimeFormatter.ofPattern("dd/MM")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(days.first().date.format(format), fontSize = 12.sp, color = Muted)
                Text(days.last().date.format(format), fontSize = 12.sp, color = Muted)
            }
        }
    }
}

@Composable
private fun DayBar(day: DayBucket, maxStops: Int, height: Dp) {
    val total = day.stops
    Column(
        Modifier
            .fillMaxWidth()
            .height(height),
        verticalArrangement = Arrangement.Bottom
    ) {
        if (total == 0) {
            // A thin line, so a quiet day still shows in the chart.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(EmptySlot)
            )
        } else {
            val free = maxStops - total
            if (free > 0) Spacer(Modifier.weight(free.toFloat()))
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(total.toFloat())
                    .clip(RoundedCornerShape(4.dp))
            ) {
                if (day.passes > 0) Box(Modifier.fillMaxWidth().weight(day.passes.toFloat()).background(Orange))
                if (day.sentBack > 0) Box(Modifier.fillMaxWidth().weight(day.sentBack.toFloat()).background(Muted))
                if (day.wentBack > 0) Box(Modifier.fillMaxWidth().weight(day.wentBack.toFloat()).background(Green))
            }
        }
    }
}
