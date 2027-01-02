package com.ruko.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ruko.app.core.NotificationRule
import com.ruko.app.core.NotificationRule.Turn
import com.ruko.app.core.Strings

/** Where the Notification control is shown, and so how it looks. */
enum class NotificationStyle {
    /** The first-run Setup screen: a card with a button. */
    SETUP_CARD,

    /** The Settings page: a card with a switch. */
    SWITCH_CARD,

    /** The Permissions page: a card with an on / off pill and a button. */
    PERMISSION_CARD
}

/**
 * The Notification control, with the rules of [NotificationRule].
 *
 * Nothing but the toggle shows at first. The "Permission Denied" section appears right below it only after a
 * refusal and goes away by itself when the user comes back with notifications turned on ([resumes] goes up on every
 * onResume of the activity). The saved state is [enabled]; the caller stores it in [onEnabledChange].
 * The switch is the design's own [RukoSwitch].
 */
@Composable
fun NotificationToggle(
    strings: Strings,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    resumes: Int,
    style: NotificationStyle = NotificationStyle.SWITCH_CARD,
    // Setup turns the toggle on by itself on Android 12 and older. The Permissions page must not: a user who
    // switched Notification off in Settings would find it on again.
    autoOnOldAndroid: Boolean = true
) {
    val context = LocalContext.current
    var deniedShown by rememberSaveable { mutableStateOf(false) }
    // While the system popup is open the toggle shows ON; a refusal puts it back OFF.
    var asking by remember { mutableStateOf(false) }

    fun apply(turn: Turn) {
        when (turn) {
            Turn.KEEP_ON -> {
                onEnabledChange(true)
                deniedShown = false
            }
            Turn.DENY -> {
                onEnabledChange(false)
                deniedShown = true
            }
            Turn.ASK_PERMISSION -> Unit
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        asking = false
        apply(NotificationRule.onPermissionResult(granted))
    }

    // Back from system settings (or any return to the screen): hide the denied section once notifications are on.
    LaunchedEffect(resumes) {
        deniedShown = NotificationRule.deniedSectionAfterResume(deniedShown, systemEnabled(context))
    }

    fun turnOn() {
        val granted = Build.VERSION.SDK_INT < NotificationRule.RUNTIME_PERMISSION_SDK ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        val turn = NotificationRule.onTurnedOn(Build.VERSION.SDK_INT, systemEnabled(context), granted)
        if (turn == Turn.ASK_PERMISSION) {
            asking = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            apply(turn)
        }
    }

    // Setup, Android 12 and older: there is no permission to ask for, so the card is simply done (and the
    // notification is on, as it would be after the user allowed it on a newer Android).
    val isSetup = style == NotificationStyle.SETUP_CARD
    LaunchedEffect(isSetup) {
        if (isSetup && autoOnOldAndroid &&
            Build.VERSION.SDK_INT < NotificationRule.RUNTIME_PERMISSION_SDK && !enabled && systemEnabled(context)
        ) {
            onEnabledChange(true)
        }
    }

    val deniedNote: @Composable ColumnScope.() -> Unit = {
        if (deniedShown) {
            Text(strings.notifDenied, fontSize = 15.sp, lineHeight = 22.sp, color = BodyText)
            ActionButton(strings.openSettings, onClick = { openNotificationSettings(context) }, primary = false)
        }
    }

    when (style) {
        NotificationStyle.SETUP_CARD -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val done = enabled && notificationsAllowed(context)
            Text(strings.notifTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.notifText, color = BodyText)
            // The button asks Android's own permission popup right away (Android 13 and newer).
            PermissionButton(done, strings.allow, strings.granted) { if (!done) turnOn() }
            if (deniedShown) {
                Text(strings.notifDenied, fontSize = 15.sp, color = BodyText)
                OutlinedPill(strings.openSettings, onClick = { openNotificationSettings(context) })
            }
        }

        NotificationStyle.SWITCH_CARD -> SwitchCard(
            title = strings.notifTitle,
            description = strings.notifSettingsText,
            checked = enabled || asking,
            onChange = { on -> if (!on) onEnabledChange(false) else turnOn() },
            extra = deniedNote
        )

        NotificationStyle.PERMISSION_CARD -> {
            val done = enabled && notificationsAllowed(context)
            PermissionCard(
                title = strings.notifTitle,
                status = done,
                onLabel = strings.statusOn,
                offLabel = strings.off,
                text = strings.permNotifText
            ) {
                if (done) {
                    ActionButton(strings.permOpenSettings, onClick = { openNotificationSettings(context) }, primary = false)
                } else {
                    ActionButton(strings.allow, onClick = { turnOn() }, primary = true)
                }
                deniedNote()
            }
        }
    }
}

private fun openNotificationSettings(context: android.content.Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        )
    } catch (e: Exception) {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(android.net.Uri.fromParts("package", context.packageName, null))
        )
    }
}

private fun systemEnabled(context: android.content.Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

/** Android 13+: the permission is granted. Older: notifications are not switched off in the system settings. */
private fun notificationsAllowed(context: android.content.Context): Boolean =
    if (Build.VERSION.SDK_INT >= NotificationRule.RUNTIME_PERMISSION_SDK) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        systemEnabled(context)
    }
