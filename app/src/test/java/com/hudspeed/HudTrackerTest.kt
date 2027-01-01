package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HudTrackerTest {
    private val tracker = HudTracker(hasBarometer = false)

    @Test
    fun hasNoReadingsBeforeFix() {
        assertImperial(null, null, tracker.readings(nowMs = 0))
    }

    @Test
    fun showsWholeMphAndFeet() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 1000)
        assertImperial(60, 328, tracker.readings(nowMs = 1000))
    }

    @Test
    fun showsWholeKmhAndMeters() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.4), timeMs = 1000)
        val readings = tracker.readings(nowMs = 1000)
        assertEquals(97, readings.displaySpeed(metric = true))
        assertEquals(100, readings.displayElevation(metric = true))
    }

    @Test
    fun roundsSpeedUp() {
        assertEquals(65, HudReadings(speedMph = 64.2).displaySpeed(metric = false))
        assertEquals(65, HudReadings(speedMph = 65.0).displaySpeed(metric = false))
        assertEquals(0, HudReadings(speedMph = 0.0).displaySpeed(metric = false))
        assertEquals(65, HudReadings(speedMph = 40.0).displaySpeed(metric = true))
    }

    @Test
    fun hidesReadingsAfterFiveSeconds() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 1000)
        assertImperial(60, 328, tracker.readings(nowMs = 6000))
        assertImperial(null, null, tracker.readings(nowMs = 6001))
    }

    @Test
    fun speedAndElevationGoStaleSeparately() {
        tracker.onSpeed(26.8, timeMs = 1000)
        tracker.onNmea(gga(100.0), timeMs = 5000)
        assertImperial(null, 328, tracker.readings(nowMs = 7000))
    }

    @Test
    fun barometerAloneDoesNotKeepElevationFresh() {
        val withBarometer = HudTracker(hasBarometer = true)
        withBarometer.onNmea(gga(100.0), timeMs = 0)
        withBarometer.onPressure(1000.0, timeMs = 6000)
        assertNull(withBarometer.readings(nowMs = 6000).elevationMeters)
    }

    @Test
    fun startsFreshAfterStaleSpeed() {
        tracker.onSpeed(30.0, timeMs = 0)
        tracker.onSpeed(10.0, timeMs = 20_000)
        assertEquals(23, tracker.readings(nowMs = 20_000).displaySpeed(metric = false))
    }

    private fun assertImperial(mph: Int?, feet: Int?, readings: HudReadings) {
        assertEquals(mph, readings.displaySpeed(metric = false))
        assertEquals(feet, readings.displayElevation(metric = false))
    }
}
