package com.ruko.app.data

import android.content.Context
import android.util.Log
import java.io.File
import java.time.Instant

/**
 * Keeps the last error on the phone, so the user can see why the service stopped.
 * The file stays in the app's private folder. Nothing is sent anywhere.
 */
object CrashLog {

    private const val FILE = "last_error.txt"
    private const val MAX_CHARS = 3000

    fun write(context: Context, where: String, error: Throwable) {
        runCatching {
            val text = "${Instant.now()}\n$where\n${Log.getStackTraceString(error)}".take(MAX_CHARS)
            file(context).writeText(text)
        }
    }

    fun read(context: Context): String =
        runCatching { file(context).takeIf { it.exists() }?.readText().orEmpty() }.getOrDefault("")

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)
}
