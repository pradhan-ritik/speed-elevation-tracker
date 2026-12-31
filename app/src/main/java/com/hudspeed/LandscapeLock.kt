package com.hudspeed

import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
import android.view.Surface

/** Maps the display's current rotation to the fixed orientation that keeps it there. */
fun landscapeLockFor(displayRotation: Int): Int = when (displayRotation) {
    Surface.ROTATION_180, Surface.ROTATION_270 -> SCREEN_ORIENTATION_REVERSE_LANDSCAPE
    else -> SCREEN_ORIENTATION_LANDSCAPE
}
