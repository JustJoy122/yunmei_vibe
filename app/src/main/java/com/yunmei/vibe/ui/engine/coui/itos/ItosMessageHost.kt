/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * Itos 全局消息宿主。
 * COUI-Kit 17.0.2-alpha2 没有 Snackbar / 全局提示组件；参考 KernelSU-ItosEO 的
 * `ui/component/material/SnackBar.kt`：用 M3 `SnackbarHost` + `Snackbar` 承载，
 * 外层套 `SwipeToDismissBox` 支持左右滑走（滑动结束 dismiss 当前消息并复位），
 * 颜色与其它引擎的 GlobalMessageHost 同口径：按 `UiMessageTone` 从主题注入的 M3 色板取
 * 容器/内容色（ItosTheme 把 COUI 色板重映射到 M3），不再让成功/错误提示同色。
 */
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material3.Snackbar as MaterialSnackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost as MaterialSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.yunmei.vibe.ui.component.ObserveAsEvents
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone

/**
 * Itos 引擎的全局消息宿主（参考 `SnackBar.kt:14-38`）。
 *
 * Kit 无 Snackbar，这里沿用参考的 M3 `SnackbarHost` 承载，外层 `SwipeToDismissBox`
 * 允许左右滑走；[UiMessageTone] 与其它引擎一致地参与着色（见 [itosToneColors]）。
 */
@Composable
fun ItosMessageHost(modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    val dismissState = rememberSwipeToDismissBoxState()
    var tone by remember { mutableStateOf(UiMessageTone.Success) }

    ObserveAsEvents(UiMessageBus.messages) { message ->
        tone = message.tone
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
            val (containerColor, contentColor) = itosToneColors(tone)
            MaterialSnackbar(
                snackbarData = data,
                containerColor = containerColor,
                contentColor = contentColor,
            )
        }
    }

    LaunchedEffect(hostState.currentSnackbarData) {
        if (hostState.currentSnackbarData == null) return@LaunchedEffect
        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }
}

/** 按 [UiMessageTone] 取容器/内容色，与 Material/Miuix/suqi8 的 GlobalMessageHost 同口径。 */
@Composable
private fun itosToneColors(tone: UiMessageTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        UiMessageTone.Error -> scheme.error to scheme.onError
        UiMessageTone.Warning -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        UiMessageTone.Success -> scheme.primary to scheme.onPrimary
    }
}

private data class ItosSnackbarVisuals(
    override val message: String,
    val tone: UiMessageTone,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
) : SnackbarVisuals
