package com.rayxaus.geogallery.data.place.repository

import com.rayxaus.geogallery.data.place.local.PlaceDao
import com.rayxaus.geogallery.data.place.mapper.toPlace
import com.rayxaus.geogallery.data.place.mapper.toPlaceEntity
import com.rayxaus.geogallery.data.place.mapper.toPlaceSummary
import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import com.rayxaus.geogallery.domain.place.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

class RoomPlaceRepository @Inject constructor(private val placeDao: PlaceDao) : PlaceRepository {
    override fun observePlaceSummaries(): Flow<List<PlaceSummary>> =
        placeDao.observeAll().map { summaryRows ->
            summaryRows.map { summaryRow -> summaryRow.toPlaceSummary() }
        }

    override fun observePlaceSummary(placeId: String): Flow<PlaceSummary?> =
        placeDao.observeById(placeId).map { it?.toPlaceSummary() }

    override suspend fun getPlacesList(): List<Place> = placeDao.getList().map { it.toPlace() }
    override suspend fun addPlace(place: Place) = placeDao.insert(place.toPlaceEntity())
    override suspend fun renamePlace(
        placeId: String,
        name: String?,
        updatedAt: Instant
    ) = placeDao.rename(
        id = placeId,
        name = name,
        updatedAt = updatedAt.toEpochMilli(),
    )
}