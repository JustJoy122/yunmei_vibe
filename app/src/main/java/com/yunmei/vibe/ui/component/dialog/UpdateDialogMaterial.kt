package com.yunmei.vibe.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge

@Composable
fun UpdateDialogMaterial(
    info: LatestVersionInfo,
    state: UpdateDownloadState,
    onSkip: () -> Unit,
    onLater: () -> Unit,
    onPrimary: () -> Unit,
) {
    val busy = state is UpdateDownloadState.Downloading || state is UpdateDownloadState.Verifying
    AlertDialog(
        onDismissRequest = { if (!busy) onLater() },
        title = { Text(text = stringResource(R.string.update_available_title)) },
        text = {
            WindowNavigationEventBridge()
            Column {
                Text(text = stringResource(R.string.update_available_message, info.versionName))
                UpdateProgressMaterial(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = onPrimary) {
                Text(text = stringResource(updatePrimaryLabel(state)))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onSkip, enabled = !busy) {
                    Text(text = stringResource(R.string.update_skip_version))
                }
                TextButton(onClick = onLater, enabled = !busy) {
                    Text(text = stringResource(R.string.update_later))
                }
            }
        },
    )
}

@Composable
private fun UpdateProgressMaterial(state: UpdateDownloadState) {
    when (state) {
        is UpdateDownloadState.Downloading -> {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = stringResource(R.string.update_downloading, state.percent),
                    style = MaterialTheme.typography.bodyMedium,
                )
                UpdateProgressTrack(
                    progress = state.percent / 100f,
                    trackColor = MaterialTheme.colorScheme.secondaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                )
            }
        }

        UpdateDownloadState.Verifying -> Text(
            text = stringResource(R.string.update_verifying),
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
        )

        is UpdateDownloadState.Failed -> Text(
            text = stringResource(R.string.update_verify_failed, state.message),
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )

        else -> Unit
    }
}

@Composable
internal fun UpdateProgressTrack(progress: Float, trackColor: Color, indicatorColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(indicatorColor),
        )
    }
}
