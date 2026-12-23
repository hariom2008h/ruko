package com.ruko.app.data

import android.content.Context
import com.ruko.app.core.History
import com.ruko.app.core.HistoryEvent
import java.io.File

/**
 * The history behind the habit and reasons screens: one line per stop, pass or piece of watching time.
 * It is a text file in the app's private folder (the manifest has allowBackup off), and it never leaves the phone.
 * Only what the user chose to type and what Ruko itself counted is written. Nothing from the screen is saved.
 *
 * Every function is safe to call from any thread. A write that fails is skipped, so history can never break the service.
 */
object HistoryStore {

    private const val FILE = "history.log"

    /** A safety limit on the file. 90 days of normal use is far below it. */
    private const val MAX_EVENTS = 40_000

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)

    @Synchronized
    fun add(context: Context, event: HistoryEvent) = addAll(context, listOf(event))

    @Synchronized
    fun addAll(context: Context, events: List<HistoryEvent>) {
        if (events.isEmpty()) return
        runCatching { file(context).appendText(events.joinToString("") { History.encode(it) + "\n" }) }
    }

    /** All lines that can be read. A broken line is skipped. */
    @Synchronized
    fun load(context: Context): List<HistoryEvent> =
        runCatching { file(context).takeIf { it.exists() }?.readText().orEmpty() }
            .getOrDefault("")
            .let { History.parse(it) }

    /** "Itihas mitao": everything is deleted. */
    @Synchronized
    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    /** Drops lines older than [History.RETENTION_DAYS] and, if the file is huge, the oldest ones. */
    @Synchronized
    fun prune(context: Context, now: Long) {
        runCatching {
            val target = file(context)
            if (!target.exists()) return
            val all = History.parse(target.readText())
            val kept = History.retain(all, now).takeLast(MAX_EVENTS)
            if (kept.size == all.size) return
            val temp = File(target.parentFile, "$FILE.tmp")
            temp.writeText(kept.joinToString("") { History.encode(it) + "\n" })
            if (!temp.renameTo(target)) {
                target.writeText(temp.readText())
                temp.delete()
            }
        }
    }
}
