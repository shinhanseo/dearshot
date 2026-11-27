package com.hanseo.dearshot.ui.camera.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

internal const val CAMERA_EXAMPLE_DOCK_DURATION_MS = 650

@Composable
internal fun CameraExampleIntro(
    previewUrl: String,
    destination: Offset?,
    onDockingStarted: () -> Unit,
    onFinished: () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    var imageLoaded by remember { mutableStateOf<Boolean?>(null) }
    val currentDestination by rememberUpdatedState(destination)
    val startDocking by rememberUpdatedState(onDockingStarted)
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(previewUrl) {
        val canDock = withTimeoutOrNull(2_500L) {
            if (snapshotFlow { imageLoaded }.filterNotNull().first()) {
                snapshotFlow { currentDestination }.filterNotNull().first()
                true
            } else {
                false
            }
        } == true

        if (canDock) {
            delay(1_400L)
            startDocking()
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = CAMERA_EXAMPLE_DOCK_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
        finish()
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val startWidth = minOf(maxWidth * 0.56f, maxHeight * 0.62f * (9f / 16f))
        val startHeight = startWidth * (16f / 9f)
        val startCenter = with(density) {
            Offset(maxWidth.toPx() / 2f, maxHeight.toPx() / 2f)
        }
        val fraction = progress.value
        val center = startCenter + ((destination ?: startCenter) - startCenter) * fraction
        val width = startWidth + (28.dp - startWidth) * fraction
        val height = startHeight + (28.dp - startHeight) * fraction

        AsyncImage(
            model = previewUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onSuccess = { imageLoaded = true },
            onError = { imageLoaded = false },
            modifier = Modifier
                .absoluteOffset {
                    IntOffset(
                        (center.x - width.toPx() / 2f).roundToInt(),
                        (center.y - height.toPx() / 2f).roundToInt(),
                    )
                }
                .size(width, height)
                .clip(RoundedCornerShape(12.dp - 6.dp * fraction)),
        )
    }
}
