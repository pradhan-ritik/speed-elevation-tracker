package com.hudspeed

import kotlin.math.ceil
import kotlin.math.roundToInt

const val STALE_AFTER_MS = 5000L

data class HudReadings(val speedMph: Double? = null, val elevationMeters: Double? = null) {
    fun displaySpeed(metric: Boolean): Int? =
        speedMph?.let { ceil(if (metric) mphToKmh(it) else it).toInt() }

    fun displayElevation(metric: Boolean): Int? =
        elevationMeters?.let { if (metric) it else metersToFeet(it) }?.roundToInt()
}

/** All times are milliseconds on the same clock. */
class HudTracker(hasBarometer: Boolean) {
    private var speedFilter = SpeedFilter()
    private val elevationFilter = ElevationFilter(hasBarometer)
    private var speedMph = 0.0
    private var speedTimeMs: Long? = null
    private var altitudeTimeMs: Long? = null

    fun onSpeed(metersPerSecond: Double, timeMs: Long) {
        if (!isFresh(speedTimeMs, timeMs)) speedFilter = SpeedFilter()
        speedMph = speedFilter.update(metersPerSecondToMph(metersPerSecond))
        speedTimeMs = timeMs
    }

    fun onNmea(sentence: String, timeMs: Long) {
        val altitude = parseGgaAltitude(sentence) ?: return
        elevationFilter.onGpsAltitude(altitude)
        altitudeTimeMs = timeMs
    }

    fun onPressure(pressureHpa: Double, timeMs: Long) = elevationFilter.onPressure(pressureHpa, timeMs)

    fun readings(nowMs: Long) = HudReadings(
        speedMph = speedMph.takeIf { isFresh(speedTimeMs, nowMs) },
        elevationMeters = elevationFilter.meters.takeIf { isFresh(altitudeTimeMs, nowMs) },
    )
}

private fun isFresh(timeMs: Long?, nowMs: Long): Boolean =
    timeMs != null && nowMs - timeMs <= STALE_AFTER_MS
