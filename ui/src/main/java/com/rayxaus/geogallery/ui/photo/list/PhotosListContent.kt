package com.rayxaus.geogallery.ui.photo.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.rayxaus.geogallery.ui.R
import com.rayxaus.geogallery.ui.components.DotRingLoadingIndicator
import com.rayxaus.geogallery.ui.theme.GeoGalleryTheme
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PhotosListContent(
    uiState: PhotosListUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val layoutDirection = LocalLayoutDirection.current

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
    ) { innerPaddings ->
        val composedPaddings = PaddingValues(
            top = innerPaddings.calculateTopPadding(),
            start = contentPadding.calculateStartPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection)
        )

        when (uiState) {
            PhotosListUiState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(composedPaddings)
                        .fillMaxSize()
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "error",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "couldn't load photos",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            PhotosListUiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(composedPaddings)
                        .fillMaxSize()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        DotRingLoadingIndicator()
                        Text(
                            text = "loading..",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            is PhotosListUiState.Success -> {
                when (uiState.photos.size) {
                    0 -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(composedPaddings)
                                .fillMaxSize()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_camera_splash),
                                    contentDescription = "No photos",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(72.dp)
                                )
                                Text(
                                    text = "no photos yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(100.dp),
                            contentPadding = composedPaddings,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(
                                span = {
                                    GridItemSpan(maxLineSpan)
                                },
                            ) {
                                Text(
                                    text = "${uiState.photos.size} photos in archive",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        top = 0.dp,
                                        start = 16.dp,
                                        bottom = 16.dp,
                                        end = 16.dp,
                                    )
                                )
                            }

                            items(
                                items = uiState.photos,
                                key = { it.id }
                            ) { photo ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    AsyncImage(
                                        model = File(
                                            context.filesDir,
                                            photo.localPath
                                        ),
                                        contentScale = ContentScale.Crop,
                                        contentDescription = null,
                                        modifier = Modifier.matchParentSize()
                                    )
                                }
                            }
                        }

                    }
                }
            }
        }
    }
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