package com.hudspeed

import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.Locale

private const val SHOW_SPEED = "show_speed"
private const val SHOW_ELEVATION = "show_elevation"
private const val SHOW_TIME = "show_time"
private const val METRIC_UNITS = "metric_units"
private const val MILITARY_TIME = "military_time"
private const val LOCKED_ORIENTATION = "locked_orientation"
private const val WINDSHIELD_BRIGHTNESS = "windshield_brightness"
private const val LAYOUT_PREFIX = "layout_"
private const val COLOR_PREFIX = "color_"

data class HudSettings(
    val showSpeed: Boolean = true,
    val showElevation: Boolean = true,
    val showTime: Boolean = true,
    val metricUnits: Boolean = false,
    val militaryTime: Boolean = false,
    /** The landscape direction held by windshield mode, or null when the mode is off. */
    val lockedOrientation: Int? = null,
    /** Percent of full brightness, used only in windshield mode. */
    val windshieldBrightness: Int = FULL_BRIGHTNESS,
    /** The driver's saved positions, or empty to lay the items out automatically. */
    val layout: Map<HudItem, Placement> = emptyMap(),
    val colors: Map<HudItem, HudColor> = emptyMap(),
) {
    val windshieldMode: Boolean get() = lockedOrientation != null

    fun colorOf(item: HudItem): HudColor = colors[item] ?: HudColor.GREEN

    fun isShown(item: HudItem): Boolean = when (item) {
        HudItem.SPEED -> showSpeed
        HudItem.TIME -> showTime
        HudItem.ELEVATION -> showElevation
    }

    fun hide(item: HudItem): HudSettings = when (item) {
        HudItem.SPEED -> copy(showSpeed = false)
        HudItem.TIME -> copy(showTime = false)
        HudItem.ELEVATION -> copy(showElevation = false)
    }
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
        windshieldBrightness = getInt(WINDSHIELD_BRIGHTNESS, defaults.windshieldBrightness),
        layout = HudItem.entries.mapNotNull { item ->
            getString(layoutKey(item), null)?.let(::decodePlacement)?.let { item to it }
        }.toMap(),
        colors = HudItem.entries.mapNotNull { item ->
            getString(colorKey(item), null)?.let(::hudColorNamed)?.let { item to it }
        }.toMap(),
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
    putInt(WINDSHIELD_BRIGHTNESS, settings.windshieldBrightness)
    HudItem.entries.forEach {
        putString(layoutKey(it), settings.layout[it]?.encode())
        putString(colorKey(it), settings.colors[it]?.name)
    }
}

private fun layoutKey(item: HudItem) = LAYOUT_PREFIX + item.name.lowercase(Locale.ROOT)

private fun colorKey(item: HudItem) = COLOR_PREFIX + item.name.lowercase(Locale.ROOT)
