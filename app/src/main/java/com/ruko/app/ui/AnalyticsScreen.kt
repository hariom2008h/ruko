package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.DayBucket
import com.ruko.app.core.DayPart
import com.ruko.app.core.History
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Insights
import com.ruko.app.core.Range
import com.ruko.app.core.ReasonEntry
import com.ruko.app.core.Strings
import com.ruko.app.core.Summary
import com.ruko.app.core.TargetApp
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DangerRed = Color(0xFFB3261E)

/** How many reasons the list shows before "show all". */
private const val RECENT_LIMIT = 5

// ---------------------------------------------------------------------------------------------
// The stats page: one page, one scroll
// ---------------------------------------------------------------------------------------------

/**
 * Everything about the user's habit on one scrolling page: the headline, the charts, how long they really watched
 * against what they asked for, and the reasons they wrote. One range picker at the top decides the whole page.
 */
@Composable
fun AnalyticsScreen(
    strings: Strings,
    /** null while the history is still being read. */
    events: List<HistoryEvent>?,
    zone: ZoneId,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    var range by remember { mutableStateOf(Range.WEEK) }
    var showAll by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val now = remember(events) { System.currentTimeMillis() }
    val summary = remember(events, range) { events?.let { Insights.summarize(it, range, now, zone) } }
    val entries = remember(events, range) { (events?.let { Insights.reasonEntries(it, range, now, zone) }).orEmpty() }

    Screen {
        BackAndTitle(strings, strings.analyticsTitle, onBack)
        RangePicker(strings, Range.entries, range) {
            range = it
            showAll = false
        }
        if (summary != null) {
            if (summary.stops == 0 && summary.watchedMs == 0L) {
                Text(strings.habitEmpty, fontSize = 16.sp, color = BodyText)
            } else {
                HabitBody(strings, summary)
                ReasonsCard(strings, entries, zone, showAll) { showAll = !showAll }
            }

            if (!events.isNullOrEmpty()) {
                if (confirmClear) {
                    Card {
                        Text(strings.clearHistoryAsk, fontSize = 16.sp, color = BodyText)
                        PillButton(
                            text = strings.clearHistoryYes,
                            onClick = {
                                confirmClear = false
                                onClear()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            background = DangerRed,
                            color = Color.White,
                            height = 48.dp,
                            fontSize = 16.sp
                        )
                        PillButton(
                            text = strings.clearHistoryNo,
                            onClick = { confirmClear = false },
                            modifier = Modifier.fillMaxWidth(),
                            background = Color.Transparent,
                            color = Ink,
                            border = BorderStroke(2.dp, Ink),
                            height = 48.dp,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    PillButton(
                        text = strings.clearHistory,
                        onClick = { confirmClear = true },
                        modifier = Modifier.fillMaxWidth(),
                        background = Color.Transparent,
                        color = DangerText,
                        border = BorderStroke(2.dp, DangerText),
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
private fun HabitBody(strings: Strings, s: Summary) {
    // The headline: how often Ruko stopped the user, and how often the user left on their own.
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Hero)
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
        Text(strings.habitSelfOf(s.wentBack), fontSize = 16.sp, color = HeroText)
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

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile(s.wentBack.toString(), strings.statSelf, Modifier.weight(1f).fillMaxHeight(), white = true)
        StatTile(s.passes.toString(), strings.statPasses, Modifier.weight(1f).fillMaxHeight(), white = true)
        StatTile(Insights.wholeMinutes(s.watchedMs).toString(), strings.statMinutes, Modifier.weight(1f).fillMaxHeight(), white = true)
    }

    // One bar per day. A single day has nothing to compare, so there is no chart for "today".
    if (s.days.size > 1) {
        Card {
            Text(strings.chartDaily, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            DayChart(strings, s.days, chartHeight = 120.dp, showCounts = s.days.size <= 7)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LegendItem(GreenText, strings.legendSelf)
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

/** The reasons the user wrote, newest first. */
@Composable
private fun ReasonsCard(
    strings: Strings,
    entries: List<ReasonEntry>,
    zone: ZoneId,
    showAll: Boolean,
    onToggleAll: () -> Unit
) {
    Card {
        Text(strings.reasonsRecent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        if (entries.isEmpty()) {
            Text(strings.reasonsEmpty, fontSize = 15.sp, color = Muted)
        } else {
            val shown = if (showAll) entries else entries.take(RECENT_LIMIT)
            shown.forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(color = Line)
                ReasonRow(strings, entry, zone)
            }
            if (entries.size > RECENT_LIMIT) {
                PillButton(
                    text = if (showAll) strings.reasonsShowLess else strings.reasonsShowAll(entries.size),
                    onClick = onToggleAll,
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
}

@Composable
private fun ReasonRow(strings: Strings, entry: ReasonEntry, zone: ZoneId) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("“${entry.text}”", fontSize = 17.sp, color = BodyText)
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
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (on) Ink else Color.Transparent)
                    .border(2.dp, Ink, shape)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(option) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // One line only: a label that wrapped inside a round end looked broken.
                Text(
                    strings.rangeLabel(option),
                    color = if (on) OnInk else Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier, white: Boolean = false) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (white) CardBg else Paper)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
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
                if (day.wentBack > 0) Box(Modifier.fillMaxWidth().weight(day.wentBack.toFloat()).background(GreenText))
            }
        }
    }
}
