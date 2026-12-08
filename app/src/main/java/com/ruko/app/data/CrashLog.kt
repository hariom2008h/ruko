package com.ruko.app.data

import android.content.Context
import android.util.Log
import java.io.File
import java.time.LocalTime

/**
 * A small log kept on the phone, so the user can see when the service started, when it was
 * stopped and why. The file stays in the app's private folder. Nothing is sent anywhere.
 */
object CrashLog {

    private const val FILE = "last_error.txt"
    private const val MAX_CHARS = 3000

    /** One line: what happened and when. */
    fun note(context: Context, what: String) = append(context, "${stamp()} $what")

    /** An error with its stack trace. */
    fun write(context: Context, where: String, error: Throwable) =
        append(context, "${stamp()} ERROR $where\n${Log.getStackTraceString(error)}")

    fun read(context: Context): String =
        runCatching { file(context).takeIf { it.exists() }?.readText().orEmpty() }.getOrDefault("")

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    @Synchronized
    private fun append(context: Context, text: String) {
        runCatching {
            val file = file(context)
            val old = if (file.exists()) file.readText() else ""
            // Keep the newest part.
            file.writeText((old + text + "\n").takeLast(MAX_CHARS))
        }
    }

    private fun stamp(): String = LocalTime.now().withNano(0).toString()

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)
}
