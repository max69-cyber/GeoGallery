package com.rayxaus.geogallery.data.location.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.location.LocationRequestCompat
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class AndroidLocationProvider(
    private val applicationContext: Context,
) : LocationProvider {
    // TODO: if method will be used in future, add network provider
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

        return withTimeoutOrNull(15000.milliseconds) {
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

    // TODO: needs refactoring for JVM testing
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLocation(): Flow<GeoPoint?> {
        val gpsFlow = observeWithProvider(LocationManager.GPS_PROVIDER)
            .onStart<Location?> { emit(null) }
        val networkFlow = observeWithProvider(LocationManager.NETWORK_PROVIDER)
            .onStart<Location?> { emit(null) }

        return combine(gpsFlow, networkFlow) { gps, network ->
            val nowNanos = SystemClock.elapsedRealtimeNanos()

            //Log.d("LocationUpdate", "GPS: ${gps?.accuracy}, NETWORK: ${network?.accuracy}")

            val preferredProviderLocation = listOfNotNull(gps, network)
                .filter { nowNanos - it.elapsedRealtimeNanos <= 30.seconds.inWholeNanoseconds }
                .minWithOrNull(
                    compareBy<Location> { nowNanos - it.elapsedRealtimeNanos > 5.seconds.inWholeNanoseconds }
                        .thenBy { if (it.hasAccuracy()) it.accuracy else Float.MAX_VALUE }
                )

            //Log.d("LocationUpdate", "RESULT: ${preferredProviderLocation?.accuracy}")

            preferredProviderLocation?.let {
                GeoPoint(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    accuracyMeters = if (it.hasAccuracy()) it.accuracy else null
                )
            }
        }.transformLatest {
            emit(it)
            delay(30.seconds)
            emit(null)
        }
    }

    private fun observeWithProvider(provider: String): Flow<Location> {
        val locationManager =
            applicationContext.getSystemService(
                LocationManager::class.java
            ) ?: return emptyFlow()

        return callbackFlow {
            val hasProvider = locationManager.isProviderEnabled(provider)
            val hasFineLocationPermission =
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            if (!hasFineLocationPermission || !hasProvider) {
                close()
                return@callbackFlow
            }

            val listener = object : LocationListenerCompat {
                override fun onLocationChanged(location: Location) {
                    trySend(location)
                }
            }

            // :app Manifest already have location permissions; Manifests will merge after project build
            @SuppressLint("MissingPermission")
            LocationManagerCompat.requestLocationUpdates(
                locationManager,
                provider,
                LocationRequestCompat.Builder(2000L)
                    .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY)
                    .build(),
                ContextCompat.getMainExecutor(applicationContext),
                listener
            )

            @SuppressLint("MissingPermission")
            awaitClose {
                LocationManagerCompat.removeUpdates(
                    locationManager,
                    listener
                )
            }
        }
    }
}