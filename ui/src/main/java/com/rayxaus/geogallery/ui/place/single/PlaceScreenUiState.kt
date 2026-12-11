package com.rayxaus.geogallery.ui.place.single

import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.place.model.PlaceSummary

internal sealed interface PlaceScreenUiState {
    data object Loading : PlaceScreenUiState
    data class Success(
        val place: PlaceSummary,
        val photos: List<Photo>,
        val userMessage: String?,
    ) : PlaceScreenUiState

    data object NotFound : PlaceScreenUiState
    data object Error : PlaceScreenUiState
}