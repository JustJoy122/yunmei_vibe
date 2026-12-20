// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.delay
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.dialog.updatePrimaryLabel
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState

/**
 * Itos 引擎的更新弹窗：使用 COUI-Kit 的 [CouiDialog]，语义与 Material/Miuix/suqi8 三版一致
 * （下载进度、稍后、跳过此版本、下载并安装）。API 33+ 带 Kit 材质，API 31–32 使用 Kit
 * 轮廓与语义色回退。
 *
 * [show] / [onDismissFinished] 与 suqi8 的 OverlayDialog 版保持同签名，供调用方常驻挂载；
 * Kit Dialog 自己保留退场窗口，调用方等到 [onDismissFinished] 后再清理视觉快照。
 */
@Composable
fun ItosUpdateDialog(
    info: LatestVersionInfo,
    state: UpdateDownloadState,
    onSkip: () -> Unit,
    onLater: () -> Unit,
    onPrimary: () -> Unit,
    show: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    // Keep the Kit dialog in composition while it plays its exit animation; report back
    // after the library's 150–250 ms exit window so the caller can release the snapshot.
    LaunchedEffect(show) {
        if (!show) {
            delay(250)
            onDismissFinished?.invoke()
        }
    }
    val busy = state is UpdateDownloadState.Downloading || state is UpdateDownloadState.Verifying
    CouiDialog(
        onDismissRequest = { if (!busy) onLater() },
        title = stringResource(R.string.update_available_title),
        message = stringResource(R.string.update_available_message, info.versionName),
        actionRows = listOf(
            listOf(
                CouiDialogAction(
                    text = stringResource(R.string.update_skip_version),
                    onClick = onSkip,
                    enabled = !busy,
                )
            ),
            listOf(
                CouiDialogAction(
                    text = stringResource(updatePrimaryLabel(state)),
                    onClick = onPrimary,
                    enabled = !busy,
                    style = CouiButtonStyle.Primary,
                )
            ),
            listOf(
                CouiDialogAction(
                    text = stringResource(R.string.update_later),
                    onClick = onLater,
                    enabled = !busy,
                )
            ),
        ),
        dark = CouiTheme.isDark,
        material = if (Build.VERSION.SDK_INT >= 33) {
            CouiDialogDefaults.material(CouiTheme.isDark)
        } else {
            null
        },
        visible = show,
    ) {
        if (state !is UpdateDownloadState.Idle) {
            UpdateProgressItos(state = state, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun UpdateProgressItos(
    state: UpdateDownloadState,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is UpdateDownloadState.Downloading -> {
            Column(modifier = modifier) {
                Text(
                    text = stringResource(R.string.update_downloading, state.percent),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.percent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        UpdateDownloadState.Verifying -> Text(
            text = stringResource(R.string.update_verifying),
            modifier = modifier,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        is UpdateDownloadState.Failed -> Text(
            text = stringResource(R.string.update_verify_failed, state.message),
            modifier = modifier,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )

        else -> Unit
    }
}
