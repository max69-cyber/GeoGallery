package com.rayxaus.geogallery.domain.place.usecase

import com.rayxaus.geogallery.domain.common.service.Clock
import com.rayxaus.geogallery.domain.common.service.IdGenerator
import com.rayxaus.geogallery.domain.fake.FakeClock
import com.rayxaus.geogallery.domain.fake.FakeIdGenerator
import com.rayxaus.geogallery.domain.fake.FakePlaceRepository
import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.place.model.Place
import com.rayxaus.geogallery.domain.place.service.PlaceMatcher
import com.rayxaus.geogallery.domain.place.service.PlaceResolver
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class MatchPlaceByLocationTest {
    private fun place(
        id: String,
        latitude: Double = 60.0,
        longitude: Double = 30.0,
        radiusMeters: Float = 40f,
    ) = Place(
        id = id,
        centerPoint = GeoPoint(latitude, longitude, null),
        radiusMeters = radiusMeters,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )

    private val fixedNow = Instant.parse("2026-05-12T10:00:00Z")
    private val centerPlace = place(id = "center")

    /**
     * empty [FakeClock] and [FakeIdGenerator] by default: if the use case tries to create
     * a new place, they throw, so the test fails without extra assertions
     */
    private fun matchPlace(
        repository: FakePlaceRepository,
        clock: Clock = FakeClock(),
        idGenerator: IdGenerator = FakeIdGenerator(),
    ) = MatchPlaceByLocation(
        repository = repository,
        placeResolver = PlaceResolver(PlaceMatcher()),
        clock = clock,
        idGen = idGenerator,
    )

    @Test
    fun `returns Matched when the point is inside an existing place`() = runBlocking {
        val location = GeoPoint(60.0, 30.0, 5f)
        val useCase = matchPlace(FakePlaceRepository(places = listOf(centerPlace)))

        val result = useCase(location)

        assertEquals(PlaceResolution.Matched(centerPlace), result)
    }

    @Test
    fun `creates a new place when nothing matches the point`() = runBlocking {
        val location = GeoPoint(60.0, 30.0, 5f)
        val useCase = matchPlace(
            repository = FakePlaceRepository(),
            clock = FakeClock(fixedNow),
            idGenerator = FakeIdGenerator("generated-id"),
        )
        val expected = Place(
            id = "generated-id",
            centerPoint = location,
            createdAt = fixedNow,
            updatedAt = fixedNow,
        )

        val result = useCase(location)

        assertEquals(PlaceResolution.New(expected), result)
    }

    @Test
    fun `returns Failed when accuracy is above the threshold`() = runBlocking {
        val useCase = matchPlace(FakePlaceRepository(places = listOf(centerPlace)))

        val result = useCase(GeoPoint(60.0, 30.0, 45f))

        assertEquals(PlaceResolution.Failed, result)
    }

    @Test
    fun `returns Failed when location is null`() = runBlocking {
        val useCase = matchPlace(FakePlaceRepository(places = listOf(centerPlace)))

        val result = useCase(null)

        assertEquals(PlaceResolution.Failed, result)
    }

    @Test
    fun `returns Failed when accuracy is unknown`() = runBlocking {
        val useCase = matchPlace(FakePlaceRepository(places = listOf(centerPlace)))

        val result = useCase(GeoPoint(60.0, 30.0, null))

        assertEquals(PlaceResolution.Failed, result)
    }
}
