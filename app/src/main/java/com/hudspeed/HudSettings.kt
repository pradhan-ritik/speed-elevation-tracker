package com.hudspeed

import android.content.SharedPreferences
import androidx.core.content.edit

private const val SHOW_SPEED = "show_speed"
private const val SHOW_ELEVATION = "show_elevation"

data class HudSettings(val showSpeed: Boolean = true, val showElevation: Boolean = true)

fun SharedPreferences.loadHudSettings(): HudSettings {
    val defaults = HudSettings()
    return HudSettings(
        showSpeed = getBoolean(SHOW_SPEED, defaults.showSpeed),
        showElevation = getBoolean(SHOW_ELEVATION, defaults.showElevation),
    )
}

fun SharedPreferences.saveHudSettings(settings: HudSettings) = edit {
    putBoolean(SHOW_SPEED, settings.showSpeed)
    putBoolean(SHOW_ELEVATION, settings.showElevation)
}
