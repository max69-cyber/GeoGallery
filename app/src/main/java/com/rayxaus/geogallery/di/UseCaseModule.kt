package com.rayxaus.geogallery.di

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.photo.repository.PhotoRepository
import com.rayxaus.geogallery.domain.photo.usecase.CapturePhoto
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import com.rayxaus.geogallery.domain.place.service.PlaceMatcher
import com.rayxaus.geogallery.domain.place.service.PlaceResolver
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
        matchPlaceUseCase: MatchPlaceByLocation,
    ) = CapturePhoto(repository, clock, idGenerator, matchPlaceUseCase)

    @Provides
    fun provideMatchPlaceByLocation(
        repository: PlaceRepository,
        placeResolver: PlaceResolver,
        clock: Clock,
        idGenerator: IdGenerator,
    ) = MatchPlaceByLocation(repository, placeResolver, clock, idGenerator)

    @Provides
    fun providePlaceResolver(
        matcher: PlaceMatcher
    ) = PlaceResolver(matcher)

    @Provides
    fun providePlaceMatcher() = PlaceMatcher()
}