package com.hanseo.dearshot.ui.camera.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hanseo.dearshot.R
import com.hanseo.dearshot.data.remote.template.TemplateSummaryResponse
import com.hanseo.dearshot.ui.camera.TemplateSceneSelectionState
import com.hanseo.dearshot.ui.camera.TemplateSelectionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraTemplateSelectionSheet(
    uiState: TemplateSelectionUiState,
    sceneState: TemplateSceneSelectionState,
    onSceneSelected: (String) -> Unit,
    onTemplateClick: (TemplateSummaryResponse) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onDismiss: () -> Unit,
) {
    // 시트 위치에 따라 달라지는 내부 제약 대신 화면 높이를 기준으로 한다.
    val contentHeight = LocalConfiguration.current.screenHeightDp.dp * 0.85f
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = colors.surface,
        dragHandle = null,
        // 기본 상단 inset은 시트 offset과 연동된다. 높이 재측정 루프를 피한다.
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            // 내용 변경과 무관하게 시트의 펼침 기준 높이를 유지한다.
            modifier = Modifier
                .fillMaxWidth()
                .height(contentHeight)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.template_selection_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera_close),
                        contentDescription = stringResource(R.string.camera_close_template_example),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            CameraTemplateSceneSelector(
                state = sceneState,
                onSceneSelected = onSceneSelected,
            )

            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                when (uiState) {
                    TemplateSelectionUiState.Idle -> if (sceneState.isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        }
                    } else if (sceneState.scenes.isEmpty()) {
                        TemplateSelectionMessage(
                            message = stringResource(R.string.template_selection_empty),
                        )
                    }

                    TemplateSelectionUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    is TemplateSelectionUiState.Error -> {
                        TemplateSelectionMessage(
                            message = stringResource(
                                R.string.template_selection_error,
                            ),
                            onRetry = onRetry,
                        )
                    }

                    is TemplateSelectionUiState.Success -> {
                        if (uiState.templates.isEmpty()) {
                            TemplateSelectionMessage(
                                message = stringResource(
                                    R.string.template_selection_empty,
                                ),
                            )
                        } else {
                            TemplateSelectionGrid(
                                state = uiState,
                                onTemplateClick = onTemplateClick,
                                onLoadMore = onLoadMore,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateSelectionGrid(
    state: TemplateSelectionUiState.Success,
    onTemplateClick: (TemplateSummaryResponse) -> Unit,
    onLoadMore: () -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = state.templates,
            key = { it.id },
        ) { template ->
            TemplateSelectionItem(
                template = template,
                onClick = {
                    onTemplateClick(template)
                },
            )
        }

        if (state.hasNext || state.isLoadingMore || state.loadMoreError != null) item(
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.loadMoreError != null) {
                    Text(
                        text = stringResource(
                            R.string.template_selection_more_error,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (state.isLoadingMore) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                    )
                } else if (state.hasNext) {
                    TextButton(
                        onClick = onLoadMore,
                    ) {
                        Text(
                            text = stringResource(
                                if (state.loadMoreError != null) {
                                    R.string.template_selection_retry
                                } else {
                                    R.string.template_selection_more
                                },
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateSelectionItem(
    template: TemplateSummaryResponse,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        color = colors.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(5.dp)) {
            AsyncImage(
                model = template.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                    .clip(RoundedCornerShape(12.dp)).background(colors.surfaceVariant),
            )
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 7.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = template.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TemplateSelectionMessage(
    message: String,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .heightIn(min = 180.dp),
        verticalArrangement = Arrangement.spacedBy(
            space = 16.dp,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )

        if (onRetry != null) {
            Button(
                onClick = onRetry,
            ) {
                Text(
                    text = stringResource(
                        R.string.template_selection_retry,
                    ),
                )
            }
        }
    }
}
