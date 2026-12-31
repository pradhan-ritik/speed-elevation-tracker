package com.hudspeed

import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ElevationFilterTest {
    private val filter = ElevationFilter(hasBarometer = true)
    private var timeMs = 0L

    @Test
    fun hasNoElevationBeforeGpsFix() {
        drive(seconds = 5) { 100.0 }
        assertNull(filter.meters)
    }

    @Test
    fun followsBarometerDuringClimb() {
        settleAt(100.0)
        drive(seconds = 30) { second -> 100.0 + 2 * second }
        assertEquals(160.0, filter.meters!!, 3.0)
    }

    @Test
    fun correctsSlowlyTowardGps() {
        settleAt(100.0)
        filter.onGpsAltitude(130.0)
        assertEquals(101.0, filter.meters!!, 0.1)
        repeat(150) { filter.onGpsAltitude(130.0) }
        assertEquals(130.0, filter.meters!!, 1.0)
    }

    @Test
    fun ignoresSuddenCabinPressureChangeAndItsReversal() {
        settleAt(100.0)
        drive(seconds = 5) { second -> if (second < 2.5) 100.0 else 110.0 }
        assertEquals(100.0, filter.meters!!, 0.5)
        drive(seconds = 5) { second -> if (second < 2.5) 110.0 else 100.0 }
        assertEquals(100.0, filter.meters!!, 0.5)
    }

    @Test
    fun keepsTrackingClimbAfterCabinPressureChange() {
        settleAt(100.0)
        drive(seconds = 5) { 110.0 }
        drive(seconds = 10) { second -> 110.0 + 2 * second }
        assertEquals(120.0, filter.meters!!, 3.0)
    }

    @Test
    fun averagesOutBadFirstFix() {
        filter.onGpsAltitude(200.0)
        repeat(29) { filter.onGpsAltitude(100.0) }
        assertEquals(100.0, filter.meters!!, 5.0)
    }

    @Test
    fun smoothsGpsWithoutBarometer() {
        val gpsOnly = ElevationFilter(hasBarometer = false)
        gpsOnly.onGpsAltitude(100.0)
        gpsOnly.onGpsAltitude(110.0)
        assertEquals(103.0, gpsOnly.meters!!, 0.01)
        repeat(20) { gpsOnly.onGpsAltitude(110.0) }
        assertEquals(110.0, gpsOnly.meters!!, 0.1)
    }

    private fun settleAt(altitude: Double) {
        repeat(30) { filter.onGpsAltitude(altitude) }
        drive(seconds = 3) { altitude }
    }

    private fun drive(seconds: Int, barometricAltitude: (Double) -> Double) {
        repeat(seconds * 5) { sample ->
            filter.onPressure(pressureAt(barometricAltitude(sample / 5.0)), timeMs)
            timeMs += 200
        }
    }

    private fun pressureAt(altitude: Double) = 1013.25 * (1 - altitude / 44330.0).pow(5.255)
}
