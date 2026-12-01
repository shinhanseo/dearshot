package com.hanseo.dearshot.ui.camera.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hanseo.dearshot.R
import com.hanseo.dearshot.ui.component.DearShotDecisionContent
import com.hanseo.dearshot.ui.component.DearShotDecisionDialog
import com.hanseo.dearshot.ui.component.DearShotDialogDetail
import com.hanseo.dearshot.ui.component.DearShotDialogDetailDivider
import com.hanseo.dearshot.ui.component.DearShotDialogDetails
import com.hanseo.dearshot.ui.theme.DearShotTheme

@Composable
fun AiAnalysisConsentDialog(
    isSaving: Boolean,
    saveFailed: Boolean,
    onDecision: (Boolean) -> Unit,
) {
    DearShotDecisionDialog(onDismissRequest = {}, dismissEnabled = false) {
        AiAnalysisConsentCard(isSaving, saveFailed, onDecision)
    }
}

@Composable
private fun AiAnalysisConsentCard(
    isSaving: Boolean,
    saveFailed: Boolean,
    onDecision: (Boolean) -> Unit,
) {
    DearShotDecisionContent(
        icon = R.drawable.ic_mypage_ai,
        title = stringResource(R.string.camera_ai_consent_title),
        confirmLabel = stringResource(R.string.camera_ai_consent_enable),
        dismissLabel = stringResource(R.string.camera_ai_consent_skip),
        busyLabel = stringResource(R.string.camera_ai_consent_saving),
        isBusy = isSaving,
        errorMessage = if (saveFailed) stringResource(R.string.camera_ai_consent_save_failed) else null,
        onConfirm = { onDecision(true) },
        onCancel = { onDecision(false) },
    ) {
        Column {
            DearShotDialogDetails {
                DearShotDialogDetail(
                    icon = R.drawable.ic_camera_viewfinder,
                    title = stringResource(R.string.camera_ai_consent_scene),
                    description = stringResource(R.string.camera_ai_consent_scene_description),
                )
                DearShotDialogDetailDivider()
                DearShotDialogDetail(
                    icon = R.drawable.ic_camera_gallery,
                    title = stringResource(R.string.camera_ai_consent_feedback),
                    description = stringResource(R.string.camera_ai_consent_feedback_description),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.camera_ai_consent_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(locale = "ko", widthDp = 352, showBackground = true)
@Composable
private fun AiAnalysisConsentCardPreview() {
    DearShotTheme {
        AiAnalysisConsentCard(isSaving = false, saveFailed = false, onDecision = {})
    }
}
