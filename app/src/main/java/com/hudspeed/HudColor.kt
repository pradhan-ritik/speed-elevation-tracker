package com.hudspeed

import androidx.compose.ui.graphics.Color

val HudGreen = Color(0xFF00FF00)

/** The colors an item can have, in the order the editor steps through them. */
enum class HudColor(val color: Color) {
    GREEN(HudGreen),
    WHITE(Color(0xFFFFFFFF)),
    YELLOW(Color(0xFFFFFF00)),
    CYAN(Color(0xFF00FFFF)),
    ORANGE(Color(0xFFFF8000)),
    RED(Color(0xFFFF0000));

    fun next(): HudColor = entries[(ordinal + 1) % entries.size]
}

fun hudColorNamed(name: String): HudColor? = HudColor.entries.find { it.name == name }
