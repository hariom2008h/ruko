package com.ruko.app

import com.ruko.app.core.NotificationRule
import com.ruko.app.core.NotificationRule.Turn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Notification toggle: Android 12 and below, Android 13 and above, the popup's answer, and coming back. */
class NotificationRuleTest {

    private val android12 = 32
    private val android13 = 33
    private val android15 = 35

    // --- turning ON, Android 12 and below (no runtime permission) ---

    @Test
    fun onOldAndroidEnabledNotificationsKeepTheToggleOn() {
        assertEquals(Turn.KEEP_ON, NotificationRule.onTurnedOn(android12, systemEnabled = true, permissionGranted = false))
    }

    @Test
    fun onOldAndroidNotificationsSwitchedOffInSettingsDenyAtOnce() {
        assertEquals(Turn.DENY, NotificationRule.onTurnedOn(android12, systemEnabled = false, permissionGranted = false))
    }

    @Test
    fun onOldAndroidThePopupIsNeverAsked() {
        listOf(true, false).forEach { enabled ->
            listOf(true, false).forEach { granted ->
                assertFalse(NotificationRule.onTurnedOn(26, enabled, granted) == Turn.ASK_PERMISSION)
                assertFalse(NotificationRule.onTurnedOn(android12, enabled, granted) == Turn.ASK_PERMISSION)
            }
        }
    }

    // --- turning ON, Android 13 and above ---

    @Test
    fun onNewAndroidAGrantedPermissionKeepsTheToggleOn() {
        assertEquals(Turn.KEEP_ON, NotificationRule.onTurnedOn(android13, systemEnabled = true, permissionGranted = true))
        assertEquals(Turn.KEEP_ON, NotificationRule.onTurnedOn(android15, systemEnabled = true, permissionGranted = true))
    }

    @Test
    fun onNewAndroidAMissingPermissionAsksWithThePopup() {
        assertEquals(Turn.ASK_PERMISSION, NotificationRule.onTurnedOn(android13, systemEnabled = false, permissionGranted = false))
        assertEquals(Turn.ASK_PERMISSION, NotificationRule.onTurnedOn(android15, systemEnabled = false, permissionGranted = false))
    }

    @Test
    fun onNewAndroidTheGrantedPermissionDecidesNotTheSystemSwitch() {
        // The rule asked for: "if granted: keep the toggle ON".
        assertEquals(Turn.KEEP_ON, NotificationRule.onTurnedOn(android13, systemEnabled = false, permissionGranted = true))
    }

    @Test
    fun thePopupStartsAtAndroid13() {
        assertEquals(33, NotificationRule.RUNTIME_PERMISSION_SDK)
    }

    // --- the popup's answer ---

    @Test
    fun grantedKeepsTheToggleOn() {
        assertEquals(Turn.KEEP_ON, NotificationRule.onPermissionResult(true))
    }

    @Test
    fun deniedTurnsTheToggleOffAndShowsTheDeniedSection() {
        assertEquals(Turn.DENY, NotificationRule.onPermissionResult(false))
    }

    // --- coming back to the screen ---

    @Test
    fun theDeniedSectionGoesWhenNotificationsAreOnAgain() {
        assertFalse(NotificationRule.deniedSectionAfterResume(shown = true, systemEnabled = true))
    }

    @Test
    fun theDeniedSectionStaysWhileNotificationsAreStillOff() {
        assertTrue(NotificationRule.deniedSectionAfterResume(shown = true, systemEnabled = false))
    }

    @Test
    fun aHiddenDeniedSectionNeverAppearsByItself() {
        assertFalse(NotificationRule.deniedSectionAfterResume(shown = false, systemEnabled = false))
        assertFalse(NotificationRule.deniedSectionAfterResume(shown = false, systemEnabled = true))
    }
}
