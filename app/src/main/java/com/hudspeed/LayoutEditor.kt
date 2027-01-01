package com.hudspeed

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import java.time.LocalTime

private val HANDLE_SIZE = 32.dp
/** How far around the handle a touch still counts, since fingers are imprecise. */
private val HANDLE_REACH = 16.dp

/** Shows the screen slightly smaller, so the buttons beside it never cover an item. */
@Composable
fun LayoutEditor(
    readings: HudReadings,
    time: LocalTime,
    settings: HudSettings,
    onSave: (HudSettings) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf(settings) }
    var selected by remember { mutableStateOf<HudItem?>(null) }
    BackHandler(onBack = onCancel)

    BoxWithConstraints(modifier) {
        val screenShape = maxWidth / maxHeight
        val readouts = hudReadouts(readings, time, draft)
        val ratios = readouts.ratios(screenShape)
        val placements = draft.placements(ratios)
        // Saving every position keeps the other items still while one changes.
        val fixedDraft = draft.copy(layout = draft.layout + placements)

        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                EditableItems(
                    readouts = readouts,
                    placements = placements,
                    ratios = ratios,
                    selected = selected,
                    onSelect = { selected = it },
                    onPlace = { item, placement ->
                        draft = fixedDraft.copy(layout = fixedDraft.layout + (item to placement))
                    },
                    modifier = Modifier.aspectRatio(screenShape),
                )
            }
            Column(Modifier.width(80.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorButton("\u2713", stringResource(R.string.save)) { onSave(draft) }
                EditorButton("\u2715", stringResource(R.string.cancel), onClick = onCancel)
                EditorButton(stringResource(R.string.reset)) {
                    draft = settings.copy(layout = emptyMap())
                    selected = null
                }
                selected?.let { item ->
                    EditorButton(stringResource(R.string.hide)) {
                        draft = fixedDraft.hide(item)
                        selected = null
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableItems(
    readouts: Map<HudItem, Readout>,
    placements: Map<HudItem, Placement>,
    ratios: Map<HudItem, Float>,
    selected: HudItem?,
    onSelect: (HudItem?) -> Unit,
    onPlace: (HudItem, Placement) -> Unit,
    modifier: Modifier = Modifier,
) {
    var screen by remember { mutableStateOf(IntSize.Zero) }
    HudItems(
        placements,
        ratios,
        modifier
            .border(1.dp, HudGreen)
            .systemGestureExclusion()
            .onSizeChanged { screen = it }
            .pointerInput(Unit) { detectTapGestures { onSelect(null) } },
    ) { item, itemModifier ->
        val placement = placements.getValue(item)
        val ratio = ratios.getValue(item)
        Box(
            itemModifier
                // Smaller items go on top so a larger one cannot block them.
                .zIndex(-placement.height * placement.height * ratio)
                .border(if (item == selected) 3.dp else 1.dp, HudGreen)
                .pointerInput(Unit) { detectTapGestures { onSelect(item) } }
                .dragFrom(placement, onStart = { onSelect(item) }) { start, drag ->
                    onPlace(item, start.moveBy(drag.x / screen.width, drag.y / screen.height, ratio))
                },
        ) {
            ReadoutText(readouts.getValue(item), Modifier.fillMaxSize())
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(HANDLE_REACH, -HANDLE_REACH)
                    .size(HANDLE_SIZE + HANDLE_REACH * 2)
                    .dragFrom(placement, onStart = { onSelect(item) }) { start, drag ->
                        onPlace(item, start.resizeBy(drag.x / screen.width, drag.y / screen.height, ratio))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(HANDLE_SIZE).background(HudGreen).border(2.dp, Color.Black))
            }
        }
    }
}

/** Reports the whole drag so far, so an item held against an edge stays under the finger. */
@Composable
private fun Modifier.dragFrom(
    placement: Placement,
    onStart: () -> Unit,
    onDrag: (start: Placement, drag: Offset) -> Unit,
): Modifier {
    val currentPlacement by rememberUpdatedState(placement)
    val currentOnStart by rememberUpdatedState(onStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    return pointerInput(Unit) {
        var start = currentPlacement
        var total = Offset.Zero
        detectDragGestures(
            onDragStart = {
                start = currentPlacement
                total = Offset.Zero
                currentOnStart()
            },
        ) { change, amount ->
            change.consume()
            total += amount
            currentOnDrag(start, total)
        }
    }
}

@Composable
private fun EditorButton(text: String, description: String = text, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(2.dp, HudGreen)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = HudGreen, fontSize = if (text.length == 1) 32.sp else 20.sp)
    }
}
