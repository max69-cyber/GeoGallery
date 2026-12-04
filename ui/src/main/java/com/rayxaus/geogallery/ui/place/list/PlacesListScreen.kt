package com.rayxaus.geogallery.ui.place.list

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rayxaus.geogallery.ui.navigation.MainTab

@Composable
internal fun PlacesListScreen(
    activeTab: MainTab,
    onTabSelected: (target: MainTab) -> Unit,
    onCameraClick: () -> Unit,
) {
    val viewModel: PlacesListViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    PlacesListContent(
        uiState = uiState.value,
        activeTab = activeTab,
        onTabSelected = onTabSelected,
        onCameraClick = onCameraClick,
    )
}