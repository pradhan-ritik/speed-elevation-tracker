package com.hudspeed

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsPanel(
    settings: HudSettings,
    onChange: (HudSettings) -> Unit,
    onWindshieldChange: (Boolean) -> Unit,
    onEditPositions: () -> Unit,
    onAdjustBrightness: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(32.dp)) {
        Category(R.string.display) {
            SettingRow(R.string.show_speed, settings.showSpeed) { onChange(settings.copy(showSpeed = it)) }
            SettingRow(R.string.show_elevation, settings.showElevation) { onChange(settings.copy(showElevation = it)) }
            SettingRow(R.string.show_time, settings.showTime) { onChange(settings.copy(showTime = it)) }
            PanelButton(R.string.edit_positions, onClick = onEditPositions)
        }
        Category(R.string.units) {
            SettingRow(R.string.metric_units, settings.metricUnits) { onChange(settings.copy(metricUnits = it)) }
            SettingRow(R.string.military_time, settings.militaryTime) { onChange(settings.copy(militaryTime = it)) }
        }
        Category(R.string.windshield) {
            SettingRow(R.string.windshield_mode, settings.windshieldMode, onWindshieldChange)
            PanelButton(R.string.adjust_brightness, enabled = settings.windshieldMode, onClick = onAdjustBrightness)
        }
    }
}

@Composable
private fun Category(@StringRes title: Int, controls: @Composable () -> Unit) {
    Column {
        Text(
            stringResource(title),
            Modifier.padding(bottom = 8.dp).semantics { heading() },
            color = HudGreen,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
        controls()
    }
}

@Composable
private fun PanelButton(@StringRes label: Int, enabled: Boolean = true, onClick: () -> Unit) {
    val vibrate = tapFeedback()
    Button(
        onClick = {
            vibrate()
            onClick()
        },
        modifier = Modifier.padding(vertical = 8.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = HudGreen,
            contentColor = Color.Black,
            disabledContainerColor = HudGreen.copy(alpha = 0.3f),
            disabledContentColor = Color.Black,
        ),
    ) {
        Text(stringResource(label), fontSize = 20.sp)
    }
}

@Composable
private fun SettingRow(@StringRes label: Int, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val vibrate = tapFeedback()
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Switch) {
                vibrate()
                onCheckedChange(it)
            }
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), color = HudGreen, fontSize = 24.sp)
        Switch(checked = checked, onCheckedChange = null, colors = switchColors())
    }
}

@Composable
private fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.Black,
    checkedTrackColor = HudGreen,
    checkedBorderColor = HudGreen,
    uncheckedThumbColor = HudGreen,
    uncheckedTrackColor = Color.Black,
    uncheckedBorderColor = HudGreen,
)
