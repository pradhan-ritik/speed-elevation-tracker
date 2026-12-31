package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HudTrackerTest {
    private val tracker = HudTracker(hasBarometer = false)

    @Test
    fun hasNoReadingsBeforeFix() {
        assertEquals(HudReadings(null, null), tracker.readings(nowMs = 0))
    }

    @Test
    fun showsWholeMphAndFeet() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 1000)
        assertEquals(HudReadings(60, 328), tracker.readings(nowMs = 1000))
    }

    @Test
    fun hidesReadingsAfterFiveSeconds() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 1000)
        assertEquals(HudReadings(60, 328), tracker.readings(nowMs = 6000))
        assertEquals(HudReadings(null, null), tracker.readings(nowMs = 6001))
    }

    @Test
    fun speedAndElevationGoStaleSeparately() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 5000)
        assertEquals(HudReadings(null, 328), tracker.readings(nowMs = 7000))
    }

    @Test
    fun barometerAloneDoesNotKeepElevationFresh() {
        val withBarometer = HudTracker(hasBarometer = true)
        withBarometer.onNmea(gga(100.0), timeMs = 0)
        withBarometer.onPressure(1000.0, timeMs = 6000)
        assertNull(withBarometer.readings(nowMs = 6000).elevationFeet)
    }

    @Test
    fun startsFreshAfterStaleSpeed() {
        tracker.onSpeed(30.0, timeMs = 0)
        tracker.onSpeed(10.0, timeMs = 20_000)
        assertEquals(22, tracker.readings(nowMs = 20_000).speedMph)
    }
}
