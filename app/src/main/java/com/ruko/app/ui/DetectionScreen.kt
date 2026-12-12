package com.ruko.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.ReportLog
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp

/** Helps when Shorts or Reels are not caught: a report of what is on screen, and extra view IDs. */
@Composable
fun DetectionScreen(
    strings: Strings,
    reportOn: Boolean,
    onReportOn: (Boolean) -> Unit,
    report: String,
    onCopy: () -> Unit,
    onClear: () -> Unit,
    apps: List<TargetApp>,
    extraIds: Map<TargetApp, String>,
    onExtraIds: (TargetApp, String) -> Unit,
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
        Text(strings.detectionTitle, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.detectionIntro, fontSize = 16.sp, color = BodyText)

        Card {
            Toggle(strings.detectionReportOn, strings.detectionReportSub, reportOn, onReportOn)
            if (report.isEmpty()) {
                Text(strings.reportEmpty, fontSize = 15.sp, color = Muted)
            } else {
                val counts = ReportLog.counts(report)
                Text(
                    strings.reportHas(TargetApp.entries.joinToString(", ") { "${it.label} ${counts[it] ?: 0}" }),
                    fontSize = 14.sp,
                    color = Muted
                )
                SelectionContainer {
                    Text(report, fontSize = 12.sp, lineHeight = 16.sp, color = BodyText, maxLines = 14, overflow = TextOverflow.Ellipsis)
                }
                PillButton(
                    text = strings.copyReport,
                    onClick = onCopy,
                    modifier = Modifier.fillMaxWidth(),
                    background = Ink,
                    height = 48.dp,
                    fontSize = 16.sp
                )
                PillButton(
                    text = strings.clearReport,
                    onClick = onClear,
                    modifier = Modifier.fillMaxWidth(),
                    background = Color.White,
                    color = Ink,
                    height = 48.dp,
                    fontSize = 15.sp
                )
            }
        }

        // Only the apps that are installed have anything to add IDs for.
        if (apps.isNotEmpty()) Card {
            Text(strings.extraIdsTitle, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.extraIdsHint, fontSize = 14.sp, color = Muted)
            for (app in apps) {
                OutlinedTextField(
                    value = extraIds[app].orEmpty(),
                    onValueChange = { onExtraIds(app, it) },
                    label = { Text(app.label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
