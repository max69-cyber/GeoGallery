package com.rayxaus.geogallery.ui.place.single

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.rayxaus.geogallery.domain.common.model.SyncStatus
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.model.PlaceSummary
import com.rayxaus.geogallery.ui.fake.FakeClock
import com.rayxaus.geogallery.ui.fake.FakePhotoRepository
import com.rayxaus.geogallery.ui.fake.FakePlaceRepository
import com.rayxaus.geogallery.ui.test.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class PlaceScreenViewModelTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    private val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val placeId = "place-1"
    private val fixedNow = Instant.parse("2026-12-11T10:00:00Z")

    private val place = Place(
        id = placeId,
        centerPoint = GeoPoint(latitude = 55.79, longitude = 49.10, accuracyMeters = 5f),
        name = "Kazan Kremlin",
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )
    private val summary = PlaceSummary(
        place = place,
        photoCount = 2,
        coverPath = "photos/mine-new.jpg",
    )
    private val photos = listOf(
        photo(id = "mine-new", createdAt = Instant.EPOCH.plusSeconds(10)),
        photo(id = "mine-old", createdAt = Instant.EPOCH),
    )

    private fun photo(id: String, createdAt: Instant) = Photo(
        id = id,
        localPath = "photos/$id.jpg",
        location = null,
        placeId = placeId,
        createdAt = createdAt,
        updatedAt = createdAt,
        syncStatus = SyncStatus.PENDING,
    )

    private fun viewModel(
        placeRepository: FakePlaceRepository = FakePlaceRepository(listOf(summary)),
        photoRepository: FakePhotoRepository = FakePhotoRepository(photos),
        clock: FakeClock = FakeClock(fixedNow),
    ) = PlaceScreenViewModel(
        savedStateHandle = SavedStateHandle(mapOf("placeId" to placeId)),
        placeRepository = placeRepository,
        photoRepository = photoRepository,
        clock = clock,
    )

    @Test
    fun `uiState has Loading as initial state`() = runTest {
        val viewModel = viewModel()
        assertEquals(PlaceScreenUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `uiState exposes place and its photos`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(PlaceScreenUiState.Success(summary, photos, null), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState exposes empty photos list when place has no photos`() = runTest {
        val viewModel = viewModel(photoRepository = FakePhotoRepository(emptyList()))

        viewModel.uiState.test {
            assertEquals(
                PlaceScreenUiState.Success(summary, emptyList(), null),
                awaitItem(),
            )

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState is NotFound when place is deleted`() = runTest {
        val viewModel = viewModel(placeRepository = FakePlaceRepository(emptyList()))

        viewModel.uiState.test {
            assertEquals(PlaceScreenUiState.NotFound, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState is Error when repository fails`() = runTest {
        val viewModel = viewModel(
            placeRepository = FakePlaceRepository(failure = IllegalStateException("db")),
        )

        viewModel.uiState.test {
            assertEquals(PlaceScreenUiState.Error, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onRename stores new name with current time`() = runTest {
        val viewModel = viewModel()
        val states = collectStates(viewModel)

        viewModel.onRename("Renamed place")
        idleMainLooper()
        testScheduler.runCurrent()

        val renamedPlace = (states.last() as PlaceScreenUiState.Success).place.place
        assertEquals("Renamed place", renamedPlace.name)
        assertEquals(fixedNow, renamedPlace.updatedAt)
    }

    @Test
    fun `onRename with null resets the name`() = runTest {
        val viewModel = viewModel()
        val states = collectStates(viewModel)

        viewModel.onRename(null)
        idleMainLooper()
        testScheduler.runCurrent()

        val renamedPlace = (states.last() as PlaceScreenUiState.Success).place.place
        assertNull(renamedPlace.name)
    }

    @Test
    fun `failed rename exposes user message and dismissal clears it`() = runTest {
        val viewModel = viewModel(
            placeRepository = FakePlaceRepository(
                initialPlaces = listOf(summary),
                renameFailure = IllegalStateException("db"),
            ),
        )
        val states = collectStates(viewModel)

        viewModel.onRename("Renamed place")
        idleMainLooper()
        testScheduler.runCurrent()
        assertEquals(
            PlaceScreenUiState.Success(summary, photos, "couldn't rename the place"),
            states.last(),
        )

        viewModel.onUserMessageShown()
        idleMainLooper()
        testScheduler.runCurrent()
        assertEquals(PlaceScreenUiState.Success(summary, photos, null), states.last())
    }

    /** under Robolectric viewModelScope posts work to the main looper, so run it explicitly */
    private fun idleMainLooper() {
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    }

    /** collects every emitted state into a list, so tests can read the latest one */
    private fun kotlinx.coroutines.test.TestScope.collectStates(
        viewModel: PlaceScreenViewModel,
    ): List<PlaceScreenUiState> {
        val states = mutableListOf<PlaceScreenUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { states.add(it) }
        }
        testScheduler.runCurrent()
        return states
    }
}
