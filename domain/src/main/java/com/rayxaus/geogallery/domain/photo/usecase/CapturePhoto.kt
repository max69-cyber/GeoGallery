package com.rayxaus.geogallery.domain.photo.usecase

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.photo.service.PhotoSource
import com.rayxaus.geogallery.domain.place.usecase.MatchPlaceByLocation
import com.rayxaus.geogallery.domain.place.usecase.PlaceResolution
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class CapturePhoto(
    private val repository: PhotoRepository,
    private val clock: Clock,
    private val idGen: IdGenerator,
    private val locationProvider: LocationProvider,
    private val matchPlaceUseCase: MatchPlaceByLocation,
) {
    suspend operator fun invoke(photoSource: PhotoSource) {
        val id = idGen.generateId()
        val now = clock.getCurrentTime()


        coroutineScope {
            // getCurrentLocation and acquire will wait for result at same time
            val locationDeferred = async { locationProvider.getCurrentLocation() }
            val path = photoSource.acquire(id)

            // gather the location only if acquire is successfully completed
            val currentLocation = locationDeferred.await()

            val resolution = matchPlaceUseCase(currentLocation)

            val photo = Photo(
                id = id,
                localPath = path,
                location = currentLocation,
                placeId = when (resolution) {
                    PlaceResolution.Failed -> null
                    is PlaceResolution.Matched -> resolution.place.id
                    is PlaceResolution.New -> resolution.place.id
                },
                caption = null,
                createdAt = now,
                updatedAt = now,
                deletedAt = null,
            )

            if (resolution is PlaceResolution.New) {
                repository.addWithPlace(resolution.place, photo)
            } else {
                repository.add(photo)
            }
        }
    }
}