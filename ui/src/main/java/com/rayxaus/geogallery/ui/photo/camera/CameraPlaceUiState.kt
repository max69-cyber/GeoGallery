package com.rayxaus.geogallery.ui.photo.camera

internal sealed interface CameraPlaceUiState {
    data object NoLocation : CameraPlaceUiState
    data class Unresolved(val accuracyMeters: Int) : CameraPlaceUiState
    data class New(val accuracyMeters: Int) : CameraPlaceUiState
    data class Matched(val place: UiCameraPlace, val accuracyMeters: Int) : CameraPlaceUiState
}