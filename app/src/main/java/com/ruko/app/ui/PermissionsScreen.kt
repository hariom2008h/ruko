package com.ruko.app.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Strings

/**
 * Every permission Ruko uses, with where it stands and a button to the right Android screen. The cards are the same
 * ones as on the Setup screen. Internet and "start when the phone turns on" need no button: Android gives them at install.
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
    Screen {
        PageHeader(strings, strings.permissionsTitle, onBack)
        Text(strings.permissionsIntro, fontSize = 17.sp, color = BodyText)

        AccessibilityCard(strings, strings.accessibilityTitle, accessibilityOn, onOpenAccessibility, onOpenAppInfo)
        OverlayCard(strings, strings.overlayTitle, overlayAllowed, onOpenOverlay)
        Card {
            NotificationToggle(
                strings, notificationsOn, onNotificationsChange, resumes,
                asButton = true, autoOnOldAndroid = false
            )
        }
        BatteryCard(
            strings, batteryOk, onRequestBattery,
            showAutostart, onOpenAutostart, showBatterySaver, onOpenBatterySaver, showXiaomiHelp, onXiaomiHelp
        )

        Card {
            Text(strings.permissionsNote, fontSize = 15.sp, color = Muted)
        }
    }
}
