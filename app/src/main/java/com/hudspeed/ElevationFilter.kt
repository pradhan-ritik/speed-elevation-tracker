package com.hudspeed

private const val GPS_ONLY_WEIGHT = 0.3
private const val GPS_CORRECTION_WEIGHT = 1.0 / 30

/** Expects GPS altitude about once per second. */
class ElevationFilter(private val hasBarometer: Boolean) {
    private val barometerClimb = BarometerClimb()
    private var gpsSamples = 0

    var meters: Double? = null
        private set

    fun onGpsAltitude(altitude: Double) {
        gpsSamples++
        val current = meters ?: altitude
        meters = current + gpsWeight() * (altitude - current)
    }

    fun onPressure(pressureHpa: Double, timeMs: Long) {
        val climb = barometerClimb.update(pressureHpa, timeMs)
        meters = meters?.plus(climb)
    }

    // Averaging the first samples equally stops one bad early fix from lingering.
    private fun gpsWeight(): Double =
        if (hasBarometer) maxOf(1.0 / gpsSamples, GPS_CORRECTION_WEIGHT) else GPS_ONLY_WEIGHT
}
