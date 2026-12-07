package com.rayxaus.geogallery.ui.photo.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.rayxaus.geogallery.ui.theme.GeoGalleryTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PhotosListContent(
    uiState: PhotosListUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "photos",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = Color.Transparent,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPaddings -> }
}

@PreviewLightDark
@Composable
private fun PhotosListContentSuccessPreview() {
    GeoGalleryTheme {
        PhotosListContent(
            uiState = PhotosListUiState.Success(manyPhotosMock),
            contentPadding = PaddingValues(0.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun PhotosListContentSuccessSingleItemPreview() {
    GeoGalleryTheme {
        PhotosListContent(
            uiState = PhotosListUiState.Success(singlePhotoMock),
            contentPadding = PaddingValues(0.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun PhotosListContentSuccessEmptyPreview() {
    GeoGalleryTheme {
        PhotosListContent(
            uiState = PhotosListUiState.Success(emptyList()),
            contentPadding = PaddingValues(0.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun PhotosListContentLoadingPreview() {
    GeoGalleryTheme {
        PhotosListContent(
            uiState = PhotosListUiState.Loading,
            contentPadding = PaddingValues(0.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun PhotosListContentErrorPreview() {
    GeoGalleryTheme {
        PhotosListContent(
            uiState = PhotosListUiState.Error,
            contentPadding = PaddingValues(0.dp),
        )
    }
}