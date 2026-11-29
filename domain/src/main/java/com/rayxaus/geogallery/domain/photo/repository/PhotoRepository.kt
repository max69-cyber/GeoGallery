package com.rayxaus.geogallery.domain.photo.repository

import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.place.model.Place

interface PhotoRepository {
    suspend fun add(photo: Photo)
    suspend fun addWithPlace(place: Place, photo: Photo)
}