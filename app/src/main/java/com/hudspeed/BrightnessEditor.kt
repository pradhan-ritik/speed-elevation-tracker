package com.hudspeed

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import java.time.LocalTime

/** Applies each change through [onPreview], so the driver can judge it in the windshield. */
@Composable
fun BrightnessEditor(
    readings: HudReadings,
    time: LocalTime,
    settings: HudSettings,
    onPreview: (HudSettings) -> Unit,
    onSave: (HudSettings) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf(settings) }

    fun changeTo(percent: Int) {
        draft = draft.copy(windshieldBrightness = percent)
        onPreview(draft)
    }

    BoxWithConstraints(modifier) {
        EditorFrame(
            screenShape = maxWidth / maxHeight,
            onSave = { onSave(draft) },
            onCancel = {
                onPreview(settings)
                onCancel()
            },
            buttons = {
                EditorButton("\u25B2", stringResource(R.string.brighter)) {
                    changeTo(brighter(draft.windshieldBrightness))
                }
                Text(
                    "${draft.windshieldBrightness}%",
                    Modifier.fillMaxWidth(),
                    color = HudGreen,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                )
                EditorButton("\u25BC", stringResource(R.string.dimmer)) {
                    changeTo(dimmer(draft.windshieldBrightness))
                }
                EditorButton(stringResource(R.string.reset)) { changeTo(FULL_BRIGHTNESS) }
            },
        ) { screenModifier -> Readouts(readings, time, settings, screenModifier) }
    }
}
