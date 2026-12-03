package com.rayxaus.geogallery.domain.place.service

import com.rayxaus.geogallery.domain.location.model.GeoPoint
import com.rayxaus.geogallery.domain.place.model.Place
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class PlaceResolverTest {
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

    // (60.0, 30.0) with a 40 m radius
    private val centerPlace = place(id = "center")
    private val places = listOf(centerPlace)
    private val emptyPlaces = emptyList<Place>()

    private val resolver = PlaceResolver(PlaceMatcher())

    @Test
    fun `returns NoLocation when location is null`() {
        val result = resolver(null, places)

        assertEquals(PlaceMatch.NoLocation, result)
    }

    @Test
    fun `returns NoLocation when accuracy is unknown`() {
        val result = resolver(GeoPoint(60.0, 30.0, null), places)

        assertEquals(PlaceMatch.NoLocation, result)
    }

    @Test
    fun `returns TooInaccurate when accuracy is above the threshold`() {
        val result = resolver(GeoPoint(60.0, 30.0, 45f), places)

        assertEquals(PlaceMatch.TooInaccurate(45f), result)
    }

    @Test
    fun `allows accuracy equal to the threshold`() {
        val result = resolver(GeoPoint(60.0, 30.0, 30f), places)

        assertEquals(PlaceMatch.Matched(centerPlace, 30f), result)
    }

    @Test
    fun `returns TooInaccurate when accuracy is just above the threshold`() {
        val result = resolver(GeoPoint(60.0, 30.0, 30.1f), places)

        assertEquals(PlaceMatch.TooInaccurate(30.1f), result)
    }

    @Test
    fun `returns Unmatched with the same location when there are no places`() {
        val point = GeoPoint(60.0, 30.0, 5f)

        val result = resolver(point, emptyPlaces)

        assertEquals(PlaceMatch.Unmatched(point, 5f), result)
    }

    @Test
    fun `returns Unmatched when the point is outside of every radius`() {
        // ~55.6 m away from the center, radius is 40 m
        val point = GeoPoint(60.0, 30.001, 5f)

        val result = resolver(point, places)

        assertEquals(PlaceMatch.Unmatched(point, 5f), result)
    }

    @Test
    fun `returns Matched when the point is inside the place`() {
        val fartherPlace = place(id = "farther", longitude = 30.0003) // ~16.7 m
        val overlappingPlaces = listOf(fartherPlace, centerPlace)

        val result = resolver(GeoPoint(60.0, 30.0, 5f), overlappingPlaces)

        assertEquals(PlaceMatch.Matched(centerPlace, 5f), result)
    }
}
