package com.hudspeed

private const val MIN_SPEED_MPH = 0.5
private const val NEWEST_WEIGHT = 0.75

class SpeedFilter {
    private var smoothedMph = 0.0

    fun update(mph: Double): Double {
        smoothedMph = when {
            mph < MIN_SPEED_MPH -> 0.0
            smoothedMph == 0.0 -> mph
            else -> smoothedMph + NEWEST_WEIGHT * (mph - smoothedMph)
        }
        return smoothedMph
    }
}
