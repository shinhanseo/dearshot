package com.hanseo.dearshot.ui.camera.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hanseo.dearshot.R

@Composable
fun AiAnalysisConsentDialog(
    isSaving: Boolean,
    saveFailed: Boolean,
    onDecision: (Boolean) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.camera_ai_consent_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.camera_ai_consent_body))
                if (saveFailed) {
                    Text(
                        text = stringResource(R.string.camera_ai_consent_save_failed),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = { onDecision(true) }) {
                Text(stringResource(R.string.camera_ai_consent_enable))
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = { onDecision(false) }) {
                Text(stringResource(R.string.camera_ai_consent_skip))
            }
        },
    )
}
