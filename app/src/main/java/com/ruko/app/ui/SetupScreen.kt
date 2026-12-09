package com.ruko.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Language
import com.ruko.app.core.Strings

@Composable
fun SetupScreen(
    strings: Strings,
    language: Language,
    onLanguage: (Language) -> Unit,
    accessibilityOn: Boolean,
    overlayAllowed: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenOverlay: () -> Unit,
    onStart: () -> Unit,
    batteryOk: Boolean = true,
    onRequestBattery: () -> Unit = {},
    onOpenAutostart: () -> Unit = {},
    onOpenBatterySaver: () -> Unit = {},
    notificationsOk: Boolean = true,
    onOpenNotifications: () -> Unit = {},
    errorLog: String = "",
    onClearError: () -> Unit = {}
) {
    Screen(
        bottom = {
            PillButton(
                text = strings.start,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                background = Orange,
                color = Ink,
                height = 56.dp,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                enabled = accessibilityOn && overlayAllowed && notificationsOk
            )
        }
    ) {
        LanguagePicker(language, onLanguage)
        Text(strings.setupTitle, fontSize = 38.sp, lineHeight = 46.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.setupIntro, fontSize = 17.sp, color = BodyText)
        Card {
            Text(strings.accessibilityTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.accessibilityText, color = BodyText)
            PermissionButton(accessibilityOn, strings.openSettings, strings.granted, onOpenAccessibility)
            if (!accessibilityOn) {
                Text(strings.restrictedHint, fontSize = 14.sp, color = Muted)
                PillButton(
                    text = strings.openAppInfo,
                    onClick = onOpenAppInfo,
                    modifier = Modifier.fillMaxWidth(),
                    background = Color.White,
                    color = Ink,
                    height = 48.dp,
                    fontSize = 15.sp
                )
            }
        }
        Card {
            Text(strings.overlayTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.overlayText, color = BodyText)
            PermissionButton(overlayAllowed, strings.allow, strings.granted, onOpenOverlay)
        }
        Card {
            Text(strings.batteryTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.batteryText, color = BodyText)
            PermissionButton(batteryOk, strings.batteryButton, strings.granted, onRequestBattery)
            PermissionButton(notificationsOk, strings.notifButton, strings.granted, onOpenNotifications)
            for ((label, action) in listOf(
                strings.autostartButton to onOpenAutostart,
                strings.batterySaverButton to onOpenBatterySaver
            )) {
                PillButton(
                    text = label,
                    onClick = action,
                    modifier = Modifier.fillMaxWidth(),
                    background = Color.White,
                    color = Ink,
                    height = 48.dp,
                    fontSize = 15.sp
                )
            }
        }
        if (errorLog.isNotEmpty()) {
            Card {
                Text(strings.errorTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(strings.errorHint, fontSize = 14.sp, color = Muted)
                SelectionContainer {
                    Text(errorLog, fontSize = 12.sp, lineHeight = 16.sp, color = BodyText)
                }
                PillButton(
                    text = strings.errorClear,
                    onClick = onClearError,
                    modifier = Modifier.fillMaxWidth(),
                    background = Color.White,
                    color = Ink,
                    height = 48.dp,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun PermissionButton(done: Boolean, label: String, doneLabel: String, onClick: () -> Unit) {
    PillButton(
        text = if (done) doneLabel else label,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        background = if (done) Green else Ink,
        height = 48.dp,
        fontSize = 17.sp
    )
}
