package com.hanseo.dearshot.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun DearShotDecisionDialog(
    onDismissRequest: () -> Unit,
    dismissEnabled: Boolean,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissEnabled,
            dismissOnClickOutside = dismissEnabled,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 368.dp).fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                content = content,
            )
        }
    }
}

@Composable
internal fun DearShotDecisionContent(
    @DrawableRes icon: Int,
    title: String,
    confirmLabel: String,
    dismissLabel: String,
    busyLabel: String,
    isBusy: Boolean,
    errorMessage: String?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    destructive: Boolean = false,
    body: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val accent = if (destructive) colors.error else colors.primary
    val onAccent = if (destructive) colors.onError else colors.onPrimary
    val mutedAccent = lerp(colors.surface, accent, 0.14f)
    val buttonShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Box(
            modifier = Modifier.size(44.dp)
                .background(lerp(colors.surface, accent, 0.12f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(23.dp),
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = type.headlineSmall,
            color = colors.onSurface,
        )

        Spacer(Modifier.height(16.dp))
        body()

        if (!isBusy && errorMessage != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = errorMessage,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = type.bodySmall,
                color = colors.error,
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onConfirm,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = onAccent,
                disabledContainerColor = mutedAccent,
                disabledContentColor = colors.onSurfaceVariant,
            ),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = accent,
                        strokeWidth = 2.dp,
                    )
                }
                Text(
                    text = if (isBusy) busyLabel else confirmLabel,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = type.labelLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onCancel,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = buttonShape,
            border = BorderStroke(1.dp, colors.onSurfaceVariant.copy(alpha = 0.24f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
        ) {
            Text(text = dismissLabel, style = type.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun DearShotDialogDetails(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = lerp(colors.surface, colors.surfaceVariant, 0.65f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp)) { content() }
    }
}

@Composable
internal fun DearShotDialogDetailDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
}

@Composable
internal fun DearShotDialogDetail(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    destructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.padding(top = 2.dp).size(18.dp),
            tint = if (destructive) colors.error else colors.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
