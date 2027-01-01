package com.hudspeed

const val FULL_BRIGHTNESS = 100
private const val BRIGHTNESS_STEP = 10

fun brighter(percent: Int): Int = (percent + BRIGHTNESS_STEP).coerceAtMost(FULL_BRIGHTNESS)

fun dimmer(percent: Int): Int = (percent - BRIGHTNESS_STEP).coerceAtLeast(BRIGHTNESS_STEP)

/** Squared because eyes notice changes in dim light more, which makes the steps look even. */
fun screenBrightness(percent: Int): Float {
    val fraction = percent / 100f
    return fraction * fraction
}
