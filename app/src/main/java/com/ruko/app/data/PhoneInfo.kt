package com.ruko.app.data

import android.os.Build

/**
 * One line about the phone, put at the top of the Detection report when the user copies it, so that a report
 * from another phone can be told apart. It holds no name, number or ID, and it is never sent anywhere by Ruko.
 */
object PhoneInfo {

    fun line(autostartOpens: Boolean, batterySaverOpens: Boolean): String =
        "phone: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}), " +
            "maker screens that open: autostart=${yesNo(autostartOpens)}, battery saver=${yesNo(batterySaverOpens)}"

    private fun yesNo(value: Boolean) = if (value) "yes" else "no"
}
