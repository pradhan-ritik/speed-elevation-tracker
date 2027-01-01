package com.hudspeed

private const val SPEED_ROW_SHARE = 0.64f
private const val ROW_GAP = 0.05f
private const val ITEM_GAP = 0.045f
private const val MIN_HEIGHT = 0.12f

enum class HudItem { SPEED, TIME, ELEVATION }

/**
 * Where an item sits, as fractions of the screen's width ([left]) and height ([top], [height]).
 *
 * An item's width follows from its ratio: its width as a fraction of the screen's width, divided by [height].
 */
data class Placement(val left: Float, val top: Float, val height: Float) {
    fun fitOnScreen(ratio: Float): Placement {
        val fittedHeight = height.coerceIn(MIN_HEIGHT, minOf(1f, 1 / ratio))
        return Placement(
            left = left.coerceIn(0f, (1 - fittedHeight * ratio).coerceAtLeast(0f)),
            top = top.coerceIn(0f, 1 - fittedHeight),
            height = fittedHeight,
        )
    }

    fun moveBy(x: Float, y: Float, ratio: Float): Placement =
        copy(left = left + x, top = top + y).fitOnScreen(ratio)

    /** Follows a drag of the top right corner. The bottom left corner only moves to stay on the screen. */
    fun resizeBy(x: Float, y: Float, ratio: Float): Placement {
        val newHeight = (height + (x / ratio - y) / 2).coerceIn(MIN_HEIGHT, minOf(1f, 1 / ratio))
        return Placement(left, top + height - newHeight, newHeight).fitOnScreen(ratio)
    }

    fun encode(): String = "$left,$top,$height"
}

fun decodePlacement(text: String): Placement? {
    val numbers = text.split(',').mapNotNull { it.toFloatOrNull()?.takeIf(Float::isFinite) }
    return if (numbers.size == 3) Placement(numbers[0], numbers[1], numbers[2]) else null
}

/** Speed on top, with the other items side by side below it, all as large as fits. */
fun automaticLayout(ratios: Map<HudItem, Float>): Map<HudItem, Placement> {
    val speed = ratios.filterKeys { it == HudItem.SPEED }
    val others = ratios - HudItem.SPEED
    if (speed.isEmpty() || others.isEmpty()) return rowLayout(ratios, top = 0f, bottom = 1f)
    val speedBottom = (1 - ROW_GAP) * SPEED_ROW_SHARE
    return rowLayout(speed, top = 0f, bottom = speedBottom) +
        rowLayout(others, top = speedBottom + ROW_GAP, bottom = 1f)
}

private fun rowLayout(ratios: Map<HudItem, Float>, top: Float, bottom: Float): Map<HudItem, Placement> {
    val gaps = ITEM_GAP * (ratios.size - 1)
    val height = minOf(bottom - top, (1 - gaps) / ratios.values.sum())
    var left = (1 - gaps - height * ratios.values.sum()) / 2
    return ratios.mapValues { (_, ratio) ->
        Placement(left, (top + bottom - height) / 2, height).also { left += height * ratio + ITEM_GAP }
    }
}

/** Places the shown items. [ratios] must cover every item. */
fun HudSettings.placements(ratios: Map<HudItem, Float>): Map<HudItem, Placement> {
    val shown = ratios.filterKeys(::isShown)
    if (layout.isEmpty()) return automaticLayout(shown)
    val fallback = automaticLayout(ratios)
    return shown.mapValues { (item, ratio) ->
        (layout[item] ?: fallback.getValue(item)).fitOnScreen(ratio)
    }
}
