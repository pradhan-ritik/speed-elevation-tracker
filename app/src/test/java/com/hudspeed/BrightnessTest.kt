package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Test

class BrightnessTest {
    @Test
    fun changesInStepsOfTen() {
        assertEquals(60, brighter(50))
        assertEquals(40, dimmer(50))
    }

    @Test
    fun staysBetweenTenAndOneHundred() {
        assertEquals(100, brighter(100))
        assertEquals(10, dimmer(10))
    }

    @Test
    fun convertsToScreenBrightness() {
        assertEquals(1f, screenBrightness(100), 0f)
        assertEquals(0.25f, screenBrightness(50), 0.0001f)
        assertEquals(0.01f, screenBrightness(10), 0.0001f)
    }
}
