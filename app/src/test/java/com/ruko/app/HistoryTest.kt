package com.ruko.app

import com.ruko.app.core.EventKind
import com.ruko.app.core.History
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.ReasonChip
import com.ruko.app.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The history lines kept on the phone: writing, reading back, and what happens with broken lines. */
class HistoryTest {

    private val day = 86_400_000L

    private val pass = HistoryEvent(
        at = 1_700_000_000_000L,
        kind = EventKind.PASS,
        app = TargetApp.YOUTUBE,
        askedMinutes = 2,
        chip = ReasonChip.BORED,
        reason = "bas thoda bore ho raha hoon"
    )

    @Test
    fun aLineReadsBackAsTheSameEvent() {
        assertEquals(pass, History.decode(History.encode(pass)))
        val back = HistoryEvent(1_700_000_001_000L, EventKind.WENT_BACK, TargetApp.INSTAGRAM)
        assertEquals(back, History.decode(History.encode(back)))
        val sent = HistoryEvent(1_700_000_002_000L, EventKind.SENT_BACK, TargetApp.SNAPCHAT)
        assertEquals(sent, History.decode(History.encode(sent)))
        val watch = HistoryEvent(1_700_000_003_000L, EventKind.WATCH, TargetApp.YOUTUBE, watchedMs = 30_000L, passAt = pass.at)
        assertEquals(watch, History.decode(History.encode(watch)))
    }

    @Test
    fun aPassWithoutChipKeepsNoChip() {
        val plain = pass.copy(chip = null)
        assertNull(History.decode(History.encode(plain))?.chip)
    }

    @Test
    fun tabsAndLineBreaksInTheReasonCannotBreakTheLine() {
        val messy = pass.copy(reason = "pehli\tline\nduri line\r\nteesri")
        val line = History.encode(messy)
        assertTrue(!line.contains('\n') && !line.contains('\r'))
        assertEquals(8, line.split('\t').size)
        assertEquals("pehli line duri line  teesri", History.decode(line)?.reason)
    }

    @Test
    fun aLongReasonIsCut() {
        val long = pass.copy(reason = "a".repeat(History.MAX_REASON_CHARS + 50))
        assertEquals(History.MAX_REASON_CHARS, History.decode(History.encode(long))?.reason?.length)
    }

    @Test
    fun brokenLinesAreSkippedAndGoodOnesKept() {
        val good1 = History.encode(pass)
        val good2 = History.encode(pass.copy(at = pass.at + 1000))
        val text = listOf(
            good1,
            "",
            "garbage",
            "P\tnot-a-number\tYOUTUBE\t1\t\t0\t0\treason",
            "X\t1700000000000\tYOUTUBE\t1\t\t0\t0\treason",
            "P\t1700000000000\tTIKTOK\t1\t\t0\t0\treason",
            "P\t1700000000000\tYOUTUBE\t-1\t\t0\t0\treason",
            "P\t1700000000000\tYOUTUBE\t1\t\t-5\t0\treason",
            "P\t1700000000000\tYOUTUBE\t1",
            good2
        ).joinToString("\n")
        val events = History.parse(text)
        assertEquals(listOf(pass, pass.copy(at = pass.at + 1000)), events)
    }

    @Test
    fun aChipFromANewerVersionIsTreatedAsNoChip() {
        val line = "P\t1700000000000\tYOUTUBE\t1\tSOMETHING_NEW\t0\t0\twajah"
        val event = History.decode(line)
        assertEquals("wajah", event?.reason)
        assertNull(event?.chip)
    }

    @Test
    fun onlyTheLastNinetyDaysAreKept() {
        val now = 1_700_000_000_000L + 200 * day
        val fresh = pass.copy(at = now - 10 * day)
        val edge = pass.copy(at = now - History.RETENTION_DAYS * day)
        val old = pass.copy(at = now - (History.RETENTION_DAYS + 1) * day)
        assertEquals(listOf(fresh, edge), History.retain(listOf(old, fresh, edge), now))
    }
}
