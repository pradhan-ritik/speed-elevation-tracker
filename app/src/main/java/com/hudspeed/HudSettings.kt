package com.hudspeed

import android.content.SharedPreferences
import androidx.core.content.edit

private const val SHOW_SPEED = "show_speed"
private const val SHOW_ELEVATION = "show_elevation"
private const val SHOW_TIME = "show_time"
private const val METRIC_UNITS = "metric_units"
private const val MILITARY_TIME = "military_time"
private const val LOCKED_ORIENTATION = "locked_orientation"

data class HudSettings(
    val showSpeed: Boolean = true,
    val showElevation: Boolean = true,
    val showTime: Boolean = true,
    val metricUnits: Boolean = false,
    val militaryTime: Boolean = false,
    /** The landscape direction held by windshield mode, or null when the mode is off. */
    val lockedOrientation: Int? = null,
) {
    val windshieldMode: Boolean get() = lockedOrientation != null
}

fun SharedPreferences.loadHudSettings(): HudSettings {
    val defaults = HudSettings()
    return HudSettings(
        showSpeed = getBoolean(SHOW_SPEED, defaults.showSpeed),
        showElevation = getBoolean(SHOW_ELEVATION, defaults.showElevation),
        showTime = getBoolean(SHOW_TIME, defaults.showTime),
        metricUnits = getBoolean(METRIC_UNITS, defaults.metricUnits),
        militaryTime = getBoolean(MILITARY_TIME, defaults.militaryTime),
        lockedOrientation = if (contains(LOCKED_ORIENTATION)) getInt(LOCKED_ORIENTATION, 0) else null,
    )
}

fun SharedPreferences.saveHudSettings(settings: HudSettings) = edit {
    putBoolean(SHOW_SPEED, settings.showSpeed)
    putBoolean(SHOW_ELEVATION, settings.showElevation)
    putBoolean(SHOW_TIME, settings.showTime)
    putBoolean(METRIC_UNITS, settings.metricUnits)
    putBoolean(MILITARY_TIME, settings.militaryTime)
    if (settings.lockedOrientation == null) {
        remove(LOCKED_ORIENTATION)
    } else {
        putInt(LOCKED_ORIENTATION, settings.lockedOrientation)
    }
}
