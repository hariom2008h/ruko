package com.ruko.app

import android.app.ActivityManager
import android.app.Application
import android.os.Build
import com.ruko.app.data.CrashLog
import com.ruko.app.service.Diagnostics
import java.time.Instant
import java.time.ZoneId

/** Writes any crash to [CrashLog] before Android ends the process. */
class RukoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashLog.note(this, "app process started")
        noteWhyLastProcessEnded()
        Diagnostics.start(this)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            CrashLog.write(this, "crash in thread ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
    }

    /**
     * Android remembers why the last processes of this app ended. If a phone's battery manager killed
     * Ruko, the reason and its description say so. Needs Android 11 or newer.
     */
    private fun noteWhyLastProcessEnded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        runCatching {
            val manager = getSystemService(ActivityManager::class.java)
            for (info in manager.getHistoricalProcessExitReasons(packageName, 0, 3)) {
                val time = Instant.ofEpochMilli(info.timestamp).atZone(ZoneId.systemDefault()).toLocalTime().withNano(0)
                CrashLog.note(
                    this,
                    "earlier process ended at $time: ${reasonName(info.reason)} (${info.reason}), ${info.description.orEmpty()}"
                )
            }
        }
    }

    private fun reasonName(reason: Int): String = when (reason) {
        1 -> "exit by itself"
        2 -> "killed by signal"
        3 -> "low memory"
        4 -> "crash"
        5 -> "native crash"
        6 -> "not responding"
        7 -> "failed to start"
        8 -> "permission change"
        9 -> "too many resources"
        10 -> "user request"
        11 -> "user stopped it"
        12 -> "dependency died"
        13 -> "other (the system)"
        14 -> "frozen by the system"
        15 -> "package state change"
        else -> "unknown"
    }
}
