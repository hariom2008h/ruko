package com.ruko.app.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.ruko.app.MainActivity
import com.ruko.app.core.Strings
import com.ruko.app.data.Store

/** Whether the user has Ruko's accessibility service switched on. */
object ServiceState {
    fun isEnabled(context: Context): Boolean {
        val ours = ComponentName(context, BlockerService::class.java)
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabled.orEmpty().split(':').any { ComponentName.unflattenFromString(it) == ours }
    }
}

/**
 * Tells the user when the service went off. It is started when Android disconnects the service
 * and stops when the service is back, or after [MAX_REMINDERS]. If Android force-stops the whole
 * app, the alarm goes with it and no reminder comes.
 */
object Reminder {

    const val MAX_REMINDERS = 10
    const val EXTRA_COUNT = "count"
    private const val DELAY_MS = 30_000L
    private const val CHANNEL = "ruko_off"
    private const val NOTICE_ID = 4041
    private const val RUNNING_CHANNEL = "ruko_running"
    private const val RUNNING_ID = 4042
    private const val REQUEST = 1001

    fun schedule(context: Context, count: Int = 0) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        // The inexact alarm needs no special permission.
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + DELAY_MS, pending(context, count))
    }

    /** The service is on again: stop the alarm and take the notice away. */
    fun clear(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context, 0))
        context.getSystemService(NotificationManager::class.java).cancel(NOTICE_ID)
    }

    /**
     * A quiet notification that stays while the service is on. Phones such as Xiaomi stop apps
     * that show nothing; the old Shorts Blocker needed this too, so Setup offers it (the user's Notification toggle,
     * on or off since 14 Dec 2026).
     */
    fun showRunning(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val store = Store(context)
        if (!store.notificationsOn || !manager.areNotificationsEnabled()) return
        val strings = Strings.of(store.language)
        manager.createNotificationChannel(
            NotificationChannel(RUNNING_CHANNEL, strings.runningTitle, NotificationManager.IMPORTANCE_MIN)
        )
        val open = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notice = Notification.Builder(context, RUNNING_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(strings.runningTitle)
            .setContentText(strings.runningText)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        manager.notify(RUNNING_ID, notice)
    }

    fun hideRunning(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(RUNNING_ID)
    }

    fun showOff(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val store = Store(context)
        if (!store.notificationsOn || !manager.areNotificationsEnabled()) return
        val strings = Strings.of(store.language)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, strings.offTitle, NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notice = Notification.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(strings.offTitle)
            .setContentText(strings.offText)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTICE_ID, notice)
    }

    private fun pending(context: Context, count: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST,
        Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_COUNT, count),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (ServiceState.isEnabled(context)) {
            Reminder.clear(context)
            return
        }
        val count = intent.getIntExtra(Reminder.EXTRA_COUNT, 0)
        Reminder.showOff(context)
        if (count + 1 < Reminder.MAX_REMINDERS) Reminder.schedule(context, count + 1)
    }
}
