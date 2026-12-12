package com.rayxaus.geogallery.ui.fake

import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant

class FakePlaceRepository(
    initialPlaces: List<PlaceSummary> = emptyList(),
    /**
     * error to be thrown after subscription on flow of summaries;
     * if it is provided, observe function will throw error instead of returning flow.
     */
    private val failure: Throwable? = null,
    /** error to be thrown by [renamePlace] */
    private val renameFailure: Throwable? = null,
) : PlaceRepository {
    private val _places = MutableStateFlow<List<PlaceSummary>>(initialPlaces)

    override fun observePlaceSummaries(): Flow<List<PlaceSummary>> {
        val error = failure ?: return _places.asStateFlow()
        return flow { throw error }
    }

    override fun observePlaceSummary(placeId: String): Flow<PlaceSummary?> {
        val error = failure ?: return _places.asStateFlow().map { places ->
            places.firstOrNull { summary -> summary.place.id == placeId }
        }
        return flow { throw error }
    }

    override suspend fun getPlacesList(): List<Place> = _places.value.map { it.place }

    override suspend fun addPlace(place: Place) = _places.update {
        it + PlaceSummary(
            place = place,
            photoCount = 0,
            coverPath = null,
        )
    }

    override suspend fun renamePlace(placeId: String, name: String?, updatedAt: Instant) {
        renameFailure?.let { throw it }

        _places.update { places ->
            places.map { summary ->
                if (summary.place.id != placeId) summary
                else summary.copy(place = summary.place.copy(name = name, updatedAt = updatedAt))
            }
        }
    }

    /** updates repo's internal list of places summaries */
    fun setPlaces(places: List<PlaceSummary>) {
        _places.value = places
    }
}