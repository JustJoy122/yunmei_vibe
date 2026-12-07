/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 「可点击的跳转行」统一中间件。
 *
 * 与 [AppSettingItem] 的分工：那个管「带开关的行」，这个管「点了要跳走的行」。
 * 三种模式各用各的原生实现：
 * - Material：`SegmentedListItem`（分段卡片行 + 右侧箭头由调用方给，这里统一给）；
 * - Miuix：`ArrowPreference`（preference 行，自带右箭头）；
 * - COUI：自绘 `Row`（COUI 目前没有等价的 preference 行），箭头用 COUI 图标。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 可点击的设置行：图标 + 标题 + 说明 + 右箭头。
 *
 * 触感：Miuix 的 `ArrowPreference` 自带按下反馈，Material 的 `SegmentedListItem`
 * 自带点击反馈，COUI 自绘行需要手动播一次 TAP，因此只有最后一个分支播。
 */
@Composable
fun AppSettingRow(
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedListItem(
            onClick = onClick,
            headlineContent = { Text(text = title) },
            supportingContent = summary?.let { { Text(text = it) } },
            leadingContent = icon?.let { { Icon(imageVector = it, contentDescription = title) } },
            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
        )

        UiMode.Coui -> {
            val context = LocalContext.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled) {
                        AppHaptics.perform(context, HapticType.TAP)
                        onClick()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.let {
                    CouiIcon(
                        imageVector = it,
                        contentDescription = title,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    CouiText(text = title)
                    summary?.let {
                        CouiText(text = it, modifier = Modifier.padding(top = 2.dp), fontSize = 12.sp)
                    }
                }
                CouiIcon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        else -> ArrowPreference(
            title = title,
            summary = summary,
            startAction = icon?.let {
                {
                    MiuixIcon(
                        imageVector = it,
                        contentDescription = title,
                        tint = colorScheme.onBackground,
                    )
                }
            },
            enabled = enabled,
            onClick = onClick,
        )
    }
}
