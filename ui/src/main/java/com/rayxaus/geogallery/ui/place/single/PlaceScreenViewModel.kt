package com.rayxaus.geogallery.ui.place.single

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.ui.navigation.PlaceRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class PlaceScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val photoRepository: PhotoRepository,
    private val placeRepository: PlaceRepository,
    private val clock: Clock,
) : ViewModel() {
    private val placeId = savedStateHandle.toRoute<PlaceRoute>().placeId
    private val userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PlaceScreenUiState> = combine(
        placeRepository.observePlaceSummary(placeId),
        photoRepository.observePhotosByPlace(placeId),
        userMessage
    ) { place, photos, message ->
        if (place == null) return@combine PlaceScreenUiState.NotFound
        PlaceScreenUiState.Success(place, photos, message)
    }
        .catch { emit(PlaceScreenUiState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlaceScreenUiState.Loading
        )

    fun onRename(name: String?) {
        viewModelScope.launch {
            try {
                placeRepository.renamePlace(
                    placeId = placeId,
                    name = name,
                    updatedAt = clock.getCurrentTime(),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                userMessage.value = "couldn't rename the place"
                Log.e("Rename place", e.message.toString())
            }
        }
    }

    fun onUserMessageShown() {
        userMessage.value = null
    }
}