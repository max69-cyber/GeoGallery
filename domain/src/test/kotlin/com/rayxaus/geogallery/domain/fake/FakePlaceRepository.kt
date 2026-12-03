package com.rayxaus.geogallery.domain.fake

import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakePlaceRepository(
    var places: List<Place> = emptyList(),
) : PlaceRepository {

    override fun observePlaceSummaries(): Flow<List<PlaceSummary>> = flowOf(emptyList())

    override suspend fun getPlacesList(): List<Place> = places

    override suspend fun addPlace(place: Place) = error("addPlace is not expected here")
}
