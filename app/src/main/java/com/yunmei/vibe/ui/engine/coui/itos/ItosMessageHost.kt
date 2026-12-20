// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar as MaterialSnackbar
import androidx.compose.material3.SnackbarHost as MaterialSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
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
 * Itos 引擎的全局消息宿主。
 *
 * Kit 没有 Snackbar 组件，这里用 Material3 的 [MaterialSnackbarHost] 承载，颜色取
 * ItosTemplateTheme 注入到 MaterialTheme 的色板（error / tertiaryContainer / primary），
 * 与 suqi8 的 CouiSnackbar 保持同一套语义色。
 */
@Composable
fun ItosMessageHost(modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    var tone by remember { mutableStateOf(UiMessageTone.Success) }

    ObserveAsEvents(UiMessageBus.messages) { message ->
        tone = message.tone
        hostState.showSnackbar(message.text)
    }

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

@Composable
private fun itosToneColors(tone: UiMessageTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        UiMessageTone.Error -> scheme.error to scheme.onError
        UiMessageTone.Warning -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        UiMessageTone.Success -> scheme.primary to scheme.onPrimary
    }
}
