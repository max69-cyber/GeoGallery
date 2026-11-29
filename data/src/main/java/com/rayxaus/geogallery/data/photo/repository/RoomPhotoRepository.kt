package com.rayxaus.geogallery.data.photo.repository

import androidx.room.withTransaction
import com.rayxaus.geogallery.data.common.GeoGalleryDatabase
import com.rayxaus.geogallery.data.photo.mapper.toPhotoEntity
import com.rayxaus.geogallery.data.place.mapper.toPlaceEntity
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.place.model.Place
import javax.inject.Inject

class RoomPhotoRepository @Inject constructor(private val database: GeoGalleryDatabase) :
    PhotoRepository {
    private val photoDao = database.photoDao()
    private val placeDao = database.placeDao()

    override suspend fun add(photo: Photo) = photoDao.insert(photo.toPhotoEntity())

    override suspend fun addWithPlace(
        place: Place,
        photo: Photo,
    ) = database.withTransaction {
        placeDao.insert(place.toPlaceEntity())
        photoDao.insert(photo.toPhotoEntity())
    }
}