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
private const val READOUT_GAP_SCALE = 0.3f
private const val REFERENCE_SIZE = 100f

/** [widestValue] sets a fixed width, and digits are right-aligned inside it so they never move. */
data class Readout(val value: String, val unit: String, val widestValue: String)

/** Draws [readouts] side by side at one shared size, as large as fits. */
@Composable
fun ReadoutRow(readouts: List<Readout>, modifier: Modifier = Modifier) {
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = HudGreen.toArgb()
            typeface = Typeface.DEFAULT_BOLD
            fontFeatureSettings = "tnum"
        }
    }
    val description = readouts.joinToString { "${it.value} ${it.unit}".trim() }
    Canvas(modifier.semantics { contentDescription = description }) {
        paint.textSize = REFERENCE_SIZE
        val digitBounds = Rect().also { paint.getTextBounds("8", 0, 1, it) }
        val unitGap = REFERENCE_SIZE * UNIT_GAP_SCALE
        val readoutGap = REFERENCE_SIZE * READOUT_GAP_SCALE
        val valueWidths = readouts.map { paint.measureText(it.widestValue) }
        val unitWidths = readouts.map {
            if (it.unit.isEmpty()) 0f else unitGap + paint.measureText(it.unit) * UNIT_SCALE
        }
        val totalWidth = valueWidths.sum() + unitWidths.sum() + readoutGap * (readouts.size - 1)
        val scale = minOf(size.width / totalWidth, size.height / digitBounds.height())

        val baseline = (size.height + digitBounds.height() * scale) / 2
        var left = (size.width - totalWidth * scale) / 2
        drawIntoCanvas { canvas ->
            readouts.forEachIndexed { index, readout ->
                val valueRight = left + valueWidths[index] * scale
                paint.textSize = REFERENCE_SIZE * scale
                canvas.nativeCanvas.drawText(
                    readout.value, valueRight - paint.measureText(readout.value), baseline, paint,
                )
                paint.textSize = REFERENCE_SIZE * scale * UNIT_SCALE
                canvas.nativeCanvas.drawText(readout.unit, valueRight + unitGap * scale, baseline, paint)
                left = valueRight + (unitWidths[index] + readoutGap) * scale
            }
        }
    }
}
