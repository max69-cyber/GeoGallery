package com.rayxaus.geogallery.domain.place.service

import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.place.model.Place

sealed interface PlaceMatch {
    data class Matched(val place: Place, val accuracyMeters: Float) : PlaceMatch
    data class Unmatched(val location: GeoPoint, val accuracyMeters: Float) : PlaceMatch
    data class TooInaccurate(val accuracyMeters: Float) : PlaceMatch
    data object NoLocation : PlaceMatch
}

class PlaceResolver(
    private val matcher: PlaceMatcher
) {
    operator fun invoke(location: GeoPoint?, places: List<Place>): PlaceMatch {
        // ?. chain allows to return NoLocation when location OR accuracyMeters == null
        val currentAccuracy = location?.accuracyMeters ?: return PlaceMatch.NoLocation
        if (currentAccuracy > 30f) {
            return PlaceMatch.TooInaccurate(currentAccuracy)
        }

        val res = matcher.getPlaceByGeoPoint(location, places)

        return res?.let { PlaceMatch.Matched(it, currentAccuracy) }
            ?: PlaceMatch.Unmatched(location, currentAccuracy)
    }
}