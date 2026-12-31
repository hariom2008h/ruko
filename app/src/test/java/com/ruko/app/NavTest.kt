package com.ruko.app

import com.ruko.app.core.Nav
import com.ruko.app.core.Page
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Back always leads somewhere sensible, and never in a circle. */
class NavTest {

    @Test
    fun homeStaysHome() {
        assertEquals(Page.HOME, Nav.parent(Page.HOME))
    }

    @Test
    fun everyPageReachesHomeByGoingBack() {
        Page.entries.forEach { start ->
            var page = start
            var steps = 0
            while (page != Page.HOME) {
                page = Nav.parent(page)
                steps++
                assertTrue("$start never reaches Home", steps <= Page.entries.size)
            }
        }
    }

    @Test
    fun noPageOtherThanHomeIsItsOwnParent() {
        Page.entries.filter { it != Page.HOME }.forEach { assertTrue("$it", Nav.parent(it) != it) }
    }

    @Test
    fun settingsSubPagesGoBackToSettings() {
        listOf(Page.APPEARANCE, Page.PERMISSIONS, Page.DETECTION, Page.ABOUT, Page.HOW, Page.DEBUG).forEach {
            assertEquals("$it", Page.SETTINGS, Nav.parent(it))
        }
    }

    @Test
    fun aboutPagesGoBackToAbout() {
        assertEquals(Page.ABOUT, Nav.parent(Page.LICENSES))
        assertEquals(Page.ABOUT, Nav.parent(Page.PRIVACY))
        assertEquals(Page.LICENSES, Nav.parent(Page.LICENSE_TEXT))
    }

    @Test
    fun mainPagesGoBackHome() {
        listOf(Page.RULES, Page.ANALYTICS, Page.DEMO, Page.SETTINGS).forEach {
            assertEquals("$it", Page.HOME, Nav.parent(it))
        }
    }
}
