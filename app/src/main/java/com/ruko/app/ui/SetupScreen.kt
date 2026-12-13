package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Language
import com.ruko.app.core.SetupPlan
import com.ruko.app.core.SetupPlan.Step
import com.ruko.app.core.Strings

/**
 * Cards 1 to 3 are the permissions Ruko cannot work without: the same on every phone, numbered by [SetupPlan].
 * The last card holds extras that differ from phone to phone, so it has no number and the heading promises none.
 */
@Composable
fun SetupScreen(
    strings: Strings,
    language: Language,
    onLanguage: (Language) -> Unit,
    accessibilityOn: Boolean,
    overlayAllowed: Boolean,
    notificationsOk: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenNotifications: () -> Unit,
    onStart: () -> Unit,
    batteryOk: Boolean = true,
    onRequestBattery: () -> Unit = {},
    showAutostart: Boolean = false,
    onOpenAutostart: () -> Unit = {},
    showBatterySaver: Boolean = false,
    onOpenBatterySaver: () -> Unit = {},
    showXiaomiHelp: Boolean = false,
    onXiaomiHelp: () -> Unit = {}
) {
    val canStart = SetupPlan.canStart(SetupPlan.done(accessibilityOn, overlayAllowed, notificationsOk))
    Screen(
        bottom = {
            PillButton(
                text = strings.start,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                background = if (canStart) Orange else EmptySlot,
                color = if (canStart) Ink else BodyText,
                height = 56.dp,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                enabled = canStart,
                disabledAlpha = 1f
            )
        }
    ) {
        LanguagePicker(language, onLanguage)
        Text(strings.setupTitle, fontSize = 38.sp, lineHeight = 46.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.setupIntro, fontSize = 17.sp, color = BodyText)

        Card {
            Text(numbered(Step.ACCESSIBILITY, strings.accessibilityTitle), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.accessibilityText, color = BodyText)
            PermissionButton(accessibilityOn, strings.openSettings, strings.granted, onOpenAccessibility)
            if (!accessibilityOn) {
                Text(strings.restrictedHint, fontSize = 14.sp, color = Muted)
                OutlinedPill(strings.openAppInfo, onOpenAppInfo)
            }
        }
        Card {
            Text(numbered(Step.OVERLAY, strings.overlayTitle), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.overlayText, color = BodyText)
            PermissionButton(overlayAllowed, strings.allow, strings.granted, onOpenOverlay)
        }
        Card {
            Text(numbered(Step.NOTIFICATIONS, strings.notifTitle), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.notifText, color = BodyText)
            PermissionButton(notificationsOk, strings.notifButton, strings.granted, onOpenNotifications)
        }

        // Extras: not needed to start, and the list differs from phone to phone.
        Card {
            Text(strings.batteryTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.keepOptional, fontSize = 14.sp, color = Muted)
            Text(strings.batteryText, color = BodyText)
            PermissionButton(batteryOk, strings.batteryButton, strings.granted, onRequestBattery)
            // Maker screens: only the ones this phone really has (decided in MainActivity).
            if (showAutostart) OutlinedPill(strings.autostartButton, onOpenAutostart)
            if (showBatterySaver) OutlinedPill(strings.batterySaverButton, onOpenBatterySaver)
            if (showXiaomiHelp) {
                PillButton(
                    text = strings.xiaomiLink,
                    onClick = onXiaomiHelp,
                    modifier = Modifier.fillMaxWidth(),
                    background = Color.Transparent,
                    color = Ink,
                    height = 48.dp,
                    fontSize = 15.sp,
                    textDecoration = TextDecoration.Underline
                )
            }
        }
    }
}

private fun numbered(step: Step, title: String): String = "${SetupPlan.number(step)}. $title"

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

/** The quieter button: white with a dark outline (for things that are not the main step). */
@Composable
internal fun OutlinedPill(text: String, onClick: () -> Unit, height: Dp = 48.dp) {
    PillButton(
        text = text,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        background = Color.White,
        color = Ink,
        border = BorderStroke(2.dp, Ink),
        height = height,
        fontSize = 16.sp
    )
}
