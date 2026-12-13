package com.ruko.app.core

/**
 * Free minutes: a small bank of short-video time per day that needs no pass and no reason.
 * It is shared by the three apps, resets at midnight, and is never given at night (when night block is on)
 * or in strict mode. When it is used up, the normal pause screen and daily passes take over.
 */
object Relief {
    const val MIN_MINUTES = 0
    const val MAX_MINUTES = 30
    const val STEP_MINUTES = 5
    const val DEFAULT_MINUTES = 10

    /** The "free minutes left" message is shown at most this often. */
    const val TOAST_GAP_MS = 60_000L

    fun clampMinutes(minutes: Int): Int = minutes.coerceIn(MIN_MINUTES, MAX_MINUTES)

    /** Milliseconds still free today, never below zero. */
    fun leftMs(budgetMinutes: Int, usedMs: Long): Long =
        (clampMinutes(budgetMinutes) * 60_000L - usedMs).coerceAtLeast(0L)

    /** Whole minutes for showing; a part of a minute counts as a minute, so "0" really means none left. */
    fun leftMinutes(leftMs: Long): Int = ((leftMs + 59_999L) / 60_000L).toInt()

    /** Free minutes work only when set above 0, and not in strict mode or in the night block. */
    fun applies(settings: RuleSettings, hour: Int): Boolean =
        settings.reliefMinutes > 0 && !settings.strict && !(settings.nightBlock && Rules.isNight(hour))

    /** Minutes left to show on Home, or null when the line should be hidden. */
    fun homeMinutes(settings: RuleSettings, hour: Int, usedMs: Long): Int? =
        if (applies(settings, hour)) leftMinutes(leftMs(settings.reliefMinutes, usedMs)) else null
}

/**
 * Measures the time to take off the bank. Call [tick] every second or two with the current time and whether the user
 * is watching blocked video right now; it returns how many milliseconds passed since the last call that were counted.
 * A long gap (the phone slept, the service was stopped) is not counted, so the bank is never charged for time
 * nobody watched.
 */
class ReliefClock {
    private var lastAt = NONE

    fun tick(now: Long, counting: Boolean): Long {
        val before = lastAt
        lastAt = if (counting) now else NONE
        if (!counting || before == NONE) return 0L
        val gap = now - before
        return if (gap in 0..MAX_GAP_MS) gap else 0L
    }

    companion object {
        const val MAX_GAP_MS = 5_000L
        private const val NONE = -1L
    }
}
