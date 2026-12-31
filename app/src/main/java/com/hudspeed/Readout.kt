package com.hudspeed

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

private const val UNIT_SCALE = 0.22f
private const val UNIT_GAP_SCALE = 0.06f
private const val REFERENCE_SIZE = 100f

/**
 * Draws [value] as large as fits. [widestValue] sets a fixed width, and digits are right-aligned
 * inside it so they never move.
 */
@Composable
fun Readout(value: String, unit: String, widestValue: String, modifier: Modifier = Modifier) {
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = HudGreen.toArgb()
            typeface = Typeface.DEFAULT_BOLD
            fontFeatureSettings = "tnum"
        }
    }
    Canvas(modifier.semantics { contentDescription = "$value $unit" }) {
        paint.textSize = REFERENCE_SIZE
        val digitBounds = Rect().also { paint.getTextBounds("8", 0, 1, it) }
        val valueWidth = paint.measureText(widestValue)
        val gap = REFERENCE_SIZE * UNIT_GAP_SCALE
        val totalWidth = valueWidth + gap + paint.measureText(unit) * UNIT_SCALE
        val scale = minOf(size.width / totalWidth, size.height / digitBounds.height())

        val valueRight = (size.width - totalWidth * scale) / 2 + valueWidth * scale
        val baseline = (size.height + digitBounds.height() * scale) / 2
        drawIntoCanvas { canvas ->
            paint.textSize = REFERENCE_SIZE * scale
            canvas.nativeCanvas.drawText(value, valueRight - paint.measureText(value), baseline, paint)
            paint.textSize = REFERENCE_SIZE * scale * UNIT_SCALE
            canvas.nativeCanvas.drawText(unit, valueRight + gap * scale, baseline, paint)
        }
    }
}
