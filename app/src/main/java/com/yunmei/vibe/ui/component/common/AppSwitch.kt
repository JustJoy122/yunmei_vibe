/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 直接使用该模式原生的开关控件，不做外观抹平。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.yunmei.vibe.core.HapticScene
import com.yunmei.vibe.core.Haptics
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch

/**
 * 通用开关。
 *
 * 只做两件事：按当前界面模式挑一个原生开关、在切换时播一次触感。
 * 外观完全交给各模式自己的 Switch 实现，因此 Material 下是 M3 的
 * 圆角胶囊开关，Miuix 下是 miuix 的开关，两边都不会被「统一风格」拉平。
 *
 * 注意：本组件自带一次 [HapticScene.TOGGLE]，调用方不要再播，否则会双震。
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val handleChange: (Boolean) -> Unit = { next ->
        Haptics.play(context, HapticScene.TOGGLE)
        onCheckedChange(next)
    }

    when (LocalUiMode.current) {
        UiMode.Material -> MaterialSwitch(
            checked = checked,
            onCheckedChange = handleChange,
            modifier = modifier,
            enabled = enabled,
        )

        UiMode.Miuix -> MiuixSwitch(
            checked = checked,
            onCheckedChange = handleChange,
            modifier = modifier,
            enabled = enabled,
        )
    }
}
