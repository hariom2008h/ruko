package com.ruko.app.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import com.ruko.app.core.Page
import com.ruko.app.core.Strings

/**
 * The settings of the app itself, as a list. Appearance (Language), Permissions and Detection tools are on top, the
 * Notification toggle is in the middle, and About, How Ruko works and Debug info are pinned to the bottom.
 * The rules of the pauses are on [RulesScreen].
 */
@Composable
fun SettingsScreen(
    strings: Strings,
    notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    resumes: Int,
    versionName: String,
    onOpen: (Page) -> Unit,
    onBack: () -> Unit
) {
    Screen(
        bottom = {
            Card {
                NavRow(strings.aboutTitle, onClick = { onOpen(Page.ABOUT) }, value = versionName)
                HorizontalDivider(color = Line)
                NavRow(strings.howTitle, onClick = { onOpen(Page.HOW) })
                HorizontalDivider(color = Line)
                NavRow(strings.debugTitle, onClick = { onOpen(Page.DEBUG) })
            }
        }
    ) {
        PageHeader(strings, strings.settings, onBack)

        Card {
            NavRow(strings.appearanceTitle, onClick = { onOpen(Page.APPEARANCE) })
            HorizontalDivider(color = Line)
            NavRow(strings.permissionsTitle, onClick = { onOpen(Page.PERMISSIONS) })
            HorizontalDivider(color = Line)
            NavRow(strings.detectionTitle, onClick = { onOpen(Page.DETECTION) })
        }

        Card {
            NotificationToggle(strings, notificationsOn, onNotificationsChange, resumes)
        }
    }
}
