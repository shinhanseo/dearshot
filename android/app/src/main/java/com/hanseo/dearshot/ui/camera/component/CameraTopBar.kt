package com.hanseo.dearshot.ui.camera.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hanseo.dearshot.R
import com.hanseo.dearshot.ui.theme.DearShotTheme

@Composable
fun CameraTopBar(
    templateName: String?,
    flashEnabled: Boolean,
    flashAvailable: Boolean,
    onFlashChange: (Boolean) -> Unit,
    onCompositionClick: () -> Unit,
    onMyPageClick: () -> Unit,
    modifier: Modifier = Modifier,
    recommendationCount: Int = 0,
    selectedIndex: Int = 0,
    isSwitching: Boolean = false,
    onPreviousRecommendation: () -> Unit = {},
    onNextRecommendation: () -> Unit = {},
    thumbnailUrl: String? = null,
    onExampleClick: () -> Unit = {},
    showThumbnailImage: Boolean = true,
    makeRoomForThumbnail: Boolean = true,
    onThumbnailCenterChanged: ((Offset) -> Unit)? = null,
) {
    val showNavigation = recommendationCount > 1

    val previousEnabled =
        showNavigation && selectedIndex > 0 && !isSwitching

    val nextEnabled =
        showNavigation &&
                selectedIndex < recommendationCount - 1 &&
                !isSwitching

    val currentOnPrevious by rememberUpdatedState(
        onPreviousRecommendation,
    )

    val currentOnNext by rememberUpdatedState(
        onNextRecommendation,
    )

    val swipeThresholdPx = with(LocalDensity.current) {
        36.dp.toPx()
    }

    val swipeModifier = if (showNavigation) {
        Modifier.pointerInput(
            previousEnabled,
            nextEnabled,
            swipeThresholdPx,
        ) {
            var dragDistance = 0f

            detectHorizontalDragGestures(
                onDragStart = {
                    dragDistance = 0f
                },
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    dragDistance += dragAmount
                },
                onDragEnd = {
                    when {
                        dragDistance <= -swipeThresholdPx &&
                                nextEnabled -> {
                            currentOnNext()
                        }

                        dragDistance >= swipeThresholdPx &&
                                previousEnabled -> {
                            currentOnPrevious()
                        }
                    }

                    dragDistance = 0f
                },
                onDragCancel = {
                    dragDistance = 0f
                },
            )
        }
    } else {
        Modifier
    }

    val flashStateDescription = stringResource(
        if (flashEnabled) {
            R.string.camera_flash_on
        } else {
            R.string.camera_flash_off
        },
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconToggleButton(
                checked = flashEnabled,
                onCheckedChange = onFlashChange,
                enabled = flashAvailable,
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        stateDescription = flashStateDescription
                    },
            ) {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_camera_flash,
                    ),
                    contentDescription = stringResource(
                        R.string.camera_flash,
                    ),
                    modifier = Modifier.size(24.dp),
                    tint = when {
                        !flashAvailable -> {
                            MaterialTheme.colorScheme.onSurface
                                .copy(alpha = 0.38f)
                        }

                        flashEnabled -> {
                            MaterialTheme.colorScheme.primary
                        }

                        else -> {
                            MaterialTheme.colorScheme.onSurface
                        }
                    },
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(swipeModifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (showNavigation) {
                    RecommendationArrow(
                        isPrevious = true,
                        enabled = previousEnabled,
                        onClick = onPreviousRecommendation,
                    )
                }

                if (!showNavigation && isSwitching) {
                    Spacer(Modifier.size(48.dp))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    val hasThumbnail = !thumbnailUrl.isNullOrBlank()
                    val titleOffset by animateDpAsState(
                        targetValue = if (hasThumbnail && !makeRoomForThumbnail) (-24).dp else 0.dp,
                        animationSpec = if (makeRoomForThumbnail) {
                            tween(CAMERA_EXAMPLE_DOCK_DURATION_MS, easing = FastOutSlowInEasing)
                        } else {
                            snap()
                        },
                        label = "compositionTitleOffset",
                    )
                    if (hasThumbnail) {
                        Box(
                            modifier = Modifier.size(48.dp).onGloballyPositioned { coordinates ->
                                onThumbnailCenterChanged?.invoke(
                                    coordinates.localToRoot(
                                        Offset(coordinates.size.width / 2f, coordinates.size.height / 2f),
                                    ),
                                )
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (showThumbnailImage) {
                                IconButton(onClick = onExampleClick, enabled = !isSwitching) {
                                    AsyncImage(
                                        model = thumbnailUrl,
                                        contentDescription = stringResource(R.string.camera_open_template_example),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)),
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .offset { IntOffset(titleOffset.roundToPx(), 0) }
                            .heightIn(min = 48.dp)
                            .clickable(
                                enabled = !isSwitching,
                                role = Role.Button,
                                onClickLabel = stringResource(R.string.camera_open_composition_picker),
                                onClick = onCompositionClick,
                            )
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = templateName ?: stringResource(R.string.camera_choose_composition),
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (showNavigation) {
                    RecommendationArrow(
                        isPrevious = false,
                        enabled = nextEnabled,
                        onClick = onNextRecommendation,
                        showProgress = isSwitching,
                    )
                } else if (isSwitching) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                }
            }

            IconButton(
                onClick = onMyPageClick,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_camera_profile,
                    ),
                    contentDescription = stringResource(
                        R.string.camera_open_my_page,
                    ),
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun RecommendationArrow(
    isPrevious: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    showProgress: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
    ) {
        if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                painter = painterResource(
                    R.drawable.ic_camera_expand_more,
                ),
                contentDescription = stringResource(
                    if (isPrevious) {
                        R.string.camera_previous_recommendation
                    } else {
                        R.string.camera_next_recommendation
                    },
                ),
                modifier = Modifier
                    .size(20.dp)
                    .rotate(
                        if (isPrevious) 90f else -90f,
                    ),
                tint = MaterialTheme.colorScheme.primary.copy(
                    alpha = if (enabled) 1f else 0.25f,
                ),
            )
        }
    }
}

@Preview(
    name = "Three recommendations",
    widthDp = 390,
    showBackground = true,
)
@Composable
private fun CameraTopBarRecommendationsPreview() {
    DearShotTheme {
        CameraTopBar(
            templateName = "테라스의 여유",
            flashEnabled = false,
            flashAvailable = true,
            onFlashChange = {},
            onCompositionClick = {},
            onMyPageClick = {},
            recommendationCount = 3,
            selectedIndex = 0,
        )
    }
}

@Preview(
    name = "Before recommendation",
    widthDp = 390,
    showBackground = true,
)
@Composable
private fun CameraTopBarBeforeRecommendationPreview() {
    DearShotTheme {
        CameraTopBar(
            templateName = null,
            flashEnabled = false,
            flashAvailable = false,
            onFlashChange = {},
            onCompositionClick = {},
            onMyPageClick = {},
        )
    }
}
