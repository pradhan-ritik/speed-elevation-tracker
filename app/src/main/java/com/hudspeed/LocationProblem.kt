package com.hudspeed

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.LocationManager

enum class LocationProblem { PERMISSION_DENIED, APPROXIMATE_ONLY, LOCATION_OFF }

fun findLocationProblem(preciseGranted: Boolean, approximateGranted: Boolean, locationOn: Boolean): LocationProblem? =
    when {
        !preciseGranted && approximateGranted -> LocationProblem.APPROXIMATE_ONLY
        !preciseGranted -> LocationProblem.PERMISSION_DENIED
        !locationOn -> LocationProblem.LOCATION_OFF
        else -> null
    }

fun Context.currentLocationProblem(): LocationProblem? = findLocationProblem(
    preciseGranted = hasPreciseLocation(),
    approximateGranted = isGranted(ACCESS_COARSE_LOCATION),
    locationOn = getSystemService(LocationManager::class.java).isProviderEnabled(LocationManager.GPS_PROVIDER),
)

fun Context.hasPreciseLocation(): Boolean = isGranted(ACCESS_FINE_LOCATION)

private fun Context.isGranted(permission: String) = checkSelfPermission(permission) == PERMISSION_GRANTED
