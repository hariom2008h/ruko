package com.ruko.app

import com.ruko.app.core.Language
import com.ruko.app.core.SetupPlan
import com.ruko.app.core.SetupPlan.Step
import com.ruko.app.core.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Setup screen's numbering, its Start rule, and the words that must not promise a number. */
class SetupPlanTest {

    @Test
    fun requiredStepsAreNumberedFromOne() {
        assertEquals(1, SetupPlan.number(Step.ACCESSIBILITY))
        assertEquals(2, SetupPlan.number(Step.OVERLAY))
    }

    @Test
    fun numbersHaveNoGapsAndAreNeverRepeated() {
        assertEquals((1..SetupPlan.required.size).toList(), SetupPlan.required.map { SetupPlan.number(it) })
    }

    @Test
    fun startNeedsEveryRequiredStep() {
        assertTrue(SetupPlan.canStart(SetupPlan.done(true, true)))
        assertFalse(SetupPlan.canStart(SetupPlan.done(false, true)))
        assertFalse(SetupPlan.canStart(SetupPlan.done(true, false)))
        assertFalse(SetupPlan.canStart(SetupPlan.done(false, false)))
    }

    @Test
    fun notificationsAreNotNeededToStart() {
        // The user's toggle, not a required step (14 Dec 2026).
        assertEquals(listOf(Step.ACCESSIBILITY, Step.OVERLAY), SetupPlan.required)
        assertTrue(SetupPlan.canStart(SetupPlan.done(accessibilityOn = true, overlayAllowed = true)))
    }

    @Test
    fun doneListsWhatIsGranted() {
        assertEquals(setOf(Step.OVERLAY), SetupPlan.done(false, true))
        assertEquals(emptySet<Step>(), SetupPlan.done(false, false))
    }

    @Test
    fun setupIsShownUntilStartWasPressed() {
        assertTrue(SetupPlan.needsSetup(setupDone = false, overlayAllowed = true))
    }

    @Test
    fun afterSetupOnlyAMissingOverlayBringsSetupBack() {
        assertFalse(SetupPlan.needsSetup(setupDone = true, overlayAllowed = true))
        assertTrue(SetupPlan.needsSetup(setupDone = true, overlayAllowed = false))
    }

    @Test
    fun accessibilityGoingOffAfterSetupDoesNotBringSetupBack() {
        // Accessibility is not an argument: Home shows a banner for it instead.
        assertFalse(SetupPlan.needsSetup(setupDone = true, overlayAllowed = true))
    }

    @Test
    fun theHeadingAndCardTitlesPromiseNoNumber() {
        Language.entries.forEach {
            val s = Strings.of(it)
            val texts = listOf(s.setupTitle, s.accessibilityTitle, s.overlayTitle, s.notifTitle, s.batteryTitle)
            texts.forEach { text -> assertFalse("$it: \"$text\" has a digit", text.any(Char::isDigit)) }
        }
    }

    @Test
    fun everyNewTextIsFilledInAllLanguages() {
        Language.entries.forEach {
            val s = Strings.of(it)
            listOf(
                s.notifTitle, s.notifText, s.notifDenied, s.keepOptional, s.xiaomiLink, s.xiaomiTitle, s.xiaomiIntro,
                s.xiaomiStep1Title, s.xiaomiStep1Text, s.xiaomiStep2Title, s.xiaomiStep2Text,
                s.xiaomiStep3Title, s.xiaomiStep3Text, s.xiaomiStep4Title, s.xiaomiStep4Text, s.xiaomiDone,
                s.offState, s.offHeadline, s.offBody, s.offButton, s.offXiaomiLink
            ).forEach { text -> assertTrue("$it has an empty text", text.isNotBlank()) }
        }
    }
}
