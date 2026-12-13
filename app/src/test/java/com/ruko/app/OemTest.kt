package com.ruko.app

import com.ruko.app.core.Oem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OemTest {

    @Test
    fun xiaomiRedmiAndPocoAreXiaomi() {
        assertEquals(Oem.Brand.XIAOMI, Oem.brandOf("Xiaomi", "Redmi"))
        assertEquals(Oem.Brand.XIAOMI, Oem.brandOf("XIAOMI", "xiaomi"))
        assertEquals(Oem.Brand.XIAOMI, Oem.brandOf("Xiaomi", "POCO"))
        assertEquals(Oem.Brand.XIAOMI, Oem.brandOf("", "Redmi"))
    }

    @Test
    fun otherMakersAreNotXiaomi() {
        assertEquals(Oem.Brand.OTHER, Oem.brandOf("samsung", "samsung"))
        assertEquals(Oem.Brand.OTHER, Oem.brandOf("Google", "google"))
        assertEquals(Oem.Brand.OTHER, Oem.brandOf("", ""))
    }

    @Test
    fun onlyXiaomiHasMakerScreensForNow() {
        assertNotNull(Oem.autostart(Oem.Brand.XIAOMI))
        assertNotNull(Oem.batterySaver(Oem.Brand.XIAOMI))
        assertNull(Oem.autostart(Oem.Brand.OTHER))
        assertNull(Oem.batterySaver(Oem.Brand.OTHER))
    }
}
