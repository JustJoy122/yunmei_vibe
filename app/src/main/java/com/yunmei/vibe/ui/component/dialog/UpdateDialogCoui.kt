/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 分支的更新弹窗：与 Material/Miuix 两版语义一致（下载进度、跳过此版本、稍后、
 * 下载并安装），改用 COUI 的 `OverlayDialog` + `DialogButtonBar`，不再弹 Material AlertDialog。
 */

package com.yunmei.vibe.ui.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.coui.HideCouiBottomBarWhileComposed
import com.yunmei.vibe.ui.component.coui.couiDialogBlur
import com.yunmei.vibe.ui.component.coui.isCouiBackdropActive
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator as CouiLinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog as CouiOverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun UpdateDialogCoui(
    info: LatestVersionInfo,
    state: UpdateDownloadState,
    onSkip: () -> Unit,
    onLater: () -> Unit,
    onPrimary: () -> Unit,
) {
    val busy = state is UpdateDownloadState.Downloading || state is UpdateDownloadState.Verifying
    HideCouiBottomBarWhileComposed()
    val backdropActive = isCouiBackdropActive()
    CouiOverlayDialog(
        show = true,
        backgroundModifier = if (backdropActive) Modifier.couiDialogBlur() else Modifier,
        backgroundColor = if (backdropActive) {
            androidx.compose.ui.graphics.Color.Transparent
        } else {
            COUITheme.colorScheme.backgroundWithCard
        },
        materialStroke = true,
        enableWindowDim = !backdropActive,
        title = stringResource(R.string.update_available_title),
        summary = stringResource(R.string.update_available_message, info.versionName),
        onDismissRequest = { if (!busy) onLater() },
    ) {
        UpdateProgressCoui(state = state)
        DialogButtonBar(
            // 三个动作照 COUI 的三键条：negative=稍后、neutral=跳过此版本、positive=主操作。
            negative = DialogButtonBarAction(
                text = stringResource(R.string.update_later),
                enabled = !busy,
                onClick = onLater,
            ),
            neutral = DialogButtonBarAction(
                text = stringResource(R.string.update_skip_version),
                enabled = !busy,
                onClick = onSkip,
            ),
            positive = DialogButtonBarAction(
                text = stringResource(updatePrimaryLabel(state)),
                recommended = true,
                onClick = onPrimary,
            ),
        )
    }
}

@Composable
private fun UpdateProgressCoui(state: UpdateDownloadState) {
    when (state) {
        is UpdateDownloadState.Downloading -> {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                CouiText(
                    text = stringResource(R.string.update_downloading, state.percent),
                    style = COUITheme.textStyles.bodyS,
                    color = COUITheme.colorScheme.labelSecondary,
                )
                CouiLinearProgressIndicator(
                    progress = state.percent / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
        }

        UpdateDownloadState.Verifying -> CouiText(
            text = stringResource(R.string.update_verifying),
            modifier = Modifier.padding(top = 12.dp),
            style = COUITheme.textStyles.bodyS,
            color = COUITheme.colorScheme.labelSecondary,
        )

        is UpdateDownloadState.Failed -> CouiText(
            text = stringResource(R.string.update_verify_failed, state.message),
            modifier = Modifier.padding(top = 12.dp),
            style = COUITheme.textStyles.bodyS,
            color = COUITheme.colorScheme.error,
        )

        else -> Unit
    }
}
