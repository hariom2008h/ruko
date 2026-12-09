package com.ruko.app.service

import android.app.AppOpsManager
import android.app.Application
import android.content.Context
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.ruko.app.data.CrashLog

/**
 * Writes down what Android itself says about Ruko's accessibility service, and when the user's
 * switch changes. Used to find out why the service goes off right after it is switched on.
 */
object Diagnostics {

    private var observer: ContentObserver? = null

    fun start(app: Application) {
        runCatching { describe(app) }
        runCatching { watchSwitch(app) }
    }

    private fun describe(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val mode = runCatching {
                context.getSystemService(AppOpsManager::class.java)
                    .unsafeCheckOpNoThrow("android:access_restricted_settings", Process.myUid(), context.packageName)
            }.getOrNull()
            CrashLog.note(context, "restricted settings: ${modeName(mode)}")
        }
        val manager = context.getSystemService(AccessibilityManager::class.java)
        val ours = manager.installedAccessibilityServiceList.firstOrNull {
            it.resolveInfo.serviceInfo.packageName == context.packageName
        }
        CrashLog.note(
            context,
            if (ours == null) "system does NOT list Ruko's service"
            else "system lists Ruko's service: flags=${ours.flags} capabilities=${ours.capabilities} events=${ours.eventTypes}"
        )
        CrashLog.note(context, "Ruko switched on in settings: ${ServiceState.isEnabled(context)}")
    }

    private fun watchSwitch(app: Application) {
        val watcher = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                CrashLog.note(app, "switch changed, Ruko on: ${ServiceState.isEnabled(app)}")
            }
        }
        observer = watcher
        app.contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
            false,
            watcher
        )
    }

    private fun modeName(mode: Int?): String = when (mode) {
        null -> "could not check"
        AppOpsManager.MODE_ALLOWED -> "allowed (good)"
        AppOpsManager.MODE_IGNORED -> "NOT allowed (ignored)"
        AppOpsManager.MODE_ERRORED -> "NOT allowed (errored)"
        AppOpsManager.MODE_DEFAULT -> "default"
        else -> "mode $mode"
    }
}
