package com.hanseo.dearshot.ui.camera.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import com.hanseo.dearshot.R
import com.hanseo.dearshot.data.remote.template.TemplateGuideResponse

class CameraGuideTransformState {
    var transform by mutableStateOf(CameraGuideTransform())
        private set

    fun applyGesture(centroid: Offset, pan: Offset, zoom: Float) {
        val current = transform
        val nextScale = (current.scale * zoom).coerceIn(0.5f, 2.5f)
        val scaleChange = nextScale / current.scale

        transform = CameraGuideTransform(
            scale = nextScale,
            translation = centroid + pan +
                    (current.translation - centroid) * scaleChange,
        )
    }

    fun reset() {
        transform = CameraGuideTransform()
    }

    fun containsSubjectTap(guide: TemplateGuideResponse, tap: Offset, previewSize: IntSize): Boolean {
        val box = guide.targetSubjectBox ?: return false
        if (guide.referenceWidth <= 0 || guide.referenceHeight <= 0 ||
            previewSize.width <= 0 || previewSize.height <= 0
        ) return false

        // Match the centered ContentScale.Fit used by CameraTemplateOverlay.
        val fit = minOf(
            previewSize.width.toFloat() / guide.referenceWidth,
            previewSize.height.toFloat() / guide.referenceHeight,
        )
        val width = guide.referenceWidth * fit
        val height = guide.referenceHeight * fit
        val origin = Offset((previewSize.width - width) / 2f, (previewSize.height - height) / 2f)
        val point = (tap - transform.translation) / transform.scale - origin
        return point.x / width in box.left..box.right && point.y / height in box.top..box.bottom
    }
}

data class CameraGuideTransform(
    val scale: Float = 1f,
    val translation: Offset = Offset.Zero,
)

@Composable
fun CameraGuideEditor(
    guide: TemplateGuideResponse,
    state: CameraGuideTransformState,
    isEditing: Boolean,
    modifier: Modifier = Modifier,
) {
    val gestureModifier = if (isEditing) {
        Modifier.pointerInput(state) {
            detectTransformGestures { centroid, pan, zoom, _ ->
                state.applyGesture(centroid, pan, zoom)
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .then(gestureModifier),
    ) {
        CameraTemplateOverlay(
            guide = guide,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    val transform = state.transform

                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = transform.scale
                    scaleY = transform.scale
                    translationX = transform.translation.x
                    translationY = transform.translation.y
                },
        )
    }
}

@Composable
fun CameraGuideEditControls(
    onReset: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = Color.Black.copy(alpha = 0.80f),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 5.dp, top = 3.dp, bottom = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.camera_guide_adjust_hint),
                modifier = Modifier.weight(1f, fill = false).padding(end = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
            )
            TextButton(
                onClick = onReset,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(stringResource(R.string.camera_guide_adjust_reset))
            }
            Button(
                onClick = onDone,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(stringResource(R.string.camera_guide_adjust_done))
            }
        }
    }
}
