package com.rayxaus.geogallery.ui.photo.camera

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.rayxaus.geogallery.ui.R
import com.rayxaus.geogallery.ui.place.getPlaceDisplayName
import com.rayxaus.geogallery.ui.theme.GeoGalleryTheme
import com.rayxaus.geogallery.ui.theme.Red
import java.io.File
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CameraContent(
    uiState: CameraUiState,
    placeUiState: CameraPlaceUiState,
    onErrorDismiss: () -> Unit,
    permissionState: CameraPermissionState,
    flashState: FlashState,
    isGridVisible: Boolean,
    onPermissionRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    onFlashChange: () -> Unit,
    onGridToggle: () -> Unit,
    onBack: () -> Unit,
    onCameraFlip: () -> Unit,
    onShutterClick: () -> Unit,
    cameraPreview: @Composable (modifier: Modifier) -> Unit,
    controlsRotation: Float,
    showShutterOverlay: Boolean,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]

    val snackbarHostState = remember { SnackbarHostState() }

    val isCameraAvailable = permissionState == CameraPermissionState.Granted
    val isWorking = uiState == CameraUiState.Working

    LaunchedEffect(uiState) {
        if (uiState == CameraUiState.Error) {
            snackbarHostState.showSnackbar(
                message = "couldn't save photo",
                duration = SnackbarDuration.Short
            )
            onErrorDismiss()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        TopAppBar(
            title = {},
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    enabled = !isWorking,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = "Back",
                        modifier = Modifier.rotate(controlsRotation),
                    )
                }
            },
            actions = {
                if (isCameraAvailable) {
                    IconButton(
                        onClick = onFlashChange,
                        enabled = !isWorking,
                        modifier = Modifier.semantics {
                            stateDescription = when (flashState) {
                                FlashState.Off -> "Flash: Off"
                                FlashState.Auto -> "Flash: Automatic"
                                FlashState.On -> "Flash: On"
                                FlashState.Flashlight -> "Flash: Flashlight"
                            }
                        },
                    ) {
                        Icon(
                            painter = when (flashState) {
                                FlashState.Off -> painterResource(R.drawable.ic_flash_off)
                                FlashState.Auto -> painterResource(R.drawable.ic_flash_auto)
                                FlashState.On -> painterResource(R.drawable.ic_flash_on)
                                FlashState.Flashlight -> painterResource(R.drawable.ic_flashlight)
                            },
                            contentDescription = "Change flash mode",
                            modifier = Modifier.rotate(controlsRotation),
                        )
                    }

                    Spacer(Modifier.width(6.dp))

                    IconButton(
                        onClick = onGridToggle,
                        modifier = Modifier.semantics {
                            stateDescription =
                                if (isGridVisible) "Grid enabled" else "Grid disabled"
                        }
                    ) {
                        Icon(
                            painter = if (isGridVisible) painterResource(R.drawable.ic_grid_3x3)
                            else painterResource(R.drawable.ic_grid_3x3_off),

                            contentDescription = "Toggle grid",
                            modifier = Modifier.rotate(controlsRotation),
                        )
                    }
                }
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                actionIconContentColor = MaterialTheme.colorScheme.onBackground,
            )
        )
        when (permissionState) {
            CameraPermissionState.Granted -> {
                // camera preview (4:3)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier.aspectRatio(
                            ratio = 3f / 4f
                        ),
                    ) {
                        cameraPreview(Modifier.matchParentSize())

                        if (isGridVisible) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val height = size.height
                                val width = size.width

                                val lineOffsets = listOf(
                                    Pair(
                                        Offset(width / 3, 0f),
                                        Offset(width / 3, height),
                                    ),
                                    Pair(
                                        Offset(width / 3 * 2, 0f),
                                        Offset(width / 3 * 2, height),
                                    ),
                                    Pair(
                                        Offset(0f, height / 3),
                                        Offset(width, height / 3),
                                    ),
                                    Pair(
                                        Offset(0f, height / 3 * 2),
                                        Offset(width, height / 3 * 2),
                                    )
                                )

                                lineOffsets.forEach { pair ->
                                    drawLine(
                                        start = pair.first,
                                        end = pair.second,
                                        color = Color.White.copy(alpha = 0.5f),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                            }
                        }

                        if (showShutterOverlay) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(MaterialTheme.colorScheme.background)
                            )
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.align(Alignment.TopCenter),
                        ) { data ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp)
                            ) {
                                Text(
                                    text = data.visuals.message,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(
                                        vertical = 10.dp,
                                        horizontal = 16.dp,
                                    )
                                )
                            }
                        }
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 20.dp, bottom = 48.dp)
                ) {
                    // bottom bar with 2 layers:
                    // 1: current places pill
                    when (placeUiState) {
                        is CameraPlaceUiState.Matched -> CurrentPlacePill(
                            label = getPlaceDisplayName(
                                placeUiState.place.name,
                                placeUiState.place.createdAt,
                                locale = locale,
                            ),
                            accuracy = placeUiState.accuracyMeters,
                            isLive = true,
                        )

                        is CameraPlaceUiState.New -> CurrentPlacePill(
                            label = "NEW PLACE",
                            accuracy = placeUiState.accuracyMeters,
                            isLive = true,
                        )

                        CameraPlaceUiState.NoLocation -> CurrentPlacePill(
                            label = "NO LOCATION",
                            accuracy = null,
                            isLive = false,
                        )

                        is CameraPlaceUiState.Unresolved -> CurrentPlacePill(
                            label = "TOO IMPRECISE",
                            accuracy = placeUiState.accuracyMeters,
                            isLive = false,
                        )
                    }

                    // 2: bar with a target place, a shutter button, and a flip btn for camera
                    CameraBottomBar(
                        placeUiState = placeUiState,
                        onTargetPlaceClick = {},
                        onShutterClick = onShutterClick,
                        onFlipClick = onCameraFlip,
                        controlsRotation = controlsRotation,
                        isButtonsDisabled = isWorking,
                    )
                }
            }

            CameraPermissionState.Requestable -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CameraAccessPrompt(
                        splashRes = R.drawable.ic_camera_splash,
                        title = "allow camera access",
                        description = "app needs camera access to take photos",
                        onButtonClick = onPermissionRequest,
                        buttonText = "allow access",
                    )
                }
            }

            CameraPermissionState.NeedsRationale -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CameraAccessPrompt(
                        splashRes = R.drawable.ic_warn_splash,
                        title = "camera access denied",
                        description = "allow camera access to take photos",
                        onButtonClick = onPermissionRequest,
                        buttonText = "try again",
                    )
                }
            }

            CameraPermissionState.SettingsRequired -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CameraAccessPrompt(
                        splashRes = R.drawable.ic_lock_splash,
                        title = "enable camera access",
                        description = "in app settings, open Permissions and allow Camera access",
                        onButtonClick = onOpenSettings,
                        buttonText = "open settings",
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraAccessPrompt(
    @DrawableRes splashRes: Int,
    title: String,
    description: String,
    onButtonClick: () -> Unit,
    buttonText: String,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 20.dp),
    ) {
        Icon(
            painter = painterResource(splashRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(96.dp),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
        }
        FilledTonalButton(
            onClick = onButtonClick,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background
            ),
        ) {
            Text(
                text = buttonText,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CurrentPlacePill(
    label: String,
    accuracy: Int?,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onBackground,
                shape = CircleShape
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    color = if (isLive) Red else MaterialTheme.colorScheme.onSurfaceVariant,
                    shape = CircleShape,
                )
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (accuracy != null) {
            Text(
                text = "·",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "±$accuracy m",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun CameraBottomBar(
    placeUiState: CameraPlaceUiState,
    onTargetPlaceClick: () -> Unit,
    onShutterClick: () -> Unit,
    onFlipClick: () -> Unit,
    controlsRotation: Float,
    isButtonsDisabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f)
        ) {
            val isTargetEnabled = placeUiState is CameraPlaceUiState.Matched && !isButtonsDisabled

            val targetPlaceContentDescription = when (placeUiState) {
                is CameraPlaceUiState.Matched -> {
                    val placeName = getPlaceDisplayName(
                        name = placeUiState.place.name,
                        createdAt = placeUiState.place.createdAt,
                        locale = locale
                    )
                    "Open $placeName"
                }

                is CameraPlaceUiState.New -> "New place"
                is CameraPlaceUiState.Unresolved, CameraPlaceUiState.NoLocation -> "No place"
            }

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .alpha(if (isTargetEnabled) 1f else 0.4f)
                    .rotate(controlsRotation)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(
                                onClick = onTargetPlaceClick,
                                role = Role.Button,
                                enabled = isTargetEnabled,
                            )
                            .semantics(mergeDescendants = true) {
                                contentDescription = targetPlaceContentDescription
                            },
                    ) {
                        when (placeUiState) {
                            is CameraPlaceUiState.Matched -> {
                                val coverPath = placeUiState.place.coverPath

                                if (coverPath != null) {
                                    AsyncImage(
                                        model = File(
                                            context.filesDir,
                                            coverPath
                                        ),
                                        contentScale = ContentScale.Crop,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .matchParentSize()
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_no_image),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            is CameraPlaceUiState.New -> Icon(
                                painter = painterResource(R.drawable.ic_new_location),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            is CameraPlaceUiState.Unresolved, CameraPlaceUiState.NoLocation -> Icon(
                                painter = painterResource(R.drawable.ic_no_location),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (placeUiState is CameraPlaceUiState.Matched) {
                        val density = LocalDensity.current

                        CompositionLocalProvider(
                            LocalDensity provides Density(
                                density = density.density,
                                fontScale = 1f
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    // a bit less than half: the badge overlaps the corner more than it sticks out
                                    .graphicsLayer {
                                        translationX = size.width / 3f
                                        translationY = size.height / 3f
                                    }
                                    .clip(CircleShape)
                                    .defaultMinSize(minHeight = 20.dp, minWidth = 20.dp)
                                    .background(MaterialTheme.colorScheme.onBackground)
                            ) {
                                val formattedCount =
                                    if (placeUiState.place.photoCount < 100) "${placeUiState.place.photoCount}"
                                    else "99+"

                                Text(
                                    text = formattedCount,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.background,
                                    maxLines = 1,
                                    modifier = Modifier.padding(
                                        vertical = 2.dp,
                                        horizontal = 4.dp
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .alpha(if (!isButtonsDisabled) 1f else 0.4f)
                    .border(
                        width = 2.dp,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    .semantics {
                        contentDescription = "Take photo"
                    }
                    .clickable(
                        onClick = onShutterClick,
                        role = Role.Button,
                        enabled = !isButtonsDisabled,
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .alpha(if (!isButtonsDisabled) 1f else 0.4f)
                    .border(
                        width = 2.dp,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    .clickable(
                        onClick = onFlipClick,
                        role = Role.Button,
                        enabled = !isButtonsDisabled,
                    )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_flip_camera),
                    contentDescription = "Flip camera",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.rotate(controlsRotation)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CameraContentGrantedStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Working,
            placeUiState = CameraPlaceUiState.NoLocation,
            onErrorDismiss = {},
            permissionState = CameraPermissionState.Granted,
            flashState = FlashState.On,
            isGridVisible = false,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentMatchedStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.Matched(
                place = cameraPlaceMock(photoCount = 12),
                accuracyMeters = 9,
            ),
            onErrorDismiss = {},
            permissionState = CameraPermissionState.Granted,
            flashState = FlashState.On,
            isGridVisible = false,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentNewPlaceStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.New(accuracyMeters = 12),
            onErrorDismiss = {},
            permissionState = CameraPermissionState.Granted,
            flashState = FlashState.On,
            isGridVisible = false,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentUnresolvedStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.Unresolved(accuracyMeters = 45),
            onErrorDismiss = {},
            permissionState = CameraPermissionState.Granted,
            flashState = FlashState.On,
            isGridVisible = false,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentRequestableStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.NoLocation,
            onErrorDismiss = {},
            permissionState = CameraPermissionState.Requestable,
            flashState = FlashState.On,
            isGridVisible = true,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentNeedsRationaleStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.NoLocation,
            onErrorDismiss = {},
            permissionState = CameraPermissionState.NeedsRationale,
            flashState = FlashState.On,
            isGridVisible = true,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CameraContentSettingsRequiredStatePreview() {
    GeoGalleryTheme {
        CameraContent(
            uiState = CameraUiState.Idle,
            placeUiState = CameraPlaceUiState.NoLocation,
            onErrorDismiss = {},
            permissionState = CameraPermissionState.SettingsRequired,
            flashState = FlashState.On,
            isGridVisible = true,
            onPermissionRequest = {},
            onOpenSettings = {},
            onFlashChange = {},
            onGridToggle = {},
            onBack = {},
            onCameraFlip = {},
            onShutterClick = {},
            cameraPreview = {},
            controlsRotation = 0f,
            showShutterOverlay = false,
        )
    }
}

@PreviewLightDark
@Composable
private fun CurrentPlacePillMatchedPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "Kazan Kremlin",
                accuracy = 9,
                isLive = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CurrentPlacePillUnnamedPlacePreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "New place · May 12",
                accuracy = 12,
                isLive = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CurrentPlacePillNewPlacePreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "NEW PLACE",
                accuracy = 12,
                isLive = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CurrentPlacePillUnresolvedPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "TOO IMPRECISE",
                accuracy = 45,
                isLive = false,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CurrentPlacePillNoLocationPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "NO LOCATION",
                accuracy = null,
                isLive = false,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(fontScale = 2f)
@Composable
private fun CurrentPlacePillLongNamePreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CurrentPlacePill(
                label = "Bolshaya Sadovaya street 12, courtyard of an apartment building",
                accuracy = 45,
                isLive = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private fun cameraPlaceMock(
    name: String? = "Kazan Kremlin",
    photoCount: Int = 12,
    coverPath: String? = null,
) = UiCameraPlace(
    id = "place-1",
    name = name,
    createdAt = Instant.parse("2026-05-12T10:15:30Z"),
    photoCount = photoCount,
    coverPath = coverPath,
)

@PreviewLightDark
@Composable
private fun CameraBottomBarMatchedPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Matched(
                    place = cameraPlaceMock(photoCount = 12),
                    accuracyMeters = 9,
                ),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

/**
 * the cover itself isn't loaded in previews (there's no such file), so this checks
 * the badge placement over an empty thumbnail
 */
@PreviewLightDark
@Composable
private fun CameraBottomBarMatchedWithCoverPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Matched(
                    place = cameraPlaceMock(
                        name = "Bolshaya Sadovaya street 12, courtyard of an apartment building",
                        photoCount = 128,
                        coverPath = "photos/kremlin.jpg",
                    ),
                    accuracyMeters = 9,
                ),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CameraBottomBarMatchedDisabledPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Matched(
                    place = cameraPlaceMock(),
                    accuracyMeters = 9,
                ),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = true,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CameraBottomBarNewPlacePreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.New(accuracyMeters = 12),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CameraBottomBarUnresolvedPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Unresolved(accuracyMeters = 45),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CameraBottomBarNoLocationPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.NoLocation,
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

/**
 * stress state: landscape controls rotation
 */
@Preview
@Composable
private fun CameraBottomBarRotatedPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Matched(
                    place = cameraPlaceMock(),
                    accuracyMeters = 9,
                ),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 90f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

/**
 * stress state: large font scale — the badge must not break the 54 dp thumbnail
 */
@Preview(fontScale = 2f)
@Composable
private fun CameraBottomBarLargeFontPreview() {
    GeoGalleryTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CameraBottomBar(
                placeUiState = CameraPlaceUiState.Matched(
                    place = cameraPlaceMock(photoCount = 128),
                    accuracyMeters = 9,
                ),
                onTargetPlaceClick = {},
                onShutterClick = {},
                onFlipClick = {},
                controlsRotation = 0f,
                isButtonsDisabled = false,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}