package com.rayxaus.geogallery.ui

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rayxaus.geogallery.ui.components.BottomBarOrientation
import com.rayxaus.geogallery.ui.components.NavigationBar
import com.rayxaus.geogallery.ui.navigation.CameraRoute
import com.rayxaus.geogallery.ui.navigation.MainTab
import com.rayxaus.geogallery.ui.navigation.PhotosRoute
import com.rayxaus.geogallery.ui.navigation.PlaceRoute
import com.rayxaus.geogallery.ui.navigation.PlacesRoute
import com.rayxaus.geogallery.ui.photo.camera.CameraScreen
import com.rayxaus.geogallery.ui.photo.list.PhotosListScreen
import com.rayxaus.geogallery.ui.place.list.PlacesListScreen

@SuppressLint("SourceLockedOrientationActivity")
@Composable
fun GeoGalleryApp() {
    val navController = rememberNavController()

    val activity = LocalActivity.current
    val currentEntry by navController.currentBackStackEntryAsState()

    val entry = currentEntry
    if (activity != null && entry != null) {
        LaunchedEffect(activity, entry) {
            if (entry.destination.hasRoute<CameraRoute>()) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val activeTab = when {
        entry?.destination?.hasRoute<PlacesRoute>() == true -> MainTab.Places
        entry?.destination?.hasRoute<PhotosRoute>() == true -> MainTab.Photos
        else -> MainTab.Places
    }

    val onTabSelected: (MainTab) -> Unit = { tab ->
        when (tab) {
            MainTab.Places -> navController.navigate(PlacesRoute) {
                popUpTo<PlacesRoute> { saveState = true }
                launchSingleTop = true
                restoreState = true
            }

            MainTab.Photos -> navController.navigate(PhotosRoute) {
                popUpTo<PlacesRoute> { saveState = true }
                launchSingleTop = true
                restoreState = true
            }

            MainTab.Map -> Unit
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isTabDestination =
        entry?.destination?.hasRoute<PhotosRoute>() == true || entry?.destination?.hasRoute<PlacesRoute>() == true


    Row(Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (!isLandscape && isTabDestination) {
                    NavigationBar(
                        activeTab = activeTab,
                        onTabSelected = onTabSelected,
                        onCameraClick = { navController.navigate(CameraRoute) },
                        orientation = BottomBarOrientation.Horizontal,
                    )
                }
            },
            modifier = Modifier.weight(1f),
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = PlacesRoute,
            ) {
                composable<PlacesRoute> {
                    PlacesListScreen(
                        contentPadding = innerPadding,
                    )
                }
                composable<PlaceRoute> {

                }

                composable<PhotosRoute> {
                    PhotosListScreen(
                        contentPadding = innerPadding,
                    )
                }
                composable<CameraRoute> {
                    CameraScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            if (isLandscape && isTabDestination) {
                NavigationBar(
                    activeTab = activeTab,
                    onTabSelected = onTabSelected,
                    onCameraClick = { navController.navigate(CameraRoute) },
                    orientation = BottomBarOrientation.Vertical
                )
            }
        }
    }
}