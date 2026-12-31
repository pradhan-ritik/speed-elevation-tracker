package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationProblemTest {
    @Test
    fun noProblemWhenPreciseAndOn() {
        assertNull(findLocationProblem(preciseGranted = true, approximateGranted = true, locationOn = true))
    }

    @Test
    fun reportsEachProblem() {
        assertEquals(LocationProblem.PERMISSION_DENIED, findLocationProblem(false, false, true))
        assertEquals(LocationProblem.APPROXIMATE_ONLY, findLocationProblem(false, true, true))
        assertEquals(LocationProblem.LOCATION_OFF, findLocationProblem(true, true, false))
    }

    @Test
    fun asksForPermissionBeforeTurningLocationOn() {
        assertEquals(LocationProblem.PERMISSION_DENIED, findLocationProblem(false, false, false))
    }
}
