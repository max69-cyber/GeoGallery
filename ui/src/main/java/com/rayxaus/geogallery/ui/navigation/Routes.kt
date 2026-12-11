package com.rayxaus.geogallery.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
internal data object PlacesRoute

@Serializable
internal data object CameraRoute

@Serializable
internal data object PhotosRoute

@Serializable
internal data class PlaceRoute(val placeId: String)