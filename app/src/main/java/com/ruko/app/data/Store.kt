package com.ruko.app.data

import android.content.Context
import com.ruko.app.core.ColorChoice
import com.ruko.app.core.Language
import com.ruko.app.core.Logo
import com.ruko.app.core.Relief
import com.ruko.app.core.RuleSettings
import com.ruko.app.core.TargetApp
import java.time.LocalDate

/** Today's numbers. They start again from zero at midnight. */
data class DayStats(val shown: Int, val wentBack: Int, val passesUsed: Int)

/** Everything Ruko remembers. It stays on the phone. */
class Store(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ruko", Context.MODE_PRIVATE)

    var language: Language
        get() = Language.entries.firstOrNull { it.name == prefs.getString("language", null) } ?: Language.HINGLISH
        set(value) = prefs.edit().putString("language", value.name).apply()

    /** The Color scheme of the Appearance page. A fresh install follows the phone (System). */
    var colorChoice: ColorChoice
        get() = ColorChoice.entries.firstOrNull { it.name == prefs.getString("color_choice", null) } ?: ColorChoice.SYSTEM
        set(value) = prefs.edit().putString("color_choice", value.name).apply()

    /** The logo the user picked on the Appearance page (also the launcher icon). The default is A. */
    var logo: Logo
        get() = Logo.entries.firstOrNull { it.name == prefs.getString("logo", null) } ?: Logo.A
        set(value) = prefs.edit().putString("logo", value.name).apply()

    var setupDone: Boolean
        get() = prefs.getBoolean("setup_done", false)
        set(value) = prefs.edit().putBoolean("setup_done", value).apply()

    /**
     * The user's Notification toggle: may Ruko show its notifications (the quiet "running" one and the
     * "turned off" reminder)? Before the toggle existed Setup made notifications compulsory, so a user who had
     * finished Setup already had them on; that stays the default for them. A fresh install starts OFF.
     */
    var notificationsOn: Boolean
        get() = if (prefs.contains("notifications_on")) prefs.getBoolean("notifications_on", false) else setupDone
        set(value) = prefs.edit().putBoolean("notifications_on", value).apply()

    /** Set while Ruko has muted the media volume, so a restarted service can undo it. */
    var mutedByUs: Boolean
        get() = prefs.getBoolean("muted_by_us", false)
        set(value) = prefs.edit().putBoolean("muted_by_us", value).apply()

    /** While on, the service writes what it sees on screen (IDs, classes, sizes) for Detection tools. */
    var detectionReport: Boolean
        get() = prefs.getBoolean("detection_report", false)
        set(value) = prefs.edit().putBoolean("detection_report", value).apply()

    /** View-ID pieces the user added for one app, as typed. */
    fun extraIds(app: TargetApp): String = prefs.getString("extra_${app.name}", "").orEmpty()

    fun setExtraIds(app: TargetApp, value: String) {
        prefs.edit().putString("extra_${app.name}", value.take(200)).apply()
    }

    /** A maker's settings screen that was listed by the phone but failed to open: its button is hidden from then on. */
    fun screenFailed(className: String): Boolean = prefs.getBoolean("screen_failed_$className", false)

    fun markScreenFailed(className: String) {
        prefs.edit().putBoolean("screen_failed_$className", true).apply()
    }

    val lastReason: String
        get() = prefs.getString("last_reason", "").orEmpty()

    fun settings(): RuleSettings {
        val defaults = RuleSettings()
        return RuleSettings(
            dailyPasses = prefs.getInt("daily_passes", defaults.dailyPasses),
            growingWait = prefs.getBoolean("growing_wait", defaults.growingWait),
            nightBlock = prefs.getBoolean("night_block", defaults.nightBlock),
            swipeStop = prefs.getBoolean("swipe_stop", defaults.swipeStop),
            strict = prefs.getBoolean("strict", defaults.strict),
            reliefMinutes = Relief.clampMinutes(prefs.getInt("relief_minutes", defaults.reliefMinutes))
        )
    }

    fun save(settings: RuleSettings) {
        prefs.edit()
            .putInt("daily_passes", settings.dailyPasses)
            .putBoolean("growing_wait", settings.growingWait)
            .putBoolean("night_block", settings.nightBlock)
            .putBoolean("swipe_stop", settings.swipeStop)
            .putBoolean("strict", settings.strict)
            .putInt("relief_minutes", Relief.clampMinutes(settings.reliefMinutes))
            .apply()
    }

    fun isBlocked(app: TargetApp): Boolean = prefs.getBoolean("block_${app.name}", true)

    fun setBlocked(app: TargetApp, blocked: Boolean) {
        prefs.edit().putBoolean("block_${app.name}", blocked).apply()
    }

    /** Free minutes used today, in milliseconds. Starts again from zero at midnight. */
    fun reliefUsedMs(): Long {
        if (prefs.getString("relief_day", null) != LocalDate.now().toString()) return 0L
        return prefs.getLong("relief_used_ms", 0L)
    }

    fun addReliefUsedMs(ms: Long) {
        if (ms <= 0L) return
        prefs.edit()
            .putString("relief_day", LocalDate.now().toString())
            .putLong("relief_used_ms", reliefUsedMs() + ms)
            .apply()
    }

    fun today(): DayStats {
        if (prefs.getString("day", null) != LocalDate.now().toString()) return DayStats(0, 0, 0)
        return DayStats(
            shown = prefs.getInt("shown", 0),
            wentBack = prefs.getInt("went_back", 0),
            passesUsed = prefs.getInt("passes_used", 0)
        )
    }

    fun recordShown() = write(today().let { it.copy(shown = it.shown + 1) })

    fun recordWentBack() = write(today().let { it.copy(wentBack = it.wentBack + 1) })

    fun recordPass(reason: String) {
        write(today().let { it.copy(passesUsed = it.passesUsed + 1) })
        prefs.edit().putString("last_reason", reason.trim()).apply()
    }

    private fun write(stats: DayStats) {
        prefs.edit()
            .putString("day", LocalDate.now().toString())
            .putInt("shown", stats.shown)
            .putInt("went_back", stats.wentBack)
            .putInt("passes_used", stats.passesUsed)
            .apply()
    }
}
