package com.ruko.app.core

/** The Color scheme choice on the Appearance page. SYSTEM follows the phone's dark mode. */
enum class ColorChoice { SYSTEM, LIGHT, DARK;

    /** Is the app dark right now? [systemDark] is the phone's own setting. */
    fun isDark(systemDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemDark
        LIGHT -> false
        DARK -> true
    }
}

/** The five Ruko logos. Each has a light variant (orange tile) and a dark variant (ink tile). */
enum class Logo { A, B, C, D, E }

/**
 * The launcher icon is one of ten `activity-alias` entries of the manifest (five logos x light / dark).
 * Exactly one is enabled at a time.
 */
object LauncherIcons {

    const val PACKAGE = "com.ruko.app"

    /** The class name of the alias, as written in the manifest (`.LauncherALight`). */
    fun aliasName(logo: Logo, dark: Boolean): String = "$PACKAGE.Launcher${logo.name}${if (dark) "Dark" else "Light"}"

    val all: List<String> = Logo.entries.flatMap { listOf(aliasName(it, dark = false), aliasName(it, dark = true)) }
}
