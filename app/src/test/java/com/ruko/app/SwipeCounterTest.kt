package com.ruko.app

import com.ruko.app.core.SwipeCounter
import org.junit.Assert.assertEquals
import org.junit.Test

class SwipeCounterTest {

    @Test
    fun withoutPageNumbersOneBurstIsOneSwipe() {
        val c = SwipeCounter()
        // One swipe with a long fling: events every 100 ms for 900 ms.
        for (t in 0..900 step 100) c.onPagerScroll(t.toLong(), -1, -1)
        assertEquals(1, c.count)
        // A second swipe after a pause.
        for (t in 2000..2300 step 100) c.onPagerScroll(t.toLong(), -1, -1)
        assertEquals(2, c.count)
    }

    @Test
    fun twoSwipesWithAGapAreTwo() {
        val c = SwipeCounter()
        c.onPagerScroll(0, -1, -1)
        c.onPagerScroll(100, -1, -1)
        c.onPagerScroll(600, -1, -1)
        assertEquals(2, c.count)
    }

    @Test
    fun withPageNumbersOnlySettlingOnANewPageCounts() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 5, 5)   // sitting on page 5
        c.onPagerScroll(100, 5, 6) // dragging
        c.onPagerScroll(200, 5, 6)
        assertEquals(0, c.count)
        c.onPagerScroll(300, 6, 6) // settled on page 6
        assertEquals(1, c.count)
        c.onPagerScroll(400, 6, 6) // same page again
        assertEquals(1, c.count)
    }

    @Test
    fun aHalfSwipeThatFallsBackIsNotCounted() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 6, 6)
        c.onPagerScroll(100, 6, 7)
        c.onPagerScroll(200, 6, 6)
        assertEquals(0, c.count)
    }

    @Test
    fun swipingBackAlsoChangesTheVideo() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 6, 6)
        c.onPagerScroll(100, 5, 6)
        c.onPagerScroll(200, 5, 5)
        assertEquals(1, c.count)
    }

    @Test
    fun theFirstSwipeOfAPassIsCountedEvenIfThePageWasNotKnown() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 5, 6)   // dragging, current page never seen
        c.onPagerScroll(100, 6, 6)
        assertEquals(1, c.count)
    }

    @Test
    fun settlingWithoutAnyDragDoesNotCountWhenThePageIsUnknown() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 5, 5)
        assertEquals(0, c.count)
    }

    @Test
    fun twoPagesInOneSettleCountTwoButAJumpIsCapped() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 5, 5)
        c.onPagerScroll(100, 7, 7)
        assertEquals(2, c.count)
        c.onPagerScroll(200, 40, 40)
        assertEquals(2 + SwipeCounter.MAX_JUMP, c.count)
    }

    @Test
    fun resetStartsAgain() {
        val c = SwipeCounter()
        c.onPagerScroll(0, 5, 5)
        c.onPagerScroll(100, 6, 6)
        assertEquals(1, c.count)
        c.reset()
        assertEquals(0, c.count)
        // The page is forgotten, so a settle alone does not count.
        c.onPagerScroll(500, 9, 9)
        assertEquals(0, c.count)
    }
}
