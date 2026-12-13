package com.ruko.app.core

import kotlin.math.abs

/**
 * Counts how often the short-video page changed during a pass.
 *
 * Only scrolls of the pager itself are given to it, never those of a comments list. It has no Android code,
 * so it can be tested.
 *
 * Two ways of counting, depending on what the app tells us in each scroll event:
 * - The event carries page numbers (first and last visible item, as RecyclerView and ViewPager give them):
 *   a swipe is counted when the page it settles on is not the page before. A half swipe that falls back is not counted.
 * - The event carries no page numbers: one burst of scroll events (no gap of [BURST_GAP_MS]) is one swipe.
 */
class SwipeCounter {

    var count = 0
        private set

    private var lastPage = NO_PAGE
    private var dragging = false
    private var lastEventAt = NEVER

    /** @param fromIndex first visible item, or -1 if the app does not say. @param toIndex last visible item, or -1. */
    fun onPagerScroll(now: Long, fromIndex: Int, toIndex: Int) {
        val sameBurst = lastEventAt != NEVER && now - lastEventAt < BURST_GAP_MS
        lastEventAt = now

        if (fromIndex < 0 || toIndex < 0) {
            if (!sameBurst) count++
            return
        }
        if (fromIndex != toIndex) {
            // Two items are on screen: the page is still moving.
            dragging = true
            return
        }
        // One item is on screen: the page has settled on [fromIndex].
        count += when {
            lastPage != NO_PAGE -> abs(fromIndex - lastPage).coerceAtMost(MAX_JUMP)
            dragging -> 1
            else -> 0
        }
        lastPage = fromIndex
        dragging = false
    }

    /** A new pass starts: count from zero, and forget the page, because it may have changed meanwhile. */
    fun reset() {
        count = 0
        lastPage = NO_PAGE
        dragging = false
        lastEventAt = NEVER
    }

    companion object {
        /** Scroll events closer together than this belong to the same swipe (a fling lasts several hundred ms). */
        const val BURST_GAP_MS = 400L

        /** One settle that jumps many pages (a list reloaded) must not use up the whole limit. */
        const val MAX_JUMP = 3

        private const val NO_PAGE = -1
        private const val NEVER = Long.MIN_VALUE
    }
}
