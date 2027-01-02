package com.ruko.app.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.ruko.app.core.LauncherIcons
import com.ruko.app.core.Logo

/**
 * Makes the phone's launcher icon match the chosen logo and the app's dark / light look.
 * The icon cannot follow dark mode by itself: it is one of ten aliases, and this enables the right one and disables
 * the others (DONT_KILL_APP, so Ruko keeps running). Call it from the main thread when the app is open.
 *
 * Not checked on a real phone yet: a launcher may show the new icon late, may drop a home-screen shortcut of the old
 * one, and some makers' launchers (Xiaomi / HyperOS) close the app once.
 */
object LauncherIcon {

    /** Returns true if something had to be switched. */
    fun apply(context: Context, logo: Logo, dark: Boolean): Boolean = runCatching {
        val pm = context.packageManager
        val wanted = LauncherIcons.aliasName(logo, dark)
        val enabledNow = LauncherIcons.all.firstOrNull { isEnabled(pm, context, it) }
        if (enabledNow == wanted) return@runCatching false
        // Enable the new one first, so there is never a moment without a launcher icon.
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, wanted),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        LauncherIcons.all.filter { it != wanted }.forEach {
            pm.setComponentEnabledSetting(
                ComponentName(context.packageName, it),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
        true
    }.getOrDefault(false)

    /** The manifest says which alias is on by default; until the app changes it, the system reports "default". */
    private fun isEnabled(pm: PackageManager, context: Context, alias: String): Boolean {
        val component = ComponentName(context.packageName, alias)
        return when (pm.getComponentEnabledSetting(component)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            else -> alias == LauncherIcons.aliasName(Logo.A, dark = false)
        }
    }
}
