package com.yunmei.vibe.ui.component.common

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import io.github.suqi8.coui.kmp.basic.Switch as CouiSwitch
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch

/**
 * 跨主题开关。
 *
 * 三个分支各自调用对应设计库的原生开关，外观与触感保持各自体系——
 * 这里只统一「受控参数」，不做视觉抹平。
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    when (LocalUiMode.current) {
        UiMode.Material -> Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled
        )

        UiMode.Miuix -> MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled
        )

        UiMode.Coui -> CouiSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled
        )
    }
}
