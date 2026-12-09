package com.ruko.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ruko.app.data.CrashLog

/**
 * Runs after the phone restarts. Android starts the accessibility service by itself when the user
 * had it on; if it is off, this starts the reminder. The old Shorts Blocker had this receiver too,
 * and Xiaomi's Auto-start list is made of apps that have one.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        runCatching {
            CrashLog.note(context, "phone restarted, Ruko switched on: ${ServiceState.isEnabled(context)}")
            if (!ServiceState.isEnabled(context)) Reminder.schedule(context)
        }
    }
}
