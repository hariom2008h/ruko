package com.ruko.app

import com.ruko.app.core.Relief
import com.ruko.app.core.ReliefClock
import com.ruko.app.core.RuleSettings
import com.ruko.app.core.Rules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Free minutes: the bank, the clock that measures time, and how the rules treat them. */
class ReliefTest {

    private val day = RuleSettings(reliefMinutes = 10)
    private val minute = 60_000L

    // --- the bank ---

    @Test
    fun theBankIsBudgetMinusUsedTime() {
        assertEquals(10 * minute, Relief.leftMs(10, 0))
        assertEquals(7 * minute, Relief.leftMs(10, 3 * minute))
        assertEquals(0L, Relief.leftMs(10, 10 * minute))
    }

    @Test
    fun theBankNeverGoesBelowZero() {
        assertEquals(0L, Relief.leftMs(10, 99 * minute))
        assertEquals(0L, Relief.leftMs(0, 0))
    }

    @Test
    fun theBudgetIsKeptBetweenZeroAndThirty() {
        assertEquals(0, Relief.clampMinutes(-5))
        assertEquals(30, Relief.clampMinutes(45))
        assertEquals(30 * minute, Relief.leftMs(500, 0))
    }

    @Test
    fun aPartOfAMinuteShowsAsAMinute() {
        assertEquals(0, Relief.leftMinutes(0))
        assertEquals(1, Relief.leftMinutes(1))
        assertEquals(1, Relief.leftMinutes(minute))
        assertEquals(2, Relief.leftMinutes(minute + 1))
        assertEquals(10, Relief.leftMinutes(10 * minute))
    }

    // --- when free minutes apply ---

    @Test
    fun freeMinutesApplyInTheDay() {
        assertEquals(true, Relief.applies(day, 12))
    }

    @Test
    fun noFreeMinutesWhenSetToZero() {
        assertEquals(false, Relief.applies(day.copy(reliefMinutes = 0), 12))
    }

    @Test
    fun noFreeMinutesInStrictMode() {
        assertEquals(false, Relief.applies(day.copy(strict = true), 12))
    }

    @Test
    fun noFreeMinutesAtNightWhenNightBlockIsOn() {
        assertEquals(false, Relief.applies(day, 23))
        assertEquals(false, Relief.applies(day, 3))
        assertEquals(true, Relief.applies(day.copy(nightBlock = false), 23))
    }

    @Test
    fun homeLineIsHiddenWhenFreeMinutesDoNotApply() {
        assertNull(Relief.homeMinutes(day.copy(reliefMinutes = 0), 12, 0))
        assertNull(Relief.homeMinutes(day.copy(strict = true), 12, 0))
        assertNull(Relief.homeMinutes(day, 2, 0))
    }

    @Test
    fun homeLineShowsWhatIsLeft() {
        assertEquals(10, Relief.homeMinutes(day, 12, 0))
        assertEquals(7, Relief.homeMinutes(day, 12, 3 * minute))
        assertEquals(0, Relief.homeMinutes(day, 12, 10 * minute))
    }

    // --- what the rules do ---

    @Test
    fun withFreeTimeLeftNothingIsPaused() {
        assertEquals(Rules.Action.ALLOW, Rules.decide(day, 12, passUntil = 0, now = 100, swipes = 0, reliefLeftMs = minute))
    }

    @Test
    fun withFreeTimeLeftTheSwipeLimitDoesNotApply() {
        assertEquals(Rules.Action.ALLOW, Rules.decide(day, 12, passUntil = 0, now = 100, swipes = 50, reliefLeftMs = 1))
    }

    @Test
    fun whenFreeTimeIsUsedUpThePauseComesBack() {
        assertEquals(Rules.Action.PAUSE, Rules.decide(day, 12, passUntil = 0, now = 100, swipes = 0, reliefLeftMs = 0))
    }

    @Test
    fun aRunningPassStillWorksWithoutFreeTime() {
        assertEquals(Rules.Action.ALLOW, Rules.decide(day, 12, passUntil = 200, now = 100, swipes = 0, reliefLeftMs = 0))
    }

    @Test
    fun nightAndStrictBeatFreeTime() {
        assertEquals(Rules.Action.SEND_BACK, Rules.decide(day, 23, passUntil = 0, now = 100, swipes = 0, reliefLeftMs = minute))
        assertEquals(Rules.Action.SEND_BACK, Rules.decide(day.copy(strict = true), 12, 0, 100, 0, minute))
    }

    @Test
    fun theOldWayOfCallingDecideStillGivesAPause() {
        assertEquals(Rules.Action.PAUSE, Rules.decide(day, 12, 0, 100, 0))
    }

    // --- the clock ---

    @Test
    fun theClockCountsTimeBetweenTicksWhileWatching() {
        val clock = ReliefClock()
        assertEquals(0L, clock.tick(1_000, true))
        assertEquals(1_500L, clock.tick(2_500, true))
        assertEquals(1_500L, clock.tick(4_000, true))
    }

    @Test
    fun theClockCountsNothingWhileNotWatching() {
        val clock = ReliefClock()
        assertEquals(0L, clock.tick(1_000, false))
        assertEquals(0L, clock.tick(2_500, false))
    }

    @Test
    fun timeBetweenAStopAndAStartIsNotCounted() {
        val clock = ReliefClock()
        clock.tick(1_000, true)
        assertEquals(1_000L, clock.tick(2_000, true))
        assertEquals(0L, clock.tick(3_000, false))
        // Watching again: the first tick only starts the measuring.
        assertEquals(0L, clock.tick(4_000, true))
        assertEquals(1_000L, clock.tick(5_000, true))
    }

    @Test
    fun aLongGapIsNotCounted() {
        val clock = ReliefClock()
        clock.tick(1_000, true)
        assertEquals(0L, clock.tick(1_000 + ReliefClock.MAX_GAP_MS + 1, true))
        assertEquals(1_500L, clock.tick(1_000 + ReliefClock.MAX_GAP_MS + 1 + 1_500, true))
    }

    @Test
    fun aClockThatGoesBackwardsCountsNothing() {
        val clock = ReliefClock()
        clock.tick(5_000, true)
        assertEquals(0L, clock.tick(4_000, true))
    }

    @Test
    fun tenMinutesOfWatchingEmptiesATenMinuteBank() {
        val clock = ReliefClock()
        var used = 0L
        var now = 0L
        clock.tick(now, true)
        repeat(400) {
            now += 1_500
            used += clock.tick(now, true)
        }
        assertEquals(0L, Relief.leftMs(10, used))
    }
}
