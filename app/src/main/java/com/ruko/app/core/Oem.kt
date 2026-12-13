package com.ruko.app.core

/**
 * Settings screens that only some phone makers have (Auto-start, Battery saver).
 *
 * A button for such a screen is shown only if the phone is of that maker AND the screen can really be opened.
 * Only Xiaomi's screens are listed, because they are the only ones taken from the old app and tried on a real phone.
 * Other makers are added when their screen names are known and tested; until then they get no button at all.
 */
object Oem {

    enum class Brand { XIAOMI, OTHER }

    /** One settings screen of a phone maker: the app that owns it and the screen's class. */
    data class Screen(val packageName: String, val className: String)

    private val xiaomiNames = listOf("xiaomi", "redmi", "poco")

    /** Xiaomi, Redmi and Poco all run MIUI / HyperOS. Capital letters do not matter. */
    fun brandOf(manufacturer: String, brand: String): Brand {
        val names = listOf(manufacturer, brand).map { it.lowercase() }
        return if (names.any { name -> xiaomiNames.any { it in name } }) Brand.XIAOMI else Brand.OTHER
    }

    val xiaomiAutostart = Screen("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
    val xiaomiBatterySaver = Screen("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity")

    fun autostart(brand: Brand): Screen? = when (brand) {
        Brand.XIAOMI -> xiaomiAutostart
        Brand.OTHER -> null
    }

    fun batterySaver(brand: Brand): Screen? = when (brand) {
        Brand.XIAOMI -> xiaomiBatterySaver
        Brand.OTHER -> null
    }
}
