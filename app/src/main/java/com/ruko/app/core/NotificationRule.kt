package com.ruko.app.core

/**
 * What happens when the user works the Notification toggle. Pure rules (no Android classes) so they can be tested;
 * the screen asks Android for the facts (the SDK version, "are notifications on", "is the permission granted") and
 * passes them in.
 *
 * Android 13 (SDK 33) and newer need the runtime permission POST_NOTIFICATIONS. Older versions have no such
 * permission, so the only thing to check is whether the user switched notifications off in the system settings.
 */
object NotificationRule {

    const val RUNTIME_PERMISSION_SDK = 33

    enum class Turn {
        /** The toggle stays ON, the "Permission Denied" section stays hidden, the ON state is saved. */
        KEEP_ON,

        /** Show the system permission popup and wait for its answer. */
        ASK_PERMISSION,

        /** The toggle goes back OFF (saved as off) and the "Permission Denied" section appears. */
        DENY
    }

    /** The user switched the toggle ON. */
    fun onTurnedOn(sdk: Int, systemEnabled: Boolean, permissionGranted: Boolean): Turn =
        if (sdk >= RUNTIME_PERMISSION_SDK) {
            if (permissionGranted) Turn.KEEP_ON else Turn.ASK_PERMISSION
        } else {
            if (systemEnabled) Turn.KEEP_ON else Turn.DENY
        }

    /** The answer of the system popup. A popup Android suppresses after repeated denials also answers "denied". */
    fun onPermissionResult(granted: Boolean): Turn = if (granted) Turn.KEEP_ON else Turn.DENY

    /** The user is back on the screen (for example from system settings): the denied section goes once notifications are on. */
    fun deniedSectionAfterResume(shown: Boolean, systemEnabled: Boolean): Boolean = shown && !systemEnabled
}
