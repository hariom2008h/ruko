package com.ruko.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.ruko.app.core.Page
import com.ruko.app.core.Strings

/**
 * The settings of the app itself, as in the design: three cards that open a page (Appearance, Permissions,
 * Detection tools), the Notification switch, and one group (About, How Ruko works, Debug info).
 * The rules of the pauses are on [RulesScreen].
 */
@Composable
fun SettingsScreen(
    strings: Strings,
    /** Every permission is on: shown as a quiet value on the Permissions card. */
    permissionsAllOn: Boolean,
    notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    resumes: Int,
    versionName: String,
    onOpen: (Page) -> Unit,
    onBack: () -> Unit
) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.settings, strings.back, onBack)

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LinkCard(RIcon.APPEARANCE, strings.appearanceTitle, onClick = { onOpen(Page.APPEARANCE) })
            LinkCard(
                RIcon.PERMISSIONS, strings.permissionsTitle, onClick = { onOpen(Page.PERMISSIONS) },
                value = if (permissionsAllOn) strings.allOn else null
            )
            LinkCard(RIcon.DETECT, strings.detectionTitle, onClick = { onOpen(Page.DETECTION) })
        }

        NotificationToggle(strings, notificationsOn, onNotificationsChange, resumes)

        RowGroup {
            LinkRow(RIcon.INFO, strings.aboutTitle, onClick = { onOpen(Page.ABOUT) }, value = versionName)
            RowDivider()
            LinkRow(RIcon.HOW, strings.howTitle, onClick = { onOpen(Page.HOW) })
            RowDivider()
            LinkRow(RIcon.COPY, strings.debugTitle, onClick = { onOpen(Page.DEBUG) })
        }
    }
}
