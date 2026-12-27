package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Installed
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import com.ruko.app.data.DayStats

@Composable
fun HomeScreen(
    strings: Strings,
    stats: DayStats,
    dailyPasses: Int,
    blocked: Map<TargetApp, Boolean>,
    installed: Set<TargetApp>,
    reliefLeftMinutes: Int?,
    onToggle: (TargetApp, Boolean) -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onTryPause: () -> Unit,
    onAnalytics: () -> Unit,
    // When Accessibility is off after Setup, a banner shows at the top (see ServiceOffBanner).
    serviceOn: Boolean = true,
    showXiaomiHelp: Boolean = false,
    onOpenAccessibility: () -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
    onXiaomiHelp: () -> Unit = {}
) {
    Screen(
        bottom = {
            PillButton(
                text = strings.tryPause,
                onClick = onTryPause,
                modifier = Modifier.fillMaxWidth(),
                background = Orange,
                color = Ink,
                height = 56.dp,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The name takes what the two buttons leave, so the buttons never get squeezed into two lines.
            Text(strings.brand, Modifier.weight(1f), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            PillButton(
                text = strings.rules,
                onClick = onRules,
                background = Color.Transparent,
                color = Ink,
                border = BorderStroke(2.dp, Ink),
                height = 48.dp,
                fontSize = 16.sp
            )
            PillButton(
                text = strings.settings,
                onClick = onSettings,
                background = Color.Transparent,
                color = Ink,
                border = BorderStroke(2.dp, Ink),
                height = 48.dp,
                fontSize = 16.sp
            )
        }

        if (!serviceOn) {
            ServiceOffBanner(strings, showXiaomiHelp, onOpenAccessibility, onOpenAppInfo, onXiaomiHelp)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Ink)
                .padding(28.dp)
        ) {
            Text(strings.youStopped, fontSize = 17.sp, color = MutedOnInk)
            val count = strings.times(stats.wentBack)
            Text(
                count,
                // Longer text, such as "10 times", must still fit on one line.
                fontSize = if (count.length > 7) 64.sp else 88.sp,
                lineHeight = 97.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrangeLight
            )
            Text(strings.wentAhead(stats.passesUsed), fontSize = 17.sp, color = Paper)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val left = (dailyPasses - stats.passesUsed).coerceAtLeast(0)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.passesToday, fontWeight = FontWeight.SemiBold)
                Text(strings.passesLeft(left, dailyPasses))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(dailyPasses) { index ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (index < stats.passesUsed) Orange else EmptySlot)
                    )
                }
            }
        }

        // Free minutes: hidden when they are off, at night, or in strict mode.
        if (reliefLeftMinutes != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.reliefHome, fontWeight = FontWeight.SemiBold)
                Text(strings.reliefLeft(reliefLeftMinutes))
            }
        }

        val shown = Installed.shown(installed)
        Card {
            if (shown.isEmpty()) {
                Text(strings.noAppsInstalled, fontSize = 16.sp, color = BodyText)
            }
            shown.forEachIndexed { index, app ->
                val on = blocked[app] == true
                if (index > 0) HorizontalDivider(color = Line)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = on, role = Role.Switch) { onToggle(app, it) }
                        .heightIn(min = 52.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppBadge(app)
                    Text(app.label, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (on) strings.blocking else strings.off,
                        fontSize = 15.sp,
                        color = if (on) Green else Muted,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        // Apps that are not on this phone: only their names, no logos and no switches.
        val missing = Installed.missing(installed)
        if (shown.isNotEmpty() && missing.isNotEmpty()) {
            Text(strings.alsoSupported(missing.joinToString(", ") { it.label }), fontSize = 15.sp, color = Muted)
        }

        PillButton(
            text = strings.analyticsOpen,
            onClick = onAnalytics,
            modifier = Modifier.fillMaxWidth(),
            background = Color.Transparent,
            color = Ink,
            border = BorderStroke(2.dp, Ink),
            height = 52.dp
        )
    }
}
