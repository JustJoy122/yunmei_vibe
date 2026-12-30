/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 「可点击的跳转行」统一中间件。
 *
 * 与 [AppSettingItem] 的分工：那个管「带开关的行」，这个管「点了要跳走的行」。
 * 三种模式各用各的原生实现：
 * - Material：`SegmentedListItem`（分段卡片行 + 右侧箭头由本层统一给）；
 * - COUI：`ArrowPreference`（原生 preference 行，自带箭头、按下态与触感）；
 * - Miuix：`ArrowPreference`（preference 行，自带右箭头）。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.preference.ArrowPreference as CouiArrowPreference
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 可点击的设置行：图标 + 标题 + 说明 + 右箭头。
 *
 * 触感：三种原生组件都自带点击反馈，因此本层不播任何 AppHaptics。
 *
 * @param trailing 仅 Itos 分支使用的行尾槽。默认仍是 `ItosIcons.Next` 右箭头（旧调用行为不变）；
 *   传 `null` 去掉行尾（没有进入语义的行），或传自定义内容（例如发送日志行传 `ItosIcons.Popup`）。
 *   suqi8 COUI / Miuix / Material 分支各自使用原生箭头，忽略该参数。
 */
@Composable
fun AppSettingRow(
    modifier: Modifier = Modifier,
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = {
        KitIcon(
            // 官方设置行尾箭头为 CouiIcons.Filled.Next（DemoPreferenceRows.kt:150），经 ItosIcons 统一入口。
            imageVector = ItosIcons.Next,
            contentDescription = null,
            tint = if (enabled) ItosTheme.colorScheme.labelSecondary else ItosTheme.colorScheme.disabledContent,
        )
    },
) {
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        val edges = LocalItosListEdges.current
        val iconScale = LocalItosListIconScale.current
        val titleColor = if (enabled) ItosTheme.colorScheme.labelPrimary else ItosTheme.colorScheme.disabledContent
        val summaryColor = if (enabled) ItosTheme.colorScheme.labelSecondary else ItosTheme.colorScheme.disabledContent
        KitItem(
            modifier = edges.applyMinHeight(modifier),
            contentPadding = edges.contentPadding,
            title = { KitText(text = title, kind = CouiTextKind.ItemTitle, color = titleColor) },
            summary = summary?.let { { KitText(text = it, kind = CouiTextKind.ItemSummary, color = summaryColor) } },
            icon = icon?.let {
                {
                    // 与 ItosEO CouiListItem 同口径：图标 contentDescription 用行标题；
                    // 图标缩放跟随 ItosEO LocalCouiListIconScale（设置页 0.95f，其余页面 1f）。
                    val content: @Composable () -> Unit = {
                        KitIcon(
                            imageVector = it,
                            contentDescription = title,
                            tint = titleColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    if (iconScale == 1f) content() else Box(Modifier.scale(iconScale)) { content() }
                }
            },
            trailing = {
                // 默认 Next / null 去尾 / 自定义（Popup 等）都由调用方经 trailing 决定。
                trailing?.invoke()
            },
            onClick = onClick,
            enabled = enabled,
        )
        return
    }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedListItem(
            onClick = onClick,
            headlineContent = { Text(text = title) },
            supportingContent = summary?.let { { Text(text = it) } },
            leadingContent = icon?.let { { Icon(imageVector = it, contentDescription = title) } },
            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
        )

        UiMode.Coui -> CouiArrowPreference(
            title = title,
            modifier = modifier,
            summary = summary,
            startAction = icon?.let {
                {
                    CouiIcon(
                        imageVector = it,
                        contentDescription = title,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
            enabled = enabled,
            onClick = onClick,
        )

        else -> ArrowPreference(
            title = title,
            modifier = modifier,
            summary = summary,
            startAction = icon?.let {
                {
                    MiuixIcon(
                        imageVector = it,
                        contentDescription = title,
                        modifier = Modifier.padding(end = 6.dp),
                        tint = colorScheme.onBackground,
                    )
                }
            },
            enabled = enabled,
            onClick = onClick,
        )
    }
}
