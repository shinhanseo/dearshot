package com.hanseo.dearshot.ui.mypage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.hanseo.dearshot.R
import com.hanseo.dearshot.data.local.AiAnalysisPreference
import com.hanseo.dearshot.ui.camera.component.AiAnalysisConsentDialog

@Composable
fun MyPageScreen(
    account: MyPageAccount,
    aiAnalysisPreference: AiAnalysisPreference?,
    saveState: MyPageSaveState,
    accountActionState: MyPageAccountActionState,
    onAiAnalysisChange: (Boolean) -> Unit,
    onOpenPhotos: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenUserGuide: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onAccountAction: (MyPageAccountAction) -> Unit,
    onDismissAccountActionError: () -> Unit,
    onBack: () -> Unit,
) {
    var showConsent by rememberSaveable { mutableStateOf(false) }
    var accountAction by rememberSaveable { mutableStateOf<MyPageAccountAction?>(null) }
    LaunchedEffect(aiAnalysisPreference) {
        if (aiAnalysisPreference == AiAnalysisPreference.Enabled) showConsent = false
    }
    val isSaving = saveState == MyPageSaveState.Saving
    val accountActionRunning = accountActionState == MyPageAccountActionState.Running
    BackHandler(enabled = accountActionRunning) {}
    val aiAnalysisLabel = stringResource(R.string.mypage_ai_analysis)
    val colors = MaterialTheme.colorScheme
    val cardColor = lerp(colors.surface, Color.White, 0.48f)
    val cardBorder = BorderStroke(1.dp, colors.surfaceVariant)
    val cardShape = RoundedCornerShape(18.dp)

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera_expand_more),
                        contentDescription = stringResource(R.string.go_back),
                        modifier = Modifier.rotate(90f),
                    )
                }
                Text(
                    stringResource(R.string.mypage_title),
                    modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp),
            ) {
                if (account == MyPageAccount.Guest) {
                    MyPageGuestLoginCard(onOpenLogin = onOpenLogin)
                }

                MyPageSection(title = stringResource(R.string.mypage_capture_library)) {
                    Surface(
                        onClick = onOpenPhotos,
                        modifier = Modifier.fillMaxWidth(),
                        color = cardColor,
                        shape = cardShape,
                        border = cardBorder,
                    ) {
                        Row(
                            modifier = Modifier.heightIn(min = 64.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MyPageIconBadge(R.drawable.ic_camera_gallery)
                            Text(
                                stringResource(R.string.mypage_session_photos),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Icon(
                                painterResource(R.drawable.ic_camera_expand_more),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp).rotate(-90f),
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                MyPageSection(title = stringResource(R.string.mypage_capture_settings)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = cardColor,
                        shape = cardShape,
                        border = cardBorder,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MyPageIconBadge(R.drawable.ic_mypage_ai)
                                Text(
                                    aiAnalysisLabel,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Switch(
                                    checked = aiAnalysisPreference == AiAnalysisPreference.Enabled,
                                    enabled = aiAnalysisPreference != null && !isSaving,
                                    modifier = Modifier.semantics { contentDescription = aiAnalysisLabel },
                                    colors = SwitchDefaults.colors(
                                        uncheckedTrackColor = colors.surfaceVariant,
                                        uncheckedBorderColor = Color.Transparent,
                                        uncheckedThumbColor = colors.onSurfaceVariant,
                                    ),
                                    onCheckedChange = { enabled ->
                                        if (enabled) {
                                            showConsent = true
                                        } else {
                                            onAiAnalysisChange(enabled)
                                        }
                                    },
                                )
                            }
                            if (saveState == MyPageSaveState.Failed && !showConsent) {
                                Text(
                                    stringResource(R.string.camera_ai_consent_save_failed),
                                    modifier = Modifier.padding(start = 48.dp),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (saveState == MyPageSaveState.DisableFailed) {
                                TextButton(
                                    onClick = { onAiAnalysisChange(false) },
                                    modifier = Modifier.padding(start = 48.dp),
                                ) {
                                    Text(stringResource(R.string.camera_ai_consent_retry_disable))
                                }
                            }
                        }
                    }
                }

                if (account == MyPageAccount.Member) {
                    MyPageSection(title = stringResource(R.string.mypage_account)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = cardColor,
                            shape = cardShape,
                            border = cardBorder,
                        ) {
                            Column {
                                MyPageAccountRow(
                                    title = stringResource(R.string.mypage_logout),
                                    enabled = !isSaving && !accountActionRunning,
                                    onClick = { accountAction = MyPageAccountAction.Logout },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = colors.surfaceVariant,
                                )
                                MyPageAccountRow(
                                    title = stringResource(R.string.mypage_delete_account),
                                    enabled = !isSaving && !accountActionRunning,
                                    destructive = true,
                                    onClick = { accountAction = MyPageAccountAction.Delete },
                                )
                            }
                        }
                    }
                }
                MyPageSection(title = stringResource(R.string.mypage_service_information)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = cardColor,
                        shape = cardShape,
                        border = cardBorder,
                    ) {
                        Column {
                            MyPageExternalLinkRow(
                                title = stringResource(R.string.mypage_user_guide),
                                icon = R.drawable.ic_mypage_guide,
                                onClick = onOpenUserGuide,
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = colors.surfaceVariant,
                            )
                            MyPageExternalLinkRow(
                                title = stringResource(R.string.mypage_privacy_policy),
                                icon = R.drawable.ic_mypage_privacy,
                                onClick = onOpenPrivacyPolicy,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConsent && aiAnalysisPreference != AiAnalysisPreference.Enabled) {
        AiAnalysisConsentDialog(
            isSaving = isSaving,
            saveFailed = saveState == MyPageSaveState.Failed,
            onDecision = { enabled ->
                if (!enabled) showConsent = false
                onAiAnalysisChange(enabled)
            },
        )
    }

    accountAction?.let { action ->
        MyPageAccountDialog(
            action = action,
            state = accountActionState,
            onConfirm = { onAccountAction(action) },
            onDismiss = {
                if (!accountActionRunning) {
                    onDismissAccountActionError()
                    accountAction = null
                }
            },
        )
    }
}

@Composable
private fun MyPageExternalLinkRow(title: String, icon: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MyPageIconBadge(icon)
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Icon(
                painter = painterResource(R.drawable.ic_open_external),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MyPageAccountRow(
    title: String,
    enabled: Boolean,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, enabled = enabled, color = Color.Transparent) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val colors = MaterialTheme.colorScheme
            Text(
                title,
                modifier = Modifier.weight(1f),
                color = if (destructive) colors.error else colors.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Icon(
                painterResource(R.drawable.ic_camera_expand_more),
                contentDescription = null,
                modifier = Modifier.size(18.dp).rotate(-90f),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MyPageSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            modifier = Modifier.padding(start = 4.dp).semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        content()
    }
}

@Composable
private fun MyPageGuestLoginCard(onOpenLogin: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary, 0.09f),
        shape = RoundedCornerShape(22.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier.padding(16.dp),
        ) {
            val stackLogin = maxWidth < 256.dp || LocalDensity.current.fontScale >= 1.3f
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MyPageIconBadge(R.drawable.ic_camera_profile, modifier = Modifier.size(46.dp))
                    Text(
                        text = stringResource(R.string.mypage_guest),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (!stackLogin) {
                        MyPageLoginButton(onOpenLogin)
                    }
                }
                if (stackLogin) {
                    MyPageLoginButton(onOpenLogin, modifier = Modifier.align(Alignment.End))
                }
            }
        }
    }
}

@Composable
private fun MyPageLoginButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(stringResource(R.string.mypage_login), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun MyPageIconBadge(icon: Int, modifier: Modifier = Modifier.size(36.dp)) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier.background(colors.primary.copy(alpha = 0.09f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.primary,
        )
    }
}
