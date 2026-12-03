package com.rayxaus.geogallery.domain.place.usecase

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.domain.place.service.PlaceMatch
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
    suspend operator fun invoke(location: GeoPoint?): PlaceResolution {
        val places = repository.getPlacesList()

        return when (val placeMatch = placeResolver(location, places)) {
            is PlaceMatch.Matched -> PlaceResolution.Matched(placeMatch.place)
            PlaceMatch.NoLocation, is PlaceMatch.TooInaccurate -> PlaceResolution.Failed
            is PlaceMatch.Unmatched -> {
                val now = clock.getCurrentTime()

                PlaceResolution.New(
                    Place(
                        id = idGen.generateId(),
                        centerPoint = placeMatch.location,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
            }
        }
    }
}