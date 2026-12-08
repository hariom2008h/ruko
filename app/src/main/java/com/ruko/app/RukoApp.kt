package com.ruko.app

import android.app.Application
import com.ruko.app.data.CrashLog

/** Writes any crash to [CrashLog] before Android ends the process. */
class RukoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashLog.note(this, "app process started")
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            CrashLog.write(this, "crash in thread ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
    }
}
