package com.ruko.app

import com.ruko.app.core.DayPart
import com.ruko.app.core.Language
import com.ruko.app.core.Range
import com.ruko.app.core.ReasonChip
import com.ruko.app.core.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The words of the habit and reasons screens exist in every language. */
class InsightStringsTest {

    @Test
    fun everyChipRangeAndPartHasAName() {
        Language.entries.forEach { language ->
            val s = Strings.of(language)
            ReasonChip.entries.forEach { assertTrue("$language $it", s.chipLabel(it).isNotBlank()) }
            Range.entries.forEach { assertTrue("$language $it", s.rangeLabel(it).isNotBlank()) }
            DayPart.entries.forEach { assertTrue("$language $it", s.partName(it).isNotBlank()) }
            assertEquals(7, s.weekdays.size)
            assertTrue(s.weekdays.all { it.isNotBlank() })
        }
    }

    @Test
    fun sentencesWithNumbersAndNamesFillThemIn() {
        Language.entries.forEach { language ->
            val s = Strings.of(language)
            assertTrue(s.lessThanBefore(5).contains("5"))
            assertTrue(s.moreThanBefore(7).contains("7"))
            assertTrue(s.insightSelf(3).contains("3"))
            assertTrue(s.habitSelfOf(4).contains("4"))
            assertTrue(s.habitSentBack(2).contains("2"))
            assertTrue(s.reasonsNoChip(6).contains("6"))
            assertTrue(s.entryAsked(5).contains("5"))
            assertTrue(s.reasonsShowAll(12).contains("12"))
            assertTrue(s.historyStaysHere(90).contains("90"))
            assertTrue(s.insightPeak("X").contains("X"))
            assertTrue(s.peakLine("X").contains("X"))
            assertTrue(s.nightTip("X").contains("X"))
            assertTrue(s.reasonsLongest("X").contains("X"))
            assertTrue(s.reasonsShortest("X").contains("X"))
            assertTrue(s.reasonsTip("X").contains("X"))
            assertTrue(s.entryWatched("X").contains("X"))
            assertTrue(s.freeLine("X").contains("X"))
            assertTrue(s.askedLine("A", "B").let { it.contains("A") && it.contains("B") })
        }
    }

    @Test
    fun durationsReadWell() {
        Language.entries.forEach { language ->
            val s = Strings.of(language)
            assertTrue(s.duration(0).isNotBlank())
            assertTrue(s.duration(5).contains("5"))
            assertTrue(s.duration(60).contains("1"))
            assertTrue(s.duration(65).contains("5"))
            assertNotEquals(s.duration(5), s.duration(65))
        }
    }

    @Test
    fun theThreeLanguagesAreNotTheSameText() {
        val hinglish = Strings.of(Language.HINGLISH)
        val hindi = Strings.of(Language.HINDI)
        val english = Strings.of(Language.ENGLISH)
        assertNotEquals(hinglish.habitTitle, english.habitTitle)
        assertNotEquals(hinglish.chipWork, hindi.chipWork)
        assertNotEquals(hinglish.chartApps, hindi.chartApps)
    }
}
