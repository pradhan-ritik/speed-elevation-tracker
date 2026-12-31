package com.hudspeed

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.location.OnNmeaMessageListener
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

private const val UPDATE_INTERVAL_MS = 1000L
private const val NANOS_PER_MS = 1_000_000L

class SensorFeed(context: Context) {
    private val locationManager = context.getSystemService(LocationManager::class.java)
    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val barometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
    private var tracker = newTracker()

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (location.hasSpeed()) {
                tracker.onSpeed(location.speed.toDouble(), location.elapsedRealtimeNanos / NANOS_PER_MS)
            }
        }

        // Android 10 and older crash if these are not overridden.
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

    private val nmeaListener = OnNmeaMessageListener { message, _ ->
        tracker.onNmea(message, SystemClock.elapsedRealtime())
    }

    private val pressureListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) =
            tracker.onPressure(event.values[0].toDouble(), event.timestamp / NANOS_PER_MS)

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
    }

    fun readings(): HudReadings = tracker.readings(SystemClock.elapsedRealtime())

    @SuppressLint("MissingPermission")
    fun start() {
        locationManager.addNmeaListener(nmeaListener, Handler(Looper.getMainLooper()))
        locationManager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            UPDATE_INTERVAL_MS,
            0f,
            locationListener,
            Looper.getMainLooper(),
        )
        barometer?.let {
            sensorManager.registerListener(pressureListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        locationManager.removeUpdates(locationListener)
        locationManager.removeNmeaListener(nmeaListener)
        sensorManager.unregisterListener(pressureListener)
        tracker = newTracker()
    }

    private fun newTracker() = HudTracker(hasBarometer = barometer != null)
}
