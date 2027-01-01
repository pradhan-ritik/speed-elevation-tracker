package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedFilterTest {
    private val filter = SpeedFilter()

    @Test
    fun showsZeroBelowOneMph() {
        assertEquals(0.0, filter.update(0.99), 0.0)
        assertEquals(1.0, filter.update(1.0), 0.0)
    }

    @Test
    fun dropsToZeroImmediatelyWhenStopping() {
        filter.update(30.0)
        assertEquals(0.0, filter.update(0.4), 0.0)
    }

    @Test
    fun reducesJitter() {
        filter.update(60.0)
        assertTrue(filter.update(62.0) < 62.0)
    }

    @Test
    fun followsSpeedChangeWithinTwoUpdates() {
        filter.update(40.0)
        filter.update(50.0)
        assertEquals(50.0, filter.update(50.0), 1.0)
    }
}
