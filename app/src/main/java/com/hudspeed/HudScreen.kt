package com.hudspeed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val HudGreen = Color(0xFF00FF00)
private const val NO_READING = "--"

@Composable
fun HudScreen(readings: HudReadings, problem: LocationProblem?, permissionBlocked: Boolean, onFixProblem: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black).displayCutoutPadding().padding(16.dp)) {
        if (problem == null) {
            Readouts(readings)
        } else {
            ProblemMessage(problem, permissionBlocked, onFixProblem)
        }
    }
}

@Composable
private fun Readouts(readings: HudReadings) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Readout(
            value = readings.speedMph?.toString() ?: NO_READING,
            unit = stringResource(R.string.mph),
            widestValue = "888",
            modifier = Modifier.weight(0.64f).fillMaxWidth(),
        )
        Readout(
            value = readings.elevationFeet?.toString() ?: NO_READING,
            unit = stringResource(R.string.ft),
            widestValue = "88888",
            modifier = Modifier.weight(0.36f).fillMaxWidth(),
        )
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
