package com.rayxaus.geogallery.domain.place.usecase

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.domain.place.service.PlaceMatcher
import com.rayxaus.geogallery.domain.place.service.PlaceResolver

sealed interface PlaceResolution {
    data class Matched(val place: Place) : PlaceResolution
    data class New(val place: Place) : PlaceResolution
    data object Failed : PlaceResolution
}

class MatchPlaceByLocation(
    private val repository: PlaceRepository,
    private val placeResolver: PlaceResolver,
    private val clock: Clock,
    private val idGen: IdGenerator,
) {
    private val placeMatcher = PlaceMatcher()

    suspend operator fun invoke(location: GeoPoint?): PlaceResolution {
        if (location?.accuracyMeters == null || location.accuracyMeters > 30f) return PlaceResolution.Failed

        val places = repository.getPlacesList()
        val matchedPlace = placeMatcher.getPlaceByGeoPoint(location, places)

        if (matchedPlace != null) return PlaceResolution.Matched(matchedPlace)

        val now = clock.getCurrentTime()
        val newPlace = Place(
            id = idGen.generateId(),
            centerPoint = location,
            createdAt = now,
            updatedAt = now,
        )

        return PlaceResolution.New(newPlace)
    }
}