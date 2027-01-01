package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HudLayoutTest {
    private val ratios = mapOf(HudItem.SPEED to 1.4f, HudItem.TIME to 1.8f, HudItem.ELEVATION to 1.9f)
    private val placement = Placement(left = 0.2f, top = 0.3f, height = 0.2f)

    @Test
    fun automaticLayoutPutsTimeLeftOfElevationBelowSpeed() {
        val layout = automaticLayout(ratios)
        val speed = layout.getValue(HudItem.SPEED)
        val time = layout.getValue(HudItem.TIME)
        val elevation = layout.getValue(HudItem.ELEVATION)
        assertTrue(speed.top + speed.height < time.top)
        assertTrue(time.left + time.height * 1.8f < elevation.left)
        assertEquals(time.height, elevation.height, 0f)
        layout.forEach { (item, placement) -> assertOnScreen(placement, ratios.getValue(item)) }
    }

    @Test
    fun automaticLayoutCentersSingleItemAtFullSize() {
        val wide = automaticLayout(mapOf(HudItem.ELEVATION to 2f)).getValue(HudItem.ELEVATION)
        assertPlacement(Placement(0f, 0.25f, 0.5f), wide)
        val narrow = automaticLayout(mapOf(HudItem.SPEED to 0.5f)).getValue(HudItem.SPEED)
        assertPlacement(Placement(0.25f, 0f, 1f), narrow)
    }

    @Test
    fun automaticLayoutCanBeEmpty() {
        assertTrue(automaticLayout(emptyMap()).isEmpty())
    }

    @Test
    fun movesWithinScreen() {
        assertPlacement(Placement(0.3f, 0.2f, 0.2f), placement.moveBy(0.1f, -0.1f, ratio = 2f))
        assertPlacement(Placement(0.6f, 0.8f, 0.2f), placement.moveBy(5f, 5f, ratio = 2f))
        assertPlacement(Placement(0f, 0f, 0.2f), placement.moveBy(-5f, -5f, ratio = 2f))
    }

    @Test
    fun resizesFromBottomLeftCorner() {
        assertPlacement(Placement(0.2f, 0.2f, 0.3f), placement.resizeBy(0.2f, -0.1f, ratio = 2f))
    }

    @Test
    fun resizeStopsAtSmallestAndLargestSize() {
        assertPlacement(Placement(0.2f, 0.38f, 0.12f), placement.resizeBy(-5f, 5f, ratio = 2f))
        assertPlacement(Placement(0f, 0f, 0.5f), placement.resizeBy(5f, -5f, ratio = 2f))
    }

    @Test
    fun itemAtScreenEdgeShiftsInwardToGrow() {
        val corner = Placement(left = 0.6f, top = 0f, height = 0.2f)
        assertPlacement(Placement(0.4f, 0f, 0.3f), corner.resizeBy(0.2f, -0.1f, ratio = 2f))
    }

    @Test
    fun wideningUnitKeepsItemOnScreen() {
        assertPlacement(Placement(0.4f, 0.3f, 0.2f), Placement(0.6f, 0.3f, 0.2f).fitOnScreen(ratio = 3f))
    }

    @Test
    fun savedPositionsStayPutWhenAnotherItemIsHidden() {
        val settings = HudSettings(layout = automaticLayout(ratios) + (HudItem.TIME to placement))
        val hidden = settings.hide(HudItem.SPEED).placements(ratios)
        assertEquals(setOf(HudItem.TIME, HudItem.ELEVATION), hidden.keys)
        assertPlacement(placement, hidden.getValue(HudItem.TIME))
    }

    @Test
    fun placesItemThatWasHiddenWhenLayoutWasSaved() {
        val settings = HudSettings(layout = mapOf(HudItem.TIME to placement))
        assertEquals(ratios.keys, settings.placements(ratios).keys)
    }

    @Test
    fun hidingAnItemTurnsOffItsSwitch() {
        HudItem.entries.forEach { item ->
            val settings = HudSettings().hide(item)
            assertEquals(HudItem.entries - item, HudItem.entries.filter(settings::isShown))
        }
    }

    @Test
    fun placementSurvivesSaving() {
        assertEquals(placement, decodePlacement(placement.encode()))
        listOf("", "1,2", "a,b,c", "1,NaN,3", "1,2,3,4").forEach { assertNull(decodePlacement(it)) }
    }

    private fun assertOnScreen(placement: Placement, ratio: Float) {
        assertTrue(placement.left >= -0.001f && placement.left + placement.height * ratio <= 1.001f)
        assertTrue(placement.top >= -0.001f && placement.top + placement.height <= 1.001f)
    }

    private fun assertPlacement(expected: Placement, actual: Placement) {
        assertEquals(expected.left, actual.left, 0.001f)
        assertEquals(expected.top, actual.top, 0.001f)
        assertEquals(expected.height, actual.height, 0.001f)
    }
}
