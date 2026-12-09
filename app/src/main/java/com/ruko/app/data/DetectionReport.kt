package com.ruko.app.data

import android.content.Context
import java.io.File

/**
 * What the scanner saw on screen, for Detection tools. Only view IDs, classes and sizes are written,
 * never the text of the screen. The file stays in the app's private folder.
 */
object DetectionReport {

    private const val FILE = "detection_report.txt"
    private const val MAX_CHARS = 6000

    @Synchronized
    fun append(context: Context, text: String) {
        runCatching {
            val file = file(context)
            val old = if (file.exists()) file.readText() else ""
            file.writeText((old + text).takeLast(MAX_CHARS))
        }
    }

    fun read(context: Context): String =
        runCatching { file(context).takeIf { it.exists() }?.readText().orEmpty() }.getOrDefault("")

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)
}
