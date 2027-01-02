package com.ruko.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Strings

/**
 * Every permission Ruko uses, with where it stands and a button to the right Android screen, as in the design.
 * Internet and "start when the phone turns on" need no button: Android gives them at install (the note at the bottom).
 */
@Composable
fun PermissionsScreen(
    strings: Strings,
    accessibilityOn: Boolean,
    overlayAllowed: Boolean,
    notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    resumes: Int,
    batteryOk: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenOverlay: () -> Unit,
    onRequestBattery: () -> Unit,
    showAutostart: Boolean,
    onOpenAutostart: () -> Unit,
    showBatterySaver: Boolean,
    onOpenBatterySaver: () -> Unit,
    showXiaomiHelp: Boolean,
    onXiaomiHelp: () -> Unit,
    onBack: () -> Unit
) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.permissionsTitle, strings.back, onBack)
        IntroText(strings.permissionsIntro)

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PermissionCard(
                title = strings.accessibilityTitle,
                status = accessibilityOn,
                onLabel = strings.statusOn,
                offLabel = strings.off,
                text = strings.permAccessibilityText
            ) {
                ActionButton(strings.permOpenSettings, onClick = onOpenAccessibility, primary = !accessibilityOn)
                if (!accessibilityOn) {
                    // Android blocks the switch for an app installed from a file until this is allowed.
                    Text(strings.restrictedHint, fontSize = 14.sp, lineHeight = 20.sp, color = Muted)
                    ActionButton(strings.openAppInfo, onClick = onOpenAppInfo, primary = false)
                }
            }

            PermissionCard(
                title = strings.overlayTitle,
                status = overlayAllowed,
                onLabel = strings.statusOn,
                offLabel = strings.off,
                text = strings.permOverlayText
            ) {
                ActionButton(strings.permOpenSettings, onClick = onOpenOverlay, primary = !overlayAllowed)
            }

            NotificationToggle(
                strings, notificationsOn, onNotificationsChange, resumes,
                style = NotificationStyle.PERMISSION_CARD, autoOnOldAndroid = false
            )

            PermissionCard(
                title = strings.permBatteryTitle,
                status = batteryOk,
                onLabel = strings.statusOn,
                offLabel = strings.off,
                text = strings.permBatteryText
            ) {
                if (batteryOk) {
                    ActionButton(strings.permOpenSettings, onClick = onOpenAppInfo, primary = false)
                } else {
                    ActionButton(strings.permAllowBattery, onClick = onRequestBattery, primary = true)
                }
            }
        }

        if (showAutostart || showBatterySaver) {
            Section(strings.xiaomiGroup) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (showAutostart) {
                        PermissionCard(
                            title = strings.permAutostartTitle, status = null, onLabel = "", offLabel = "",
                            text = strings.permAutostartText
                        ) {
                            ActionButton(strings.permOpenShort, onClick = onOpenAutostart, primary = false)
                        }
                    }
                    if (showBatterySaver) {
                        PermissionCard(
                            title = strings.permSaverTitle, status = null, onLabel = "", offLabel = "",
                            text = strings.permSaverText
                        ) {
                            ActionButton(strings.permOpenShort, onClick = onOpenBatterySaver, primary = false)
                        }
                    }
                }
            }
        }

        // The longer Xiaomi / HyperOS help page is not in the design, but it is a feature that must not disappear.
        if (showXiaomiHelp) {
            PillButton(
                text = strings.xiaomiLink,
                onClick = onXiaomiHelp,
                background = Color.Transparent,
                color = Ink,
                height = 48.dp,
                fontSize = 15.sp,
                textDecoration = TextDecoration.Underline
            )
        }

        NoteCard(strings.permissionsNote)
    }
}
