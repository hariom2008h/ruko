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
 * Cards 1 and 2 are the permissions Ruko cannot work without: the same on every phone, numbered by [SetupPlan].
 * The Notification toggle and the last card (extras that differ from phone to phone) have no number, and the
 * heading promises none.
 */
@Composable
fun SetupScreen(
    strings: Strings,
    language: Language,
    onLanguage: (Language) -> Unit,
    accessibilityOn: Boolean,
    overlayAllowed: Boolean,
    notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    resumes: Int,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenOverlay: () -> Unit,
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
    val canStart = SetupPlan.canStart(SetupPlan.done(accessibilityOn, overlayAllowed))
    Screen(
        bottom = {
            PillButton(
                text = strings.start,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                background = if (canStart) Orange else EmptySlot,
                color = if (canStart) OnOrange else BodyText,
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

        AccessibilityCard(
            strings, numbered(Step.ACCESSIBILITY, strings.accessibilityTitle), accessibilityOn,
            onOpenAccessibility, onOpenAppInfo
        )
        OverlayCard(strings, numbered(Step.OVERLAY, strings.overlayTitle), overlayAllowed, onOpenOverlay)
        // Not a required step (since 14 Dec). A card with a button like the others: it opens Android's own
        // permission popup, and on Android 12 and older (no permission) it is simply done.
        Card {
            NotificationToggle(strings, notificationsOn, onNotificationsChange, resumes, style = NotificationStyle.SETUP_CARD)
        }

        // Extras: not needed to start, and the list differs from phone to phone.
        BatteryCard(
            strings, batteryOk, onRequestBattery,
            showAutostart, onOpenAutostart, showBatterySaver, onOpenBatterySaver, showXiaomiHelp, onXiaomiHelp
        )
    }
}

private fun numbered(step: Step, title: String): String = "${SetupPlan.number(step)}. $title"

/** Used by the Setup screen and the Permissions page, so both look and behave the same. */
@Composable
internal fun AccessibilityCard(
    strings: Strings,
    title: String,
    on: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    Card {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.accessibilityText, color = BodyText)
        PermissionButton(on, strings.openSettings, strings.granted, onOpenAccessibility)
        if (!on) {
            Text(strings.restrictedHint, fontSize = 14.sp, color = Muted)
            OutlinedPill(strings.openAppInfo, onOpenAppInfo)
        }
    }
}

@Composable
internal fun OverlayCard(strings: Strings, title: String, allowed: Boolean, onOpenOverlay: () -> Unit) {
    Card {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.overlayText, color = BodyText)
        PermissionButton(allowed, strings.allow, strings.granted, onOpenOverlay)
    }
}

@Composable
internal fun BatteryCard(
    strings: Strings,
    batteryOk: Boolean,
    onRequestBattery: () -> Unit,
    showAutostart: Boolean,
    onOpenAutostart: () -> Unit,
    showBatterySaver: Boolean,
    onOpenBatterySaver: () -> Unit,
    showXiaomiHelp: Boolean,
    onXiaomiHelp: () -> Unit
) {
    Card {
        Text(strings.batteryTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.keepOptional, fontSize = 14.sp, color = Muted)
        Text(strings.batteryText, color = BodyText)
        PermissionButton(batteryOk, strings.batteryButton, strings.granted, onRequestBattery)
        // Maker screens: only the ones this phone really has (decided in MainActivity). On Xiaomi / HyperOS the
        // same buttons are on the help page below, so the card keeps just the one main button and the link.
        if (showAutostart && !showXiaomiHelp) OutlinedPill(strings.autostartButton, onOpenAutostart)
        if (showBatterySaver && !showXiaomiHelp) OutlinedPill(strings.batterySaverButton, onOpenBatterySaver)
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

@Composable
internal fun PermissionButton(done: Boolean, label: String, doneLabel: String, onClick: () -> Unit) {
    PillButton(
        text = if (done) doneLabel else label,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        background = if (done) Green else Ink,
        color = if (done) Color.White else OnInk,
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
        background = CardBg,
        color = Ink,
        border = BorderStroke(2.dp, Ink),
        height = height,
        fontSize = 16.sp
    )
}
