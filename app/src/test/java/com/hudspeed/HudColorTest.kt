package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HudColorTest {
    @Test
    fun stepsThroughEveryColorAndBackToGreen() {
        val steps = generateSequence(HudColor.GREEN) { it.next() }.take(7).toList()
        assertEquals(HudColor.entries + HudColor.GREEN, steps)
    }

    @Test
    fun itemsAreGreenUnlessChanged() {
        val settings = HudSettings(colors = mapOf(HudItem.TIME to HudColor.RED))
        assertEquals(HudColor.GREEN, settings.colorOf(HudItem.SPEED))
        assertEquals(HudColor.RED, settings.colorOf(HudItem.TIME))
    }

    @Test
    fun readsSavedNames() {
        HudColor.entries.forEach { assertEquals(it, hudColorNamed(it.name)) }
        assertNull(hudColorNamed("PURPLE"))
    }
}
