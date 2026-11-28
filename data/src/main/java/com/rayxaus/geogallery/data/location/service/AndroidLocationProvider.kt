package com.rayxaus.geogallery.data.location.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class AndroidLocationProvider(
    private val applicationContext: Context,
) : LocationProvider {
    override suspend fun getCurrentLocation(): GeoPoint? {
        val locationManager =
            applicationContext.getSystemService(
                LocationManager::class.java
            ) ?: return null

        val hasGpsProvider = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val hasFineLocationPermission =
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED


        if (!hasFineLocationPermission || !hasGpsProvider) return null

        return withTimeoutOrNull(3000.milliseconds) {
            suspendCancellableCoroutine { continuation ->
                val cancellationSignal = CancellationSignal()
                // stop the LocationManager operation if coroutine is canceled
                continuation.invokeOnCancellation { cancellationSignal.cancel() }

                // :app Manifest already have location permissions; Manifests will merge after project build
                @SuppressLint("MissingPermission")
                LocationManagerCompat.getCurrentLocation(
                    locationManager,
                    LocationManager.GPS_PROVIDER,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(applicationContext),
                ) { res ->
                    continuation.resume(
                        res?.let { location ->
                            GeoPoint(
                                latitude = location.latitude,
                                longitude = location.longitude,
                                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                            )
                        }
                    )
                }
            }
        }
    }
}