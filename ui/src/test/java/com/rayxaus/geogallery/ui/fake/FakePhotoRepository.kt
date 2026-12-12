package com.rayxaus.geogallery.ui.fake

import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.place.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePhotoRepository(
    initialPhotos: List<Photo> = emptyList(),
    /**
     * error to be thrown after subscription on flow of photos;
     * if it is provided, observe functions will throw error instead of returning flow.
     */
    private val failure: Throwable? = null,
) : PhotoRepository {
    private val _photos = MutableStateFlow<List<Photo>>(initialPhotos)

    override fun observePhotos(): Flow<List<Photo>> {
        val error = failure ?: return _photos.asStateFlow()
        return flow { throw error }
    }

    override fun observePhotosByPlace(placeId: String): Flow<List<Photo>> {
        val error = failure ?: return _photos.asStateFlow().map { photos ->
            photos.filter { photo -> photo.placeId == placeId }
        }
        return flow { throw error }
    }

    override suspend fun add(photo: Photo) {
        _photos.update { photos -> photos + photo }
    }

    override suspend fun addWithPlace(place: Place, photo: Photo) {
        _photos.update { photos -> photos + photo.copy(placeId = place.id) }
    }

    /** updates repo's internal list of photos */
    fun setPhotos(photos: List<Photo>) {
        _photos.value = photos
    }
}
