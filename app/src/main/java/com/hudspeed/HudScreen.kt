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
private const val NO_READING = "--"

@Composable
fun HudScreen(
    readings: HudReadings,
    time: LocalTime,
    settings: HudSettings,
    problem: LocationProblem?,
    permissionBlocked: Boolean,
    onFixProblem: () -> Unit,
    onSettingsChange: (HudSettings) -> Unit,
    onWindshieldChange: (Boolean) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).displayCutoutPadding()) {
        val screenHeight = maxHeight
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
                Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun Readouts(readings: HudReadings, time: LocalTime, settings: HudSettings) {
    Column(
        Modifier.fillMaxSize().scale(scaleX = 1f, scaleY = if (settings.windshieldMode) -1f else 1f),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (settings.showSpeed) {
            ReadoutRow(
                listOf(speedReadout(readings, settings.metricUnits)),
                Modifier.weight(0.64f).fillMaxWidth(),
            )
        }
        if (settings.showTime || settings.showElevation) {
            ReadoutRow(
                listOfNotNull(
                    if (settings.showTime) timeReadout(time, settings.militaryTime) else null,
                    if (settings.showElevation) elevationReadout(readings, settings.metricUnits) else null,
                ),
                Modifier.weight(0.36f).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun speedReadout(readings: HudReadings, metric: Boolean) = Readout(
    value = readings.displaySpeed(metric)?.toString() ?: NO_READING,
    unit = stringResource(if (metric) R.string.kmh else R.string.mph),
    widestValue = "888",
)

@Composable
private fun elevationReadout(readings: HudReadings, metric: Boolean) = Readout(
    value = readings.displayElevation(metric)?.toString() ?: NO_READING,
    unit = stringResource(if (metric) R.string.m else R.string.ft),
    widestValue = "88888",
)

@Composable
private fun timeReadout(time: LocalTime, military: Boolean) = Readout(
    value = formatTime(time, military),
    unit = if (military) "" else stringResource(if (isMorning(time)) R.string.am else R.string.pm),
    widestValue = "88:88",
)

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
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(message), color = HudGreen, fontSize = 28.sp, textAlign = TextAlign.Center)
        Button(
            onClick = onFix,
            colors = ButtonDefaults.buttonColors(containerColor = HudGreen, contentColor = Color.Black),
        ) {
            Text(stringResource(button), fontSize = 20.sp)
        }
    }
}
