package com.rayxaus.geogallery.domain.location.service

import com.rayxaus.geogallery.domain.location.model.GeoPoint
import kotlinx.coroutines.flow.Flow

interface LocationProvider {
    suspend fun getCurrentLocation(): GeoPoint?
    fun observeLocation(): Flow<GeoPoint?>
}