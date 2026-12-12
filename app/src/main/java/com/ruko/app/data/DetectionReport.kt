package com.ruko.app.data

import android.content.Context
import com.ruko.app.core.ReportLog
import com.ruko.app.core.TargetApp
import java.io.File

/**
 * What the scanner saw on screen, for Detection tools. Only view IDs, classes and sizes are written,
 * never the text of the screen. Each app has its own file in the app's private folder, with the last
 * few different screens of that app.
 */
object DetectionReport {

    /** The single file of the first version, which kept only the last 6000 characters of everything. */
    private const val OLD_FILE = "detection_report.txt"

    @Synchronized
    fun append(context: Context, app: TargetApp, text: String) {
        runCatching {
            val file = file(context, app)
            val old = if (file.exists()) ReportLog.split(file.readText()) else emptyList()
            file.writeText(ReportLog.add(old, text).joinToString(""))
        }
    }

    @Synchronized
    fun read(context: Context): String = runCatching {
        TargetApp.entries
            .map { file(context, it) }
            .filter { it.exists() }
            .joinToString("\n") { it.readText() }
    }.getOrDefault("")

    @Synchronized
    fun clear(context: Context) {
        runCatching {
            TargetApp.entries.forEach { file(context, it).delete() }
            File(context.applicationContext.filesDir, OLD_FILE).delete()
        }
    }

    private fun file(context: Context, app: TargetApp) =
        File(context.applicationContext.filesDir, "detection_report_${app.name.lowercase()}.txt")
}
