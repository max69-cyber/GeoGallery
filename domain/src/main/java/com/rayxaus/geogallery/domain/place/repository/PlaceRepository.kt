package com.rayxaus.geogallery.domain.place.repository

import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface PlaceRepository {
    fun observePlaceSummaries(): Flow<List<PlaceSummary>>
    fun observePlaceSummary(placeId: String): Flow<PlaceSummary?>
    suspend fun getPlacesList(): List<Place>
    suspend fun addPlace(place: Place)
    suspend fun renamePlace(placeId: String, name: String?, updatedAt: Instant)
}