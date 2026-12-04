package com.rayxaus.geogallery.ui.photo.list

import androidx.compose.runtime.Composable
import com.rayxaus.geogallery.ui.navigation.MainTab

@Composable
internal fun PhotosListScreen(
    activeTab: MainTab,
    onTabSelected: (target: MainTab) -> Unit,
) {
    PhotosListContent(
        activeTab = activeTab,
        onTabSelected = onTabSelected,
    )
}