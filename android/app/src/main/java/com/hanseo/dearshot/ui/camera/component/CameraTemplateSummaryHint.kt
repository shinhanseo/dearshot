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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hanseo.dearshot.R
import com.hanseo.dearshot.domain.feedback.FirstShotFeedbackState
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
            CameraHintPill(text = summary, modifier = modifier)
        }
    }
}

@Composable
fun CameraCaptureFeedbackHint(
    state: FirstShotFeedbackState,
    modifier: Modifier = Modifier,
) {
    val message = when (state) {
        FirstShotFeedbackState.Requesting, is FirstShotFeedbackState.Checking ->
            R.string.camera_feedback_checking

        is FirstShotFeedbackState.Failed -> R.string.camera_feedback_unavailable
        is FirstShotFeedbackState.Ready -> when (state.actionCode) {
            "MOVE_SUBJECT_LEFT" -> R.string.camera_feedback_move_subject_left
            "MOVE_SUBJECT_RIGHT" -> R.string.camera_feedback_move_subject_right
            "MOVE_SUBJECT_UP" -> R.string.camera_feedback_move_subject_up
            "MOVE_SUBJECT_DOWN" -> R.string.camera_feedback_move_subject_down
            "STEP_CLOSER" -> R.string.camera_feedback_step_closer
            "STEP_BACK" -> R.string.camera_feedback_step_back
            "STRAIGHTEN_HORIZON" -> R.string.camera_feedback_straighten_horizon
            "LOWER_CAMERA" -> R.string.camera_feedback_lower_camera
            "RAISE_CAMERA" -> R.string.camera_feedback_raise_camera
            "REDUCE_HEADROOM" -> R.string.camera_feedback_reduce_headroom
            "FACE_CAMERA" -> R.string.camera_feedback_face_camera
            "RELAX_POSE" -> R.string.camera_feedback_relax_pose
            "IMPROVE_LIGHTING" -> R.string.camera_feedback_improve_lighting
            "SOFTEN_EXPRESSION" -> R.string.camera_feedback_soften_expression
            "KEEP_CURRENT" -> R.string.camera_feedback_keep_current
            else -> R.string.camera_feedback_unavailable
        }
    }
    CameraHintPill(
        text = stringResource(message),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun CameraHintPill(text: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.72f),
        contentColor = Color.White,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
