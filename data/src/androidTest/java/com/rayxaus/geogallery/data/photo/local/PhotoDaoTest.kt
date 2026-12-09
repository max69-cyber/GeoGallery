package com.rayxaus.geogallery.data.photo.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.rayxaus.geogallery.data.common.GeoGalleryDatabase
import com.rayxaus.geogallery.data.place.local.PlaceDao
import com.rayxaus.geogallery.data.place.local.PlaceEntity
import com.rayxaus.geogallery.domain.common.model.SyncStatus
import com.rayxaus.geogallery.domain.photo.model.PhotoCaptionSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhotoDaoTest {
    lateinit var database: GeoGalleryDatabase
    lateinit var photoDao: PhotoDao
    lateinit var placeDao: PlaceDao

    val testPlaceEntity = PlaceEntity(
        id = "test-place",
        centerLatitude = 50.0,
        centerLongitude = 30.0,
        radiusMeters = 40f,
        name = "Test place",
        createdAt = 100,
        updatedAt = 100,
        deletedAt = null,
        syncStatus = SyncStatus.PENDING
    )


    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context = context,
            klass = GeoGalleryDatabase::class.java,
        ).build()
        photoDao = database.photoDao()
        placeDao = database.placeDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun photo(
        id: String = "test-photo-id",
        localPath: String = "root/test-photo-path.png",
        latitude: Double? = null,
        longitude: Double? = null,
        accuracyMeters: Float? = null,
        placeId: String? = null,
        captionText: String? = null,
        captionSource: PhotoCaptionSource? = null,
        createdAt: Long = 100,
        updatedAt: Long = 100,
        deletedAt: Long? = null,
        syncStatus: SyncStatus = SyncStatus.PENDING,
    ) = PhotoEntity(
        id = id,
        localPath = localPath,
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracyMeters,
        placeId = placeId,
        captionText = captionText,
        captionSource = captionSource,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        syncStatus = syncStatus,
    )

    @Test
    fun insertAndGet_preservesAllFieldsWhenInsertingAndGettingById() = runTest {
        placeDao.insert(testPlaceEntity)

        val photoWithoutPlace = photo(
            id = "photo-without-place",
        )
        val photoWithPlace = photo(
            id = "photo-with-place",
            localPath = "root/photo-with-place.jpg",
            latitude = 50.0001,
            longitude = 30.0002,
            accuracyMeters = 40f,
            placeId = testPlaceEntity.id,
            captionText = "Test photo",
            captionSource = PhotoCaptionSource.USER,
            createdAt = 300,
            updatedAt = 300,
        )

        photoDao.insert(photoWithoutPlace)
        photoDao.insert(photoWithPlace)

        val resultWithoutPlace = photoDao.getById(photoWithoutPlace.id)
        val resultWithPlace = photoDao.getById(photoWithPlace.id)

        assertEquals(photoWithoutPlace, resultWithoutPlace)
        assertEquals(photoWithPlace, resultWithPlace)
    }

    @Test
    fun insert_rejectsPhotoWithUnknownPlaceId() = runTest {
        val photoWithNotExistingPlace = photo(
            placeId = "not-existing-place",
        )

        try {
            photoDao.insert(photoWithNotExistingPlace)
            fail("Expected foreign key violation")
        } catch (exception: SQLiteConstraintException) {
            // exception type is already checking it
        }

        val result = photoDao.getById(photoWithNotExistingPlace.id)
        assertNull(result)
    }

    @Test
    fun observeAll_emitsNewListWhenPhotoIsAdded() = runTest {
        photoDao.observeAll().test {
            assertEquals(emptyList<PhotoEntity>(), awaitItem())

            val firstPhoto = photo(id = "first-photo", createdAt = 100)
            photoDao.insert(firstPhoto)
            assertEquals(listOf(firstPhoto), awaitItem())

            val secondPhoto = photo(id = "second-photo", createdAt = 200)
            photoDao.insert(secondPhoto)
            assertEquals(listOf(secondPhoto, firstPhoto), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun observeAll_sortsByCreatedAtDescendingThenById() = runTest {
        val oldPhoto = photo(id = "old-photo", createdAt = 100)
        val firstTiePhoto = photo(id = "a-tie-photo", createdAt = 200)
        val secondTiePhoto = photo(id = "b-tie-photo", createdAt = 200)
        val newestPhoto = photo(id = "newest-photo", createdAt = 300)

        photoDao.insert(oldPhoto)
        photoDao.insert(secondTiePhoto)
        photoDao.insert(firstTiePhoto)
        photoDao.insert(newestPhoto)

        val result = photoDao.observeAll().first()

        assertEquals(
            listOf("newest-photo", "a-tie-photo", "b-tie-photo", "old-photo"),
            result.map { it.id },
        )
    }

    @Test
    fun observeAll_ignoresDeletedPhotos() = runTest {
        val livePhoto = photo(id = "live-photo", createdAt = 100)
        val deletedPhoto = photo(id = "deleted-photo", createdAt = 200, deletedAt = 250)

        photoDao.insert(livePhoto)
        photoDao.insert(deletedPhoto)

        val result = photoDao.observeAll().first()

        assertEquals(listOf(livePhoto), result)
    }

    @Test
    fun observeAll_returnsEmptyListWhenThereAreNoPhotos() = runTest {
        val result = photoDao.observeAll().first()

        assertEquals(emptyList<PhotoEntity>(), result)
    }

    @Test
    fun observeByPlace_returnsOnlyLivePhotosOfThatPlace() = runTest {
        val otherPlace = testPlaceEntity.copy(id = "other-place")
        placeDao.insert(testPlaceEntity)
        placeDao.insert(otherPlace)

        val olderPhoto = photo(
            id = "older-photo",
            localPath = "root/older-photo.jpg",
            placeId = testPlaceEntity.id,
            createdAt = 100,
        )
        val newerPhoto = photo(
            id = "newer-photo",
            localPath = "root/newer-photo.jpg",
            placeId = testPlaceEntity.id,
            createdAt = 200,
        )
        val foreignPhoto = photo(
            id = "foreign-photo",
            localPath = "root/foreign-photo.jpg",
            placeId = otherPlace.id,
            createdAt = 300,
        )
        val deletedPhoto = photo(
            id = "deleted-photo",
            localPath = "root/deleted-place-photo.jpg",
            placeId = testPlaceEntity.id,
            createdAt = 400,
            deletedAt = 500,
        )

        photoDao.insert(olderPhoto)
        photoDao.insert(newerPhoto)
        photoDao.insert(foreignPhoto)
        photoDao.insert(deletedPhoto)

        val result = photoDao.observeByPlace(testPlaceEntity.id).first()

        assertEquals(listOf(newerPhoto, olderPhoto), result)
    }

    @Test
    fun observeByPlace_ordersByCreatedAtDescendingThenById() = runTest {
        placeDao.insert(testPlaceEntity)

        val firstTiePhoto = photo(id = "a-tie-photo", placeId = testPlaceEntity.id, createdAt = 200)
        val secondTiePhoto =
            photo(id = "b-tie-photo", placeId = testPlaceEntity.id, createdAt = 200)
        val newestPhoto = photo(id = "newest-photo", placeId = testPlaceEntity.id, createdAt = 300)

        photoDao.insert(secondTiePhoto)
        photoDao.insert(newestPhoto)
        photoDao.insert(firstTiePhoto)

        val result = photoDao.observeByPlace(testPlaceEntity.id).first()

        assertEquals(
            listOf("newest-photo", "a-tie-photo", "b-tie-photo"),
            result.map { it.id },
        )
    }

    @Test
    fun observeByPlace_returnsEmptyListForPlaceWithoutPhotos() = runTest {
        placeDao.insert(testPlaceEntity)

        val result = photoDao.observeByPlace(testPlaceEntity.id).first()

        assertEquals(emptyList<PhotoEntity>(), result)
    }
}