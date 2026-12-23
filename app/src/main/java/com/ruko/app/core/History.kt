package com.ruko.app.core

/** The quick reasons the user can tap on the pause screen. Choosing one is optional. */
enum class ReasonChip { BORED, BREAK, WORK, FRIEND, HABIT }

/**
 * What happened. PASS: the user asked to keep watching. WENT_BACK: the user left on their own.
 * SENT_BACK: Ruko sent the user back without asking (night, strict mode, or no overlay permission).
 * WATCH: a piece of real watching time, counted while a pass or the free minutes were running.
 */
enum class EventKind(val code: String) {
    PASS("P"), WENT_BACK("B"), SENT_BACK("S"), WATCH("W");

    companion object {
        fun fromCode(code: String): EventKind? = entries.firstOrNull { it.code == code }
    }
}

/**
 * One line of the history kept on the phone.
 *
 * [at] is when it happened (milliseconds since 1970). A PASS has [askedMinutes], an optional [chip] and the
 * typed [reason]. A WATCH has [watchedMs] and [passAt]: the [at] of the PASS it belongs to, or 0 for free minutes.
 */
data class HistoryEvent(
    val at: Long,
    val kind: EventKind,
    val app: TargetApp,
    val askedMinutes: Int = 0,
    val chip: ReasonChip? = null,
    val reason: String = "",
    val watchedMs: Long = 0L,
    val passAt: Long = 0L
)

/** Turning history events into text lines and back. The file itself is handled in data/HistoryStore.kt. */
object History {
    /** Older lines are dropped. */
    const val RETENTION_DAYS = 90
    const val MAX_REASON_CHARS = 200

    private const val SEPARATOR = "\t"
    private const val FIELDS = 8
    private const val DAY_MS = 86_400_000L

    /** One line without a line break. Tabs and line breaks inside the reason become spaces. */
    fun encode(event: HistoryEvent): String = listOf(
        event.kind.code,
        event.at.toString(),
        event.app.name,
        event.askedMinutes.toString(),
        event.chip?.name.orEmpty(),
        event.watchedMs.toString(),
        event.passAt.toString(),
        cleanReason(event.reason)
    ).joinToString(SEPARATOR)

    /** The event for one line, or null when the line is broken. A broken line is skipped, never a crash. */
    fun decode(line: String): HistoryEvent? {
        val part = line.split(SEPARATOR, limit = FIELDS)
        if (part.size < FIELDS) return null
        val kind = EventKind.fromCode(part[0]) ?: return null
        val at = part[1].toLongOrNull()?.takeIf { it > 0L } ?: return null
        val app = TargetApp.entries.firstOrNull { it.name == part[2] } ?: return null
        val asked = part[3].toIntOrNull()?.takeIf { it >= 0 } ?: return null
        // A chip name this version does not know is kept as "no chip", the rest of the line is still good.
        val chip = ReasonChip.entries.firstOrNull { it.name == part[4] }
        val watched = part[5].toLongOrNull()?.takeIf { it >= 0L } ?: return null
        val passAt = part[6].toLongOrNull()?.takeIf { it >= 0L } ?: return null
        return HistoryEvent(at, kind, app, asked, chip, part[7], watched, passAt)
    }

    fun parse(text: String): List<HistoryEvent> =
        text.lineSequence().filter { it.isNotBlank() }.mapNotNull { decode(it) }.toList()

    /** Only the last [RETENTION_DAYS] days are kept. */
    fun retain(events: List<HistoryEvent>, now: Long): List<HistoryEvent> {
        val oldest = now - RETENTION_DAYS * DAY_MS
        return events.filter { it.at >= oldest }
    }

    fun cleanReason(reason: String): String =
        reason.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim().take(MAX_REASON_CHARS)
}
