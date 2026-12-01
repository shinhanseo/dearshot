package com.hanseo.dearshot.ui.mypage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hanseo.dearshot.R
import com.hanseo.dearshot.ui.component.DearShotDecisionContent
import com.hanseo.dearshot.ui.component.DearShotDecisionDialog
import com.hanseo.dearshot.ui.component.DearShotDialogDetail
import com.hanseo.dearshot.ui.component.DearShotDialogDetailDivider
import com.hanseo.dearshot.ui.component.DearShotDialogDetails

@Composable
internal fun MyPageAccountDialog(
    action: MyPageAccountAction,
    state: MyPageAccountActionState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val deleting = action == MyPageAccountAction.Delete
    val isBusy = state == MyPageAccountActionState.Running

    DearShotDecisionDialog(
        onDismissRequest = onDismiss,
        dismissEnabled = !isBusy,
    ) {
        DearShotDecisionContent(
            icon = if (deleting) R.drawable.ic_mypage_delete else R.drawable.ic_mypage_logout,
            title = stringResource(
                if (deleting) R.string.mypage_delete_account_title else R.string.mypage_logout_title,
            ),
            confirmLabel = stringResource(
                if (deleting) R.string.mypage_delete_account else R.string.mypage_logout,
            ),
            dismissLabel = stringResource(R.string.mypage_account_action_cancel),
            busyLabel = stringResource(R.string.mypage_account_action_running),
            isBusy = isBusy,
            errorMessage = if (state == MyPageAccountActionState.Failed) {
                stringResource(R.string.mypage_account_action_failed)
            } else {
                null
            },
            onConfirm = onConfirm,
            onCancel = onDismiss,
            destructive = deleting,
        ) {
            if (deleting) {
                Column {
                    DearShotDialogDetails {
                        DearShotDialogDetail(
                            icon = R.drawable.ic_camera_profile,
                            title = stringResource(R.string.mypage_delete_account_data_title),
                            description = stringResource(R.string.mypage_delete_account_data_description),
                            destructive = true,
                        )
                        DearShotDialogDetailDivider()
                        DearShotDialogDetail(
                            icon = R.drawable.ic_camera_gallery,
                            title = stringResource(R.string.mypage_delete_account_photos_title),
                            description = stringResource(R.string.mypage_delete_account_photos_description),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.mypage_delete_account_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.mypage_logout_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
