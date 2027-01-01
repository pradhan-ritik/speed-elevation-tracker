package com.hudspeed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

val HudGreen = Color(0xFF00FF00)

private enum class Editor { POSITIONS, BRIGHTNESS }

@Composable
fun HudScreen(
    readings: HudReadings,
    time: LocalTime,
    settings: HudSettings,
    problem: LocationProblem?,
    permissionBlocked: Boolean,
    onFixProblem: () -> Unit,
    onSettingsChange: (HudSettings) -> Unit,
    onSettingsPreview: (HudSettings) -> Unit,
    onWindshieldChange: (Boolean) -> Unit,
) {
    var editor by remember { mutableStateOf<Editor?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).displayCutoutPadding()) {
        val screenHeight = maxHeight
        val editorModifier = Modifier.fillMaxSize().padding(16.dp)
        val save = { newSettings: HudSettings ->
            onSettingsChange(newSettings)
            editor = null
        }
        val cancel = { editor = null }
        when (editor) {
            Editor.POSITIONS -> LayoutEditor(readings, time, settings, save, cancel, editorModifier)
            Editor.BRIGHTNESS ->
                BrightnessEditor(readings, time, settings, onSettingsPreview, save, cancel, editorModifier)
            null -> Unit
        }
        if (editor != null) return@BoxWithConstraints

        Column(Modifier.verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(screenHeight).padding(16.dp)) {
                val needsLocation = settings.showSpeed || settings.showElevation
                if (problem != null && needsLocation) {
                    ProblemMessage(problem, permissionBlocked, onFixProblem)
                } else {
                    Readouts(readings, time, settings)
                }
            }
            SettingsPanel(
                settings,
                onSettingsChange,
                onWindshieldChange,
                onEditPositions = { editor = Editor.POSITIONS },
                onAdjustBrightness = { editor = Editor.BRIGHTNESS },
                Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
fun Readouts(readings: HudReadings, time: LocalTime, settings: HudSettings, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.scale(scaleX = 1f, scaleY = if (settings.windshieldMode) -1f else 1f)) {
        val readouts = hudReadouts(readings, time, settings)
        val ratios = readouts.ratios(screenShape = maxWidth / maxHeight)
        HudItems(settings.placements(ratios), ratios, Modifier.fillMaxSize()) { item, itemModifier ->
            ReadoutText(readouts.getValue(item), itemModifier)
        }
    }
}

@Composable
private fun ProblemMessage(problem: LocationProblem, permissionBlocked: Boolean, onFix: () -> Unit) {
    val message = when (problem) {
        LocationProblem.PERMISSION_DENIED -> R.string.permission_denied
        LocationProblem.APPROXIMATE_ONLY -> R.string.approximate_only
        LocationProblem.LOCATION_OFF -> R.string.location_off
    }
    val button = when {
        problem == LocationProblem.LOCATION_OFF -> R.string.turn_on_location
        permissionBlocked -> R.string.open_settings
        else -> R.string.allow_location
    }
    val vibrate = tapFeedback()
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(message), color = HudGreen, fontSize = 28.sp, textAlign = TextAlign.Center)
        Button(
            onClick = {
                vibrate()
                onFix()
            },
            colors = ButtonDefaults.buttonColors(containerColor = HudGreen, contentColor = Color.Black),
        ) {
            Text(stringResource(button), fontSize = 20.sp)
        }
    }
}
