package com.hudspeed

import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
import android.view.Surface
import org.junit.Assert.assertEquals
import org.junit.Test

class LandscapeLockTest {
    @Test
    fun keepsTheCurrentLandscapeDirection() {
        assertEquals(SCREEN_ORIENTATION_LANDSCAPE, landscapeLockFor(Surface.ROTATION_90))
        assertEquals(SCREEN_ORIENTATION_REVERSE_LANDSCAPE, landscapeLockFor(Surface.ROTATION_270))
    }
}
