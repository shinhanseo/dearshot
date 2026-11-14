package com.hanseo.dearshot.ui.camera.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CameraTemplateSummaryHint(
    templateId: String,
    templateVersion: Int,
    summary: String,
    modifier: Modifier = Modifier,
) {
    if (summary.isBlank()) return

    key(templateId, templateVersion, summary) {
        var isVisible by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            delay(7_000.milliseconds)
            isVisible = false
        }

        if (isVisible) {
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(24.dp),
                color = Color.Black.copy(alpha = 0.72f),
                contentColor = Color.White,
            ) {
                Text(
                    text = summary,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 9.dp,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}