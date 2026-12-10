package com.rayxaus.geogallery.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import com.rayxaus.geogallery.domain.common.model.SyncStatus
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.photo.model.PhotoCaption
import com.rayxaus.geogallery.domain.photo.model.PhotoCaptionSource
import java.time.Instant
import kotlin.math.absoluteValue

internal val singlePhotoMock = listOf(
    previewPhoto(
        id = "photo-1",
        localPath = "photos/2026-10-19-pond.jpg",
        caption = PhotoCaption("Ducks at the city pond", PhotoCaptionSource.USER),
    )
)

internal val manyPhotosMock = listOf(
    previewPhoto(
        id = "photo-1",
        localPath = "photos/2026-10-19-pond.jpg",
        placeId = "pond",
        caption = PhotoCaption("Ducks at the city pond", PhotoCaptionSource.USER),
    ),
    previewPhoto(
        id = "photo-2",
        localPath = "photos/2026-10-19-dam.jpg",
        placeId = "dam",
        caption = PhotoCaption(
            text = "Old dam in the morning fog, the water is almost still",
            source = PhotoCaptionSource.AI,
        ),
    ),
    previewPhoto(
        id = "photo-3",
        localPath = "photos/2026-10-20-park.jpg",
        placeId = "park",
    ),
    previewPhoto(
        id = "photo-4",
        localPath = "photos/2026-10-20-no-location.jpg",
        location = null,
        placeId = null,
    ),
    previewPhoto(
        id = "photo-5",
        localPath = "photos/2026-10-21-hill.jpg",
        placeId = "hill",
        caption = PhotoCaption(
            text = "View from the observation deck on the north hill at sunset",
            source = PhotoCaptionSource.USER,
        ),
        syncStatus = SyncStatus.SYNCED,
    ),
    previewPhoto(
        id = "photo-6",
        localPath = "photos/2026-10-21-trail.jpg",
        placeId = "trail",
    ),
    previewPhoto(
        id = "photo-7",
        localPath = "photos/2026-10-22-lake.jpg",
        placeId = "lake",
        caption = PhotoCaption("West Lake shore, birch trees", PhotoCaptionSource.AI),
    ),
    previewPhoto(
        id = "photo-8",
        localPath = "photos/2026-10-22-no-location.jpg",
        location = null,
        placeId = null,
        caption = PhotoCaption("Screenshot from the museum", PhotoCaptionSource.USER),
    ),
)

/**
 * returns color image instead of the real file, can be used for previews rendering.
 * the color is computed from a provided path, so the neighboring images will have the different colors.
 */
@OptIn(ExperimentalCoilApi::class)
internal val previewImageHandler = AsyncImagePreviewHandler { request ->
    val hue = (request.data.toString().hashCode().absoluteValue % 360).toFloat()
    ColorImage(
        color = Color.hsv(hue = hue, saturation = 0.4f, value = 0.85f).toArgb(),
        width = 300,
        height = 200,
    )
}

private fun previewPhoto(
    id: String,
    localPath: String,
    location: GeoPoint? = GeoPoint(56.841, 60.599, accuracyMeters = 8f),
    placeId: String? = null,
    caption: PhotoCaption? = null,
    syncStatus: SyncStatus = SyncStatus.PENDING,
): Photo {
    val timestamp = Instant.parse("2026-10-19T10:00:00Z")
    return Photo(
        id = id,
        localPath = localPath,
        location = location,
        placeId = placeId,
        caption = caption,
        createdAt = timestamp,
        updatedAt = timestamp,
        syncStatus = syncStatus,
    )
}
