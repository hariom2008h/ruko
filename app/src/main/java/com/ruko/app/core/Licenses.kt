package com.ruko.app.core

/** One thing Ruko is built with. [asset] is the license text in `app/src/main/assets/licenses/`. */
data class LicenseEntry(val name: String, val license: String, val asset: String)

object Licenses {

    const val APACHE = "Apache-2.0.txt"
    const val OFL = "AnekDevanagari-OFL.txt"

    /** Names of libraries and fonts are proper names, so they are not translated. */
    val all: List<LicenseEntry> = listOf(
        LicenseEntry("Anek Devanagari (font)", "SIL Open Font License 1.1", OFL),
        LicenseEntry("Jetpack Compose", "Apache License 2.0", APACHE),
        LicenseEntry("AndroidX (Activity, Lifecycle, SavedState, Core)", "Apache License 2.0", APACHE),
        LicenseEntry("Kotlin", "Apache License 2.0", APACHE)
    )
}
