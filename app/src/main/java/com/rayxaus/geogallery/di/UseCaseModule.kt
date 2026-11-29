package com.rayxaus.geogallery.di

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.photo.usecase.CapturePhoto
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.domain.place.usecase.MatchPlaceByLocation
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {
    @Provides
    fun provideCapturePhoto(
        repository: PhotoRepository,
        clock: Clock,
        idGenerator: IdGenerator,
        locationProvider: LocationProvider,
        matchPlaceUseCase: MatchPlaceByLocation,
    ) = CapturePhoto(repository, clock, idGenerator, locationProvider, matchPlaceUseCase)

    @Provides
    fun provideMatchPlaceByLocation(
        repository: PlaceRepository,
        clock: Clock,
        idGenerator: IdGenerator,
    ) = MatchPlaceByLocation(repository, clock, idGenerator)
}