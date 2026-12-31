package com.ruko.app.data

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat

/** The version of the installed Ruko, for the About and Debug info pages. */
object AppInfo {

    data class Info(val versionName: String, val versionCode: Long)

    fun read(context: Context): Info = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        Info(info.versionName ?: "?", PackageInfoCompat.getLongVersionCode(info))
    }.getOrDefault(Info("?", 0))
}
