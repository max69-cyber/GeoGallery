package com.rayxaus.geogallery.ui.photo.camera

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import com.rayxaus.geogallery.domain.photo.service.PhotoSource
import com.rayxaus.geogallery.domain.photo.usecase.CapturePhoto
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.domain.place.service.PlaceMatch
import com.rayxaus.geogallery.domain.place.service.PlaceResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
internal class CameraViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val captureUseCase: CapturePhoto,
    private val locationProvider: LocationProvider,
    private val placeResolver: PlaceResolver,
) : ViewModel() {
    // TODO: convert to StateFlow
    val uiState = mutableStateOf<CameraUiState>(CameraUiState.Idle)

    val latestLocation: StateFlow<GeoPoint?> = locationProvider.observeLocation().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
    )

    val currentPlaceUiState: StateFlow<CameraPlaceUiState> =
        latestLocation.combine(placeRepository.observePlaceSummaries()) { location, summaries ->
            val placesList = summaries.map { it.place }
            val summariesById = summaries.associateBy { it.place.id }

            when (val match = placeResolver(location, placesList)) {
                is PlaceMatch.Matched -> CameraPlaceUiState.Matched(
                    place = summariesById.getValue(match.place.id).toUiCameraPlace(),
                    accuracyMeters = match.accuracyMeters.toDisplayMeters(),
                )

                PlaceMatch.NoLocation -> CameraPlaceUiState.NoLocation
                is PlaceMatch.TooInaccurate -> CameraPlaceUiState.Unresolved(
                    match.accuracyMeters.toDisplayMeters()
                )

                is PlaceMatch.Unmatched -> CameraPlaceUiState.New(
                    match.accuracyMeters.toDisplayMeters()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CameraPlaceUiState.NoLocation,
        )

    fun onShutterClick(photoSource: PhotoSource) {
        if (uiState.value == CameraUiState.Working) {
            return
        }

        uiState.value = CameraUiState.Working
        viewModelScope.launch {
            try {
                captureUseCase(photoSource, latestLocation.value)
                uiState.value = CameraUiState.Idle
            } catch (e: Exception) {
                // coroutine is canceled. this isnt crash the app, we can throw it further.
                if (e is CancellationException) throw e

                uiState.value = CameraUiState.Error
                Log.e("Capture", "Could not save photo", e)
            }
        }
    }

    fun onErrorDismiss() {
        if (uiState.value == CameraUiState.Error) {
            uiState.value = CameraUiState.Idle
        }
    }

    private fun Float.toDisplayMeters() = ceil(this).toInt()
}