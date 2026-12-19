package com.yunmei.vibe.ui.component.dialog

import androidx.compose.runtime.Composable
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState

/**
 * 更新弹窗：下载进度、跳过此版本、稍后、下载并安装。
 *
 * 两套主题各有一份实现，这里按 [LocalUiMode] 分派。
 *
 * @param show 仅 COUI 分支使用：透传给 `OverlayDialog`，让调用方常驻挂载、只切显隐。
 *   Miuix / Material 分支不读取该参数，仍由调用方的挂载条件负责。
 */
@Composable
fun UpdateDialog(
    info: LatestVersionInfo,
    state: UpdateDownloadState,
    onSkip: () -> Unit,
    onLater: () -> Unit,
    onPrimary: () -> Unit,
    show: Boolean = true,
    /** 仅 COUI：OverlayDialog 退场动画结束回调；其它主题忽略。 */
    onDismissFinished: (() -> Unit)? = null,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> UpdateDialogMiuix(info = info, state = state, onSkip = onSkip, onLater = onLater, onPrimary = onPrimary)
        UiMode.Coui -> UpdateDialogCoui(info = info, state = state, onSkip = onSkip, onLater = onLater, onPrimary = onPrimary, show = show, onDismissFinished = onDismissFinished)
        else -> UpdateDialogMaterial(info = info, state = state, onSkip = onSkip, onLater = onLater, onPrimary = onPrimary)
    }
}

/** 主按钮文案：可下载 / 重试 / 立即安装。 */
internal fun updatePrimaryLabel(state: UpdateDownloadState): Int = when (state) {
    is UpdateDownloadState.Ready -> R.string.update_install_now
    is UpdateDownloadState.Failed -> R.string.update_retry
    else -> R.string.update_download_install
}
