package com.ruko.app.core

/**
 * What the Setup screen asks for, in one place, so the card numbers, the Start button and the
 * "does the user still need Setup?" decision can never disagree.
 *
 * Only the permissions Ruko cannot work without are numbered and counted here. They are the same on every phone.
 * Extras that differ from phone to phone (battery, a maker's Auto-start / Battery saver screen) are never counted,
 * which is why the screen's heading does not promise a number.
 */
object SetupPlan {

    enum class Step { ACCESSIBILITY, OVERLAY, NOTIFICATIONS }

    val required: List<Step> = listOf(Step.ACCESSIBILITY, Step.OVERLAY, Step.NOTIFICATIONS)

    /** The number shown on a card: its place among the required steps, starting at 1. */
    fun number(step: Step): Int = required.indexOf(step) + 1

    fun done(accessibilityOn: Boolean, overlayAllowed: Boolean, notificationsOk: Boolean): Set<Step> = buildSet {
        if (accessibilityOn) add(Step.ACCESSIBILITY)
        if (overlayAllowed) add(Step.OVERLAY)
        if (notificationsOk) add(Step.NOTIFICATIONS)
    }

    /** Start is allowed only when every required step is done. */
    fun canStart(done: Set<Step>): Boolean = required.all { it in done }

    /**
     * Setup is shown until the user pressed Start once, and again if the overlay or notification permission is taken
     * away later. If only Accessibility went off after Setup, Home is shown with a banner instead (see ServiceOffBanner).
     */
    fun needsSetup(setupDone: Boolean, overlayAllowed: Boolean, notificationsOk: Boolean): Boolean =
        !setupDone || !overlayAllowed || !notificationsOk
}
