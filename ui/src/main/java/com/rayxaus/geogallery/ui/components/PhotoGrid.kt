package com.rayxaus.geogallery.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalAsyncImagePreviewHandler
import com.rayxaus.geogallery.domain.photo.model.Photo
import com.rayxaus.geogallery.ui.manyPhotosMock
import com.rayxaus.geogallery.ui.previewImageHandler
import com.rayxaus.geogallery.ui.singlePhotoMock
import com.rayxaus.geogallery.ui.theme.GeoGalleryTheme

@Composable
internal fun PhotoGrid(
    photos: List<Photo>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    topContent: (@Composable () -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.fillMaxSize()
    ) {
        if (topContent != null) {
            item(
                span = {
                    GridItemSpan(maxLineSpan)
                },
            ) {
                topContent()
            }
        }

        items(
            items = photos,
            key = { it.id }
        ) { photo ->
            PhotoImage(
                relativePath = photo.localPath,
                contentDescription = null,
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun PhotoGridPreview() {
    GeoGalleryTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewImageHandler) {
            Surface {
                PhotoGrid(
                    photos = manyPhotosMock,
                    contentPadding = PaddingValues(0.dp),
                    topContent = {
                        PhotoGridMockHeader(text = "${manyPhotosMock.size} photos in archive")
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun PhotoGridSingleItemPreview() {
    GeoGalleryTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewImageHandler) {
            Surface {
                PhotoGrid(
                    photos = singlePhotoMock,
                    contentPadding = PaddingValues(0.dp),
                    topContent = {
                        PhotoGridMockHeader(text = "1 photo in archive")
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewFontScale
@Composable
private fun PhotoGridFontScalePreview() {
    GeoGalleryTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewImageHandler) {
            Surface {
                PhotoGrid(
                    photos = manyPhotosMock,
                    contentPadding = PaddingValues(0.dp),
                    topContent = {
                        PhotoGridMockHeader(
                            text = "18 photos in the archive, all of them taken within the last two weeks"
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun PhotoGridMockHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    )
}