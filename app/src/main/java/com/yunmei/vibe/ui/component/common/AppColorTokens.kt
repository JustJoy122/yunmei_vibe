package com.yunmei.vibe.ui.component.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 跨主题的语义色桥。
 *
 * 这两套主题都提供 `onBackground` / `onSurfaceVariant` 这类同名语义色，只是挂在不同的主题对象上。
 * 页面里出现「只是想拿一个前景色、却被迫写一个 `if (LocalUiMode.current == ...)`」时，用它把
 * 分派收进组件层——一个色值不值得为它保留一处 `when`。
 *
 * 注意：只覆盖两套主题都**存在且语义一致**的角色。某一侧没有的角色（例如 Material 的
 * `surfaceContainerHigh`）不要往这里加，加了就是在掩盖真实差异。
 */
@Composable
fun appOnBackground(): Color = when (LocalUiMode.current) {
    UiMode.Material -> MaterialTheme.colorScheme.onBackground
    UiMode.Miuix -> colorScheme.onBackground
}

@Composable
fun appOnSurfaceVariant(): Color = when (LocalUiMode.current) {
    UiMode.Material -> MaterialTheme.colorScheme.onSurfaceVariant
    UiMode.Miuix -> colorScheme.onSurfaceVariantSummary
}
