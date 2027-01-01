package com.example.a206714_yurunhe_rimaniza_project2.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean

/**
 * GPS sensor helper. Uses the platform LocationManager (no Google Play
 * services dependency): first the last known fix, otherwise one fresh update.
 */
object LocationHelper {

    fun hasPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun lastKnown(context: Context): Pair<Double, Double>? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        for (provider in providers) {
            try {
                val location: Location? = manager.getLastKnownLocation(provider)
                if (location != null) return location.latitude to location.longitude
            } catch (e: SecurityException) {
                // no permission for this provider, try the next one
            } catch (e: Exception) {
                // provider unavailable, try the next one
            }
        }
        return null
    }

    fun requestSingle(
        context: Context,
        onResult: (latitude: Double, longitude: Double) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasPermission(context)) {
            onError("Location permission is not granted.")
            return
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (provider == null) {
            onError("Location is turned off. Please enable GPS in the emulator settings.")
            return
        }

        // Prefer a FRESH fix (so a new emulator location is picked up). If none arrives
        // within 4 seconds, fall back to the last known fix.
        val fallback = lastKnown(context)
        val delivered = AtomicBoolean(false)
        val handler = Handler(Looper.getMainLooper())

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (delivered.compareAndSet(false, true)) {
                    handler.removeCallbacksAndMessages(null)
                    try { manager.removeUpdates(this) } catch (e: Exception) { }
                    onResult(location.latitude, location.longitude)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

            override fun onProviderEnabled(provider: String) {}

            override fun onProviderDisabled(provider: String) {}
        }
        try {
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (e: SecurityException) {
            onError("Location permission is not granted.")
            return
        } catch (e: Exception) {
            onError("Could not read the location sensor: ${e.message}")
            return
        }
        if (fallback != null) {
            handler.postDelayed({
                if (delivered.compareAndSet(false, true)) {
                    try { manager.removeUpdates(listener) } catch (e: Exception) { }
                    onResult(fallback.first, fallback.second)
                }
            }, 4000)
        }
    }
}
