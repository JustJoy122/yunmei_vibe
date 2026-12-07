/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 使用该模式原生的设置行组件，不做外观抹平。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.basic.Switch as CouiSwitch
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedSwitchItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 通用「带开关的设置行」。
 *
 * 对外参数与调用姿势固定：图标 + 标题 + 说明 + 选中态 + 切换回调。
 * 内部不做任何自绘：
 * - Material 下走 [SegmentedSwitchItem]，由它负责分段卡片外观、行高与触感；
 * - Miuix 下走 miuix 的 [SwitchPreference]，由它负责卡片行、开关动画与内边距。
 *
 * 两种模式下「点行任意位置」都能切换，这是两个原生组件本来就有的行为，
 * 不是本层额外加的。
 */
@Composable
fun AppSettingItem(
    icon: ImageVector? = null,
    title: String,
    summary: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    hapticScene: HapticType? = HapticType.TOGGLE,
    onCheckedChange: (Boolean) -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedSwitchItem(
            icon = icon,
            title = title,
            summary = summary,
            checked = checked,
            enabled = enabled,
            // SegmentedSwitchItem 自带一次触感且无法关闭，这里按默认档原样传。
            hapticScene = hapticScene ?: HapticType.TOGGLE,
            onCheckedChange = onCheckedChange,
        )

        UiMode.Coui -> {
            val context = LocalContext.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.let {
                    CouiIcon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    CouiText(text = title)
                    summary?.let {
                        CouiText(
                            text = it,
                            modifier = Modifier.padding(top = 2.dp),
                            fontSize = 12.sp,
                        )
                    }
                }
                CouiSwitch(
                    checked = checked,
                    enabled = enabled,
                    onCheckedChange = { next ->
                        if (hapticScene != null) {
                            AppHaptics.perform(context, hapticScene)
                        }
                        onCheckedChange(next)
                    },
                )
            }
        }

        else -> {
            val context = LocalContext.current
            SwitchPreference(
                title = title,
                summary = summary,
                startAction = icon?.let {
                    {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp),
                            tint = MiuixTheme.colorScheme.onBackground,
                        )
                    }
                },
                checked = checked,
                enabled = enabled,
                onCheckedChange = { next ->
                    if (hapticScene != null) {
                        AppHaptics.perform(context, hapticScene)
                    }
                    onCheckedChange(next)
                },
            )
        }
    }
}
