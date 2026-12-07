package com.rayxaus.geogallery.ui.photo.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun PhotosListScreen(
    contentPadding: PaddingValues,
) {
    val viewModel = hiltViewModel<PhotosListViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PhotosListContent(
        uiState = uiState,
        contentPadding = contentPadding,
    )
}