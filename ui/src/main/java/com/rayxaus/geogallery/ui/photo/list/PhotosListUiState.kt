package com.rayxaus.geogallery.ui.photo.list

import com.rayxaus.geogallery.domain.photo.model.Photo

internal sealed interface PhotosListUiState {
    data object Loading : PhotosListUiState
    data class Success(val photos: List<Photo>) : PhotosListUiState
    data object Error : PhotosListUiState
}