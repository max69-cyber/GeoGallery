package com.rayxaus.geogallery.ui.photo.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class PhotosListViewModel @Inject constructor(repository: PhotoRepository) : ViewModel() {
    val uiState: StateFlow<PhotosListUiState> = repository.observePhotos()
        .map<List<Photo>, PhotosListUiState> { list ->
            PhotosListUiState.Success(photos = list)
        }
        .catch { emit(PhotosListUiState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PhotosListUiState.Loading
        )
}