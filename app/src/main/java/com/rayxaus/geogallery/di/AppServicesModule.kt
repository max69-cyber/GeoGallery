package com.rayxaus.geogallery.di

import android.content.Context
import com.rayxaus.geogallery.data.location.service.AndroidLocationProvider
import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.location.service.LocationProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Instant
import java.util.UUID
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppServicesModule {
    @Provides
    @Singleton
    fun provideAppClock() = object : Clock {
        override fun getCurrentTime(): Instant = Instant.now()
    }

    @Provides
    @Singleton
    fun provideAppIdGenerator() = object : IdGenerator {
        override fun generateId(): String = UUID.randomUUID().toString()
    }

    @Provides
    @Singleton
    fun provideLocationProvider(@ApplicationContext applicationContext: Context): LocationProvider =
        AndroidLocationProvider(applicationContext)
}