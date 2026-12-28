/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * Itos 引擎的更新弹窗。参考 KernelSU-ItosEO 的 `DownloadDialogCoui.kt:41-64`：
 * `rememberCouiWindowBackdrop()` + `CouiDialogDefaults.isMaterialSupported()` 决定材质，
 * 内容槽按 `CouiDialogDefaults.contentPadding` 对齐标题左缘，文案用 Kit `Text`。
 */
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.dialog.updatePrimaryLabel
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState
import kotlinx.coroutines.delay

/**
 * Itos 引擎的更新弹窗：使用 COUI-Kit 的 [CouiDialog]，语义与 Material/Miuix/suqi8 三版一致
 * （下载进度、稍后、跳过此版本、下载并安装）。材质与参考 DownloadDialogCoui 一致：
 * 窗口有 backdrop 且 Kit 判定支持（API 33+）时启用 blur 材质并传 backdrop，否则 Kit 纯色面板。
 *
 * [show] / [onDismissFinished] 与 suqi8 的 OverlayDialog 版保持同签名，供调用方常驻挂载；
 * Kit Dialog 自己保留退场窗口（150–250ms），调用方等到 [onDismissFinished] 后再清理视觉快照。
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
    // wasShown 守卫：只有「本节点曾真正显示过、随后被置为 false」才补发 onDismissFinished；
    // 首次组合 show 就是 false（或从未打开）时不回调，避免挂载即误触发。
    var wasShown by remember { mutableStateOf(show) }
    LaunchedEffect(show) {
        if (show) {
            wasShown = true
        } else if (wasShown) {
            wasShown = false
            delay(250)
            onDismissFinished?.invoke()
        }
    }
    val busy = state is UpdateDownloadState.Downloading || state is UpdateDownloadState.Verifying
    val dark = CouiTheme.isDark
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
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
        dark = dark,
        material = material,
        backdrop = backdrop,
        visible = show,
    ) {
        if (state !is UpdateDownloadState.Idle) {
            UpdateProgressItos(
                state = state,
                modifier = Modifier.padding(
                    start = CouiDialogDefaults.contentPadding,
                    end = CouiDialogDefaults.contentPadding,
                    top = 12.dp,
                ),
            )
        }
    }
}

@Composable
private fun UpdateProgressItos(
    state: UpdateDownloadState,
    modifier: Modifier = Modifier,
) {
    val scheme = ItosTheme.colorScheme
    when (state) {
        is UpdateDownloadState.Downloading -> {
            Column(modifier = modifier) {
                CouiText(
                    text = stringResource(R.string.update_downloading, state.percent),
                    kind = CouiTextKind.ItemSummary,
                    color = scheme.labelSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Kit 17.0.2-alpha2 只有媒体进度条 ProgressBar（@RequiresApi(33)、带拖动/跟手光），
                // 没有被动的确定进度条组件；这一处保留 M3 LinearProgressIndicator，颜色走主题色板。
                LinearProgressIndicator(
                    progress = { state.percent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = scheme.primary,
                    trackColor = scheme.outlineVariant,
                )
            }
        }

        UpdateDownloadState.Verifying -> CouiText(
            text = stringResource(R.string.update_verifying),
            modifier = modifier,
            kind = CouiTextKind.ItemSummary,
            color = scheme.labelSecondary,
        )

        is UpdateDownloadState.Failed -> CouiText(
            text = stringResource(R.string.update_verify_failed, state.message),
            modifier = modifier,
            kind = CouiTextKind.ItemSummary,
            color = scheme.error,
        )

        else -> Unit
    }
}
