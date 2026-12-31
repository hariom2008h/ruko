package com.ruko.app.core

/** Every page of the app after the Setup screen. */
enum class Page {
    HOME,
    RULES,
    ANALYTICS,
    DEMO,
    SETTINGS,
    APPEARANCE,
    PERMISSIONS,
    DETECTION,
    ABOUT,
    LICENSES,
    LICENSE_TEXT,
    PRIVACY,
    HOW,
    DEBUG
}

/** Where the Back button (and the system back gesture) goes from each page. */
object Nav {

    fun parent(page: Page): Page = when (page) {
        Page.HOME -> Page.HOME
        Page.RULES, Page.ANALYTICS, Page.DEMO, Page.SETTINGS -> Page.HOME
        Page.APPEARANCE, Page.PERMISSIONS, Page.DETECTION, Page.ABOUT, Page.HOW, Page.DEBUG -> Page.SETTINGS
        Page.LICENSES, Page.PRIVACY -> Page.ABOUT
        Page.LICENSE_TEXT -> Page.LICENSES
    }
}
