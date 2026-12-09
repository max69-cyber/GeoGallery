package com.rayxaus.geogallery.domain.photo.repository

import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.place.model.Place
import kotlinx.coroutines.flow.Flow

interface PhotoRepository {
    fun observePhotos(): Flow<List<Photo>>
    fun observePhotosByPlace(placeId: String): Flow<List<Photo>>
    suspend fun add(photo: Photo)
    suspend fun addWithPlace(place: Place, photo: Photo)
}