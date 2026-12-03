package com.yunmei.vibe.ui.component.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun UpdateDialogMiuix(
    info: LatestVersionInfo,
    state: UpdateDownloadState,
    onSkip: () -> Unit,
    onLater: () -> Unit,
    onPrimary: () -> Unit,
) {
    val busy = state is UpdateDownloadState.Downloading || state is UpdateDownloadState.Verifying
    WindowDialog(
        show = true,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
        title = stringResource(R.string.update_available_title),
        onDismissRequest = { if (!busy) onLater() },
        content = {
            Column {
                Text(text = stringResource(R.string.update_available_message, info.versionName))
                UpdateProgressMiuix(state = state)
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        text = stringResource(R.string.update_skip_version),
                        onClick = onSkip,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(12.dp))
                    TextButton(
                        text = stringResource(R.string.update_later),
                        onClick = onLater,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(12.dp))
                    TextButton(
                        text = stringResource(updatePrimaryLabel(state)),
                        onClick = onPrimary,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            }
        },
    )
}

@Composable
private fun UpdateProgressMiuix(state: UpdateDownloadState) {
    when (state) {
        is UpdateDownloadState.Downloading -> {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(text = stringResource(R.string.update_downloading, state.percent))
                UpdateProgressTrack(
                    progress = state.percent / 100f,
                    trackColor = MiuixTheme.colorScheme.secondaryContainer,
                    indicatorColor = MiuixTheme.colorScheme.primary,
                )
            }
        }

        UpdateDownloadState.Verifying -> Text(
            text = stringResource(R.string.update_verifying),
            modifier = Modifier.padding(top = 12.dp),
        )

        is UpdateDownloadState.Failed -> Text(
            text = stringResource(R.string.update_verify_failed, state.message),
            modifier = Modifier.padding(top = 12.dp),
            color = MiuixTheme.colorScheme.error,
        )

        else -> Unit
    }
}
