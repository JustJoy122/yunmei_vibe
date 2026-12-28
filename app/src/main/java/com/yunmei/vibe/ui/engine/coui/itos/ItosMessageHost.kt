/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * Itos 全局消息宿主。
 * COUI-Kit 17.0.2-alpha2 没有 Snackbar / 全局提示组件；参考 KernelSU-ItosEO 的
 * `ui/component/material/SnackBar.kt`：用 M3 `SnackbarHost` + `Snackbar` 承载，
 * 外层套 `SwipeToDismissBox` 支持左右滑走（滑动结束 dismiss 当前消息并复位），
 * 颜色取主题注入的 M3 色板（inverseSurface / inverseOnSurface），不再自造语义色。
 */
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material3.Snackbar as MaterialSnackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost as MaterialSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.yunmei.vibe.ui.component.ObserveAsEvents
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone

/**
 * Itos 引擎的全局消息宿主（参考 `SnackBar.kt:14-38`）。
 *
 * Kit 无 Snackbar，这里沿用参考的 M3 `SnackbarHost` 承载，外层 `SwipeToDismissBox`
 * 允许左右滑走；消息色调仍随 [UiMessageBus] 透传（[UiMessageTone] 只用于语义保留，
 * 视觉由主题 M3 色板决定，与参考 `Snackbar(it)` 默认样式一致）。
 */
@Composable
fun ItosMessageHost(modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    val dismissState = rememberSwipeToDismissBoxState()

    ObserveAsEvents(UiMessageBus.messages) { message ->
        hostState.showSnackbar(ItosSnackbarVisuals(message.text, message.tone))
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {},
        onDismiss = {
            hostState.currentSnackbarData?.dismiss()
        },
    ) {
        MaterialSnackbarHost(
            hostState = hostState,
            modifier = modifier,
        ) { data ->
            MaterialSnackbar(snackbarData = data)
        }
    }

    LaunchedEffect(hostState.currentSnackbarData) {
        if (hostState.currentSnackbarData == null) return@LaunchedEffect
        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }
}

private data class ItosSnackbarVisuals(
    override val message: String,
    val tone: UiMessageTone,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
) : SnackbarVisuals
