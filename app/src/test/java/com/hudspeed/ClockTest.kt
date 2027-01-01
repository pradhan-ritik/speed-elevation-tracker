package com.hudspeed

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockTest {
    private val midnight = LocalTime.of(0, 5)
    private val morning = LocalTime.of(9, 5)
    private val noon = LocalTime.of(12, 0)
    private val afternoon = LocalTime.of(15, 45)

    @Test
    fun formatsNormalTime() {
        assertEquals("12:05", formatTime(midnight, military = false))
        assertEquals("9:05", formatTime(morning, military = false))
        assertEquals("12:00", formatTime(noon, military = false))
        assertEquals("3:45", formatTime(afternoon, military = false))
    }

    @Test
    fun formatsMilitaryTime() {
        assertEquals("00:05", formatTime(midnight, military = true))
        assertEquals("09:05", formatTime(morning, military = true))
        assertEquals("12:00", formatTime(noon, military = true))
        assertEquals("15:45", formatTime(afternoon, military = true))
    }

    @Test
    fun morningEndsAtNoon() {
        assertTrue(isMorning(midnight))
        assertTrue(isMorning(LocalTime.of(11, 59)))
        assertFalse(isMorning(noon))
    }
}
