package com.hudspeed

import kotlin.math.abs
import kotlin.math.pow

private const val WINDOW_MS = 1000L
// Steeper than a car climbs, so a faster change must come from a window or fan.
private const val MAX_CLIMB_METERS_PER_SECOND = 4.0

/** Turns pressure samples into height changes, leaving out sudden cabin pressure changes. */
class BarometerClimb {
    private val window = mutableListOf<Double>()
    private var windowStartMs = 0L
    private var previousAltitude: Double? = null
    private var previousTimeMs = 0L

    /** Returns the meters climbed since the last completed one-second window, or 0 while one is filling. */
    fun update(pressureHpa: Double, timeMs: Long): Double {
        if (window.isEmpty()) windowStartMs = timeMs
        window += pressureToAltitude(pressureHpa)
        if (timeMs - windowStartMs < WINDOW_MS) return 0.0

        // A median keeps a sudden step in one window, where an average would spread it over two and hide it.
        val altitude = window.sorted()[window.size / 2]
        window.clear()
        val climb = altitude - (previousAltitude ?: altitude)
        val seconds = (timeMs - previousTimeMs) / 1000.0
        previousAltitude = altitude
        previousTimeMs = timeMs
        return if (abs(climb) <= MAX_CLIMB_METERS_PER_SECOND * seconds) climb else 0.0
    }
}

private fun pressureToAltitude(pressureHpa: Double): Double =
    44330.0 * (1 - (pressureHpa / 1013.25).pow(1 / 5.255))
