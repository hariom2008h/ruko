package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Relief
import com.ruko.app.core.RuleSettings
import com.ruko.app.core.Rules
import com.ruko.app.core.Strings

/** The rules of the pauses. Language and Notification are not rules: they are on the Settings page. */
@Composable
fun RulesScreen(
    strings: Strings,
    settings: RuleSettings,
    onChange: (RuleSettings) -> Unit,
    onDetection: () -> Unit,
    onBack: () -> Unit
) {
    Screen {
        PillButton(
            text = "← ${strings.back}",
            onClick = onBack,
            background = Color.Transparent,
            color = Ink,
            height = 48.dp,
            fontSize = 17.sp
        )
        Text(strings.yourRules, fontSize = 36.sp, lineHeight = 45.sp, fontWeight = FontWeight.ExtraBold)

        // Both number cards share one layout: title, the line under it across the whole card, then the stepper
        // in the middle. (The text used to share a row with the stepper and got squeezed into a narrow column.)
        Card {
            Text(strings.dailyPasses, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.dailyPassesSub, Modifier.fillMaxWidth(), fontSize = 15.sp, color = Muted)
            NumberStepper(
                value = settings.dailyPasses,
                minusLabel = strings.fewer,
                minusEnabled = settings.dailyPasses > Rules.MIN_PASSES,
                onMinus = { onChange(settings.copy(dailyPasses = settings.dailyPasses - 1)) },
                plusLabel = strings.more,
                plusEnabled = settings.dailyPasses < Rules.MAX_PASSES,
                onPlus = { onChange(settings.copy(dailyPasses = settings.dailyPasses + 1)) }
            )
        }

        Card {
            Text(strings.reliefTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.reliefSub, Modifier.fillMaxWidth(), fontSize = 15.sp, color = Muted)
            NumberStepper(
                value = settings.reliefMinutes,
                minusLabel = strings.reliefFewer,
                minusEnabled = settings.reliefMinutes > Relief.MIN_MINUTES,
                onMinus = {
                    onChange(settings.copy(reliefMinutes = Relief.clampMinutes(settings.reliefMinutes - Relief.STEP_MINUTES)))
                },
                plusLabel = strings.reliefMore,
                plusEnabled = settings.reliefMinutes < Relief.MAX_MINUTES,
                onPlus = {
                    onChange(settings.copy(reliefMinutes = Relief.clampMinutes(settings.reliefMinutes + Relief.STEP_MINUTES)))
                }
            )
        }

        Card {
            Toggle(strings.growingWait, strings.growingWaitSub, settings.growingWait) {
                onChange(settings.copy(growingWait = it))
            }
            HorizontalDivider(color = Line)
            Toggle(strings.nightBlock, strings.nightBlockSub, settings.nightBlock) {
                onChange(settings.copy(nightBlock = it))
            }
            HorizontalDivider(color = Line)
            Toggle(strings.swipeStop, strings.swipeStopSub, settings.swipeStop) {
                onChange(settings.copy(swipeStop = it))
            }
            HorizontalDivider(color = Line)
            Toggle(strings.strict, strings.strictSub, settings.strict) {
                onChange(settings.copy(strict = it))
            }
        }

        PillButton(
            text = strings.detectionTitle,
            onClick = onDetection,
            modifier = Modifier.fillMaxWidth(),
            background = Color.White,
            color = Ink,
            border = BorderStroke(2.dp, Ink),
            height = 52.dp,
            fontSize = 16.sp
        )
    }
}

/** "−  N  +", always the same size, so the steppers of different cards sit exactly under each other. */
@Composable
private fun NumberStepper(
    value: Int,
    minusLabel: String,
    minusEnabled: Boolean,
    onMinus: () -> Unit,
    plusLabel: String,
    plusEnabled: Boolean,
    onPlus: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Stepper("−", minusLabel, minusEnabled, onMinus)
        Text(
            "$value",
            Modifier.width(96.dp),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Stepper("+", plusLabel, plusEnabled, onPlus)
    }
}

@Composable
private fun Stepper(symbol: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    // A true circle: the same width and height, and the corner is half of that height.
    PillButton(
        text = symbol,
        onClick = onClick,
        modifier = Modifier
            .size(52.dp)
            .semantics { contentDescription = label },
        background = Color.White,
        color = Ink,
        border = BorderStroke(2.dp, Ink),
        height = 52.dp,
        fontSize = 24.sp,
        enabled = enabled
    )
}

@Composable
internal fun Toggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)
            .heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 15.sp, color = Muted)
        }
        Checkbox(checked = checked, onCheckedChange = null)
    }
}
