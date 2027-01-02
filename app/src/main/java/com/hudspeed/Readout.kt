package com.hudspeed

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

private const val UNIT_SCALE = 0.22f
private const val UNIT_GAP_SCALE = 0.06f
private const val REFERENCE_SIZE = 100f

private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    typeface = Typeface.DEFAULT_BOLD
    fontFeatureSettings = "tnum"
}

private val referenceDigitHeight: Float by lazy {
    paint.textSize = REFERENCE_SIZE
    Rect().also { paint.getTextBounds("8", 0, 1, it) }.height().toFloat()
}

/** [widestValue] sets a fixed width, and digits are right-aligned inside it so they never move. */
data class Readout(val value: String, val unit: String, val widestValue: String) {
    /** The width divided by the height of the digits. */
    fun aspectRatio(): Float {
        val digitHeight = referenceDigitHeight
        paint.textSize = REFERENCE_SIZE
        val unitWidth =
            if (unit.isEmpty()) 0f else REFERENCE_SIZE * UNIT_GAP_SCALE + paint.measureText(unit) * UNIT_SCALE
        return (paint.measureText(widestValue) + unitWidth) / digitHeight
    }
}

/** Draws [readout] with digits that fill the height. The width should match its aspect ratio. */
@Composable
fun ReadoutText(readout: Readout, color: Color, modifier: Modifier = Modifier) {
    val description = "${readout.value} ${readout.unit}".trim()
    Canvas(modifier.semantics { contentDescription = description }) {
        val textSize = size.height * REFERENCE_SIZE / referenceDigitHeight
        drawIntoCanvas { canvas ->
            paint.color = color.toArgb()
            paint.textSize = textSize
            val valueRight = paint.measureText(readout.widestValue)
            canvas.nativeCanvas.drawText(
                readout.value, valueRight - paint.measureText(readout.value), size.height, paint,
            )
            paint.textSize = textSize * UNIT_SCALE
            canvas.nativeCanvas.drawText(readout.unit, valueRight + textSize * UNIT_GAP_SCALE, size.height, paint)
        }
    }
}
