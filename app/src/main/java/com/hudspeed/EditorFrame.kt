package com.hudspeed

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shows the screen slightly smaller, so the buttons beside it never cover an item. */
@Composable
fun EditorFrame(
    screenShape: Float,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
    screen: @Composable (Modifier) -> Unit,
) {
    BackHandler(onBack = onCancel)
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            screen(Modifier.aspectRatio(screenShape).border(1.dp, HudGreen))
        }
        Column(Modifier.width(80.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EditorButton("\u2713", stringResource(R.string.save), onSave)
            EditorButton("\u2715", stringResource(R.string.cancel), onCancel)
            buttons()
        }
    }
}

@Composable
fun EditorButton(text: String, description: String = text, onClick: () -> Unit) {
    val vibrate = tapFeedback()
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(2.dp, HudGreen)
            .clickable(role = Role.Button) {
                vibrate()
                onClick()
            }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = HudGreen, fontSize = if (text.length == 1) 32.sp else 20.sp)
    }
}
