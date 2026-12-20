package com.yunmei.vibe.ui.screen.subsettings

import com.yunmei.vibe.ui.navigation.safePop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.settings.UnlockSettingsItos
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.viewmodel.SettingsViewModel

/**
 * 二级设置页「开锁」：快速连接 / 自动开门 / 开门后自动退出。
 *
 * 与「主题设置」二级页同款结构（共享 SettingsViewModel + 按 UiMode 分发 Material / Miuix 实现）。
 *
 * 互斥确认（自动开门 ↔ 开门后自动退出）的状态机在 [SettingsViewModel.dangerToggle] 里，
 * 不放在这里：Composable 闭包读到的是组合时的 `state` 快照，而 DataStore 写入是异步的，
 * 两次点击间隔可能只有两百毫秒，闭包里的值还没刷新，互斥判断会被绕过（真机已复现）。
 */
@Composable
fun UnlockSettingsScreen() {
    val navigator = LocalNavigator.current
    val viewModel = viewModel<SettingsViewModel>()
    val functionalState by viewModel.functionalState.collectAsStateWithLifecycle()
    val dangerRequest by viewModel.dangerToggle.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val state = UnlockSettingsUiState(
        settings = functionalState.settings,
    )
    val onBack = navigator.safePop()

    val actions = UnlockSettingsActions(
        onBack = onBack,
        onSetQuickConnect = viewModel::setQuickConnect,
        onSetAutoConnect = viewModel::setAutoConnect,
        onSetAutoExit = viewModel::setAutoExit,
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> UnlockSettingsMiuix(state, actions)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            UnlockSettingsItos(state, actions)
        } else {
            UnlockSettingsCoui(state, actions)
        }
        else -> UnlockSettingsMaterial(state, actions)
    }

    // 确认前不写入偏好，所以任何一级点「放弃」只需清空请求，开关自然回到原位置。
    val isCoui = LocalUiMode.current == UiMode.Coui
    // COUI：OverlayDialog 的显隐由本地的 couiDangerShow 驱动，这样最终级确认 / 放弃时
    // 可以先关弹窗、等退场动画播完，再执行落盘或清状态；请求在退场期间仍保留作为文案数据。
    var couiDangerShow by remember { mutableStateOf(false) }
    var pendingDangerFinal by remember { mutableStateOf(false) }
    if (isCoui) {
        LaunchedEffect(dangerRequest) {
            if (dangerRequest != null) {
                couiDangerShow = true
                pendingDangerFinal = false
            } else {
                couiDangerShow = false
            }
        }
    }
    DangerConfirmDialog(
        level = dangerRequest?.level ?: 0,
        show = if (isCoui) couiDangerShow else (dangerRequest?.level ?: 0) > 0,
        onConfirm = {
            val request = dangerRequest
            if (isCoui && request != null && request.level >= DANGER_LEVEL_FINAL) {
                // 最终级：先收起弹窗，等 onDismissFinished 再真正写入并清请求。
                pendingDangerFinal = true
                couiDangerShow = false
            } else {
                // 前两级只推进 level，弹窗保持显示、内部步进动画照旧。
                viewModel.confirmDangerToggle()
            }
        },
        onDismiss = {
            // 放弃 / 点遮罩 / 返回：请求立即清空（开关保持原位），COUI 节点常驻播退场。
            pendingDangerFinal = false
            viewModel.dismissDangerToggle()
        },
        onDismissFinished = {
            // 只有「最终级点确认」才在退场完成后落盘；取消 / 点遮罩不会走到这里执行动作。
            if (isCoui && pendingDangerFinal) {
                pendingDangerFinal = false
                viewModel.confirmDangerToggle()
            }
        },
    )
}
