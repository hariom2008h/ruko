package com.ruko.app.core

/** Which of Ruko's apps are on this phone decides what the screens show. */
object Installed {

    /** The apps that are installed, in the usual order (YouTube, Instagram, Snapchat). */
    fun shown(installed: Set<TargetApp>): List<TargetApp> = TargetApp.entries.filter { it in installed }

    /** The apps Ruko supports that this phone does not have. */
    fun missing(installed: Set<TargetApp>): List<TargetApp> = TargetApp.entries.filter { it !in installed }

    /** The app named on the practice pause screen: the first installed one, or null if there is none. */
    fun practiceApp(installed: Set<TargetApp>): TargetApp? = shown(installed).firstOrNull()
}
