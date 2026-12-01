package com.rayxaus.geogallery.ui.photo.camera

import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import java.time.Instant

internal data class UiCameraPlace(
    val id: String,
    val name: String?,
    val createdAt: Instant,
    val photoCount: Int,
    val coverPath: String?,
)

internal fun PlaceSummary.toUiCameraPlace(): UiCameraPlace = UiCameraPlace(
    id = this.place.id,
    name = this.place.name,
    createdAt = this.place.createdAt,
    photoCount = this.photoCount,
    coverPath = this.coverPath,
)
