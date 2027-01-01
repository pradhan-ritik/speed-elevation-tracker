package com.hudspeed

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalTime

private const val NO_READING = "--"

/** Lays out each placed item and calls [itemContent] with the modifier that puts it there. */
@Composable
fun HudItems(
    placements: Map<HudItem, Placement>,
    ratios: Map<HudItem, Float>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (HudItem, Modifier) -> Unit,
) {
    BoxWithConstraints(modifier) {
        placements.forEach { (item, placement) ->
            val width = placement.height * ratios.getValue(item)
            key(item) {
                itemContent(
                    item,
                    Modifier
                        .offset(maxWidth * placement.left, maxHeight * placement.top)
                        .size(maxWidth * width, maxHeight * placement.height),
                )
            }
        }
    }
}

/** [screenShape] is the screen's width divided by its height. */
fun Map<HudItem, Readout>.ratios(screenShape: Float): Map<HudItem, Float> =
    mapValues { (_, readout) -> readout.aspectRatio() / screenShape }

@Composable
fun hudReadouts(readings: HudReadings, time: LocalTime, settings: HudSettings): Map<HudItem, Readout> = mapOf(
    HudItem.SPEED to Readout(
        value = readings.displaySpeed(settings.metricUnits)?.toString() ?: NO_READING,
        unit = stringResource(if (settings.metricUnits) R.string.kmh else R.string.mph),
        widestValue = "888",
    ),
    HudItem.TIME to Readout(
        value = formatTime(time, settings.militaryTime),
        unit = when {
            settings.militaryTime -> ""
            isMorning(time) -> stringResource(R.string.am)
            else -> stringResource(R.string.pm)
        },
        widestValue = "88:88",
    ),
    HudItem.ELEVATION to Readout(
        value = readings.displayElevation(settings.metricUnits)?.toString() ?: NO_READING,
        unit = stringResource(if (settings.metricUnits) R.string.m else R.string.ft),
        widestValue = "88888",
    ),
)
