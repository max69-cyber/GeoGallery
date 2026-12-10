package com.rayxaus.geogallery.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.LocalAsyncImagePreviewHandler
import com.rayxaus.geogallery.ui.R
import com.rayxaus.geogallery.ui.previewImageHandler
import com.rayxaus.geogallery.ui.theme.GeoGalleryTheme
import java.io.File

@Composable
internal fun PhotoImage(
    relativePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    iconSize: Dp = 24.dp,
) {
    val context = LocalContext.current

    var isImageLoadingFailed by remember(relativePath) { mutableStateOf(false) }

    Box(
        modifier = modifier,
    ) {
        if (relativePath != null && !isImageLoadingFailed) {
            AsyncImage(
                model = File(
                    context.filesDir,
                    relativePath,
                ),
                contentScale = contentScale,
                contentDescription = contentDescription,
                onError = { isImageLoadingFailed = true },
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_no_image),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(iconSize),
            )
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun PhotoImagePreview() {
    GeoGalleryTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewImageHandler) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(160.dp),
            ) {
                PhotoImage(
                    relativePath = "photos/2026-10-19-pond.jpg",
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PhotoImageEmptyPreview() {
    GeoGalleryTheme {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(160.dp),
        ) {
            PhotoImage(
                relativePath = null,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
