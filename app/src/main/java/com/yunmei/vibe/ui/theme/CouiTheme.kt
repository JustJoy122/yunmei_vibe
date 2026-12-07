package com.yunmei.vibe.ui.theme

import androidx.compose.runtime.Composable
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * COUI 根主题（实验分支）。
 *
 * 只把内容包进 `COUITheme`：配色与字阶由 COUI 自己的 Scheme 决定，
 * 云莓的主题偏好（深色 / 取色 / 强调色）在这一层暂不映射，留给后续适配。
 */
@Composable
fun CouiTemplateTheme(content: @Composable () -> Unit) {
    COUITheme(content = content)
}
