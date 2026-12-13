package com.ruko.app.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ruko.app.core.Oem

/**
 * Asks the phone whether a maker's settings screen exists. On Android 11 and newer this only works for packages
 * listed under <queries> in the manifest (com.miui.securitycenter and com.miui.powerkeeper are listed there).
 */
object OemScreens {

    val brand: Oem.Brand
        get() = Oem.brandOf(Build.MANUFACTURER.orEmpty(), Build.BRAND.orEmpty())

    /** The screen, if this phone's maker has it, it can be opened, and opening it did not fail before. */
    fun usable(context: Context, store: Store, screen: Oem.Screen?): Oem.Screen? {
        if (screen == null || store.screenFailed(screen.className)) return null
        val found = runCatching {
            Intent().setComponent(ComponentName(screen.packageName, screen.className)).resolveActivity(context.packageManager) != null
        }.getOrDefault(false)
        return screen.takeIf { found }
    }

    fun autostartIntent(screen: Oem.Screen): Intent =
        Intent().setComponent(ComponentName(screen.packageName, screen.className))

    fun batterySaverIntent(context: Context, screen: Oem.Screen): Intent =
        autostartIntent(screen)
            .putExtra("package_name", context.packageName)
            .putExtra("package_label", "Ruko")
}
