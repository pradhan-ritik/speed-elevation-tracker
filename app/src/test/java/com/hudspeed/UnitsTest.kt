package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitsTest {
    @Test
    fun convertsMetersPerSecondToMph() {
        assertEquals(60.0, metersPerSecondToMph(26.8224), 0.0001)
    }

    @Test
    fun convertsMphToKmh() {
        assertEquals(96.56064, mphToKmh(60.0), 0.0001)
    }

    @Test
    fun convertsMetersToFeet() {
        assertEquals(5280.0, metersToFeet(1609.344), 0.0001)
        assertEquals(-282.0, metersToFeet(-85.9536), 0.0001)
    }
}
