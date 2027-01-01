package com.hudspeed

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

private const val REFRESH_MS = 250L
private val LOCATION_PERMISSIONS = arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION)

@Composable
fun HudApp(activity: MainActivity, preferences: SharedPreferences) {
    val feed = remember { SensorFeed(activity) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var settings by remember { mutableStateOf(preferences.loadHudSettings()) }
    var readings by remember { mutableStateOf(HudReadings()) }
    var time by remember { mutableStateOf(currentMinute()) }
    var problem by remember { mutableStateOf(activity.currentLocationProblem()) }
    var canUseGps by remember { mutableStateOf(activity.hasPreciseLocation()) }
    var permissionBlocked by rememberSaveable { mutableStateOf(false) }
    var askedOnLaunch by rememberSaveable { mutableStateOf(false) }

    val permissionRequest = rememberLauncherForActivityResult(RequestMultiplePermissions()) {
        permissionBlocked = !activity.hasPreciseLocation() &&
            !activity.shouldShowRequestPermissionRationale(ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(Unit) {
        if (!canUseGps && !askedOnLaunch) permissionRequest.launch(LOCATION_PERMISSIONS)
        askedOnLaunch = true
    }

    LifecycleStartEffect(canUseGps) {
        if (canUseGps) feed.start()
        onStopOrDispose {
            feed.stop()
            readings = HudReadings()
        }
    }

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                canUseGps = activity.hasPreciseLocation()
                problem = activity.currentLocationProblem()
                readings = feed.readings()
                time = currentMinute()
                delay(REFRESH_MS)
            }
        }
    }

    fun changeSettings(newSettings: HudSettings) {
        settings = newSettings
        activity.applyWindshieldMode(newSettings)
        preferences.saveHudSettings(newSettings)
    }

    HudScreen(
        readings = readings,
        time = time,
        settings = settings,
        problem = problem,
        permissionBlocked = permissionBlocked,
        onFixProblem = {
            when {
                problem == LocationProblem.LOCATION_OFF ->
                    activity.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                permissionBlocked -> activity.openAppSettings()
                else -> permissionRequest.launch(LOCATION_PERMISSIONS)
            }
        },
        onSettingsChange = ::changeSettings,
        onSettingsPreview = activity::applyWindshieldMode,
        onWindshieldChange = { on ->
            val lockedOrientation = if (on) landscapeLockFor(activity.displayRotation()) else null
            changeSettings(settings.copy(lockedOrientation = lockedOrientation))
        },
    )
}

private fun currentMinute(): LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)

private fun Activity.openAppSettings() =
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
