package com.ruko.app.data

import android.content.Context
import android.content.pm.PackageManager
import com.ruko.app.core.TargetApp

/** Asks the phone which of the three apps are installed. Their package names are listed under <queries>. */
object InstalledApps {

    fun read(context: Context): Set<TargetApp> =
        TargetApp.entries.filter { isInstalled(context.packageManager, it.packageName) }.toSet()

    private fun isInstalled(packages: PackageManager, packageName: String): Boolean = try {
        packages.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
