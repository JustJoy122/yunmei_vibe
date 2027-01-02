/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 使用该模式原生的下拉选择行。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as KitMenu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference as CouiOverlayDropdownPreference
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 下拉选择的统一中间件。
 * - Material 走 [SegmentedDropdownItem]（分段卡片里的行，展开时用 popup 菜单）；
 * - COUI 走 COUI 原生 `OverlayDropdownPreference`（overlay 面板 + 模糊，行尾显示当前取值）；
 * - Miuix 走 [OverlayDropdownPreference]（preference 行，展开时用 overlay 面板）。
 *
 * 触感：Material 由 `SegmentedDropdownItem` 自己播；COUI 由 `OverlayDropdownPreference` 自己播；
 * Miuix 侧在这里补一次 TAP。调用方**不要**再自己播，否则会震两下。
 */
@Composable
fun AppDropdown(
    modifier: Modifier = Modifier,
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
) {
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        val haptic = LocalHapticFeedback.current
        var expanded by remember { mutableStateOf(false) }
        val hasItems = items.isNotEmpty()
        val safeIndex = if (hasItems) selectedIndex.coerceIn(0, items.lastIndex) else -1
        val anchor = rememberCouiMenuAnchor()
        val edges = LocalItosListEdges.current
        val iconScale = LocalItosListIconScale.current
        val scheme = ItosTheme.colorScheme
        val titleColor = if (enabled) scheme.labelPrimary else scheme.disabledContent
        val summaryColor = if (enabled) scheme.labelSecondary else scheme.disabledContent
        // Kit `Item` 的 onClick 路径会自建 interactionSource 且无法传 hoverLocked，这里按
        // Kit Demo `DemoPopupPreference` 的写法自己持有：同一 source 交 couiButtonFeedback(list=true, hoverLocked=expanded)
        // 与唯一 clickable，KitItem 传 onClick=null 不再重复安装点击/反馈。
        val interactionSource = remember { MutableInteractionSource() }
        Box(modifier = modifier) {
            KitItem(
                modifier = edges.applyMinHeight(Modifier)
                    .couiMenuAnchor(anchor)
                    .couiButtonFeedback(
                        interactionSource = interactionSource,
                        enabled = enabled,
                        list = true,
                        // ItosEO SegmentedDropdownItem：菜单展开期间锁住行悬停蒙层（hoverLocked=expanded）。
                        hoverLocked = expanded,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        if (hasItems) anchor.open { expanded = true }
                    },
                contentPadding = edges.contentPadding,
                title = { KitText(text = title, kind = CouiTextKind.ItemTitle, color = titleColor) },
                summary = summary?.let {
                    { KitText(text = it, kind = CouiTextKind.ItemSummary, color = summaryColor) }
                },
                icon = icon?.let {
                    {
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
                    Row(
                        // ItosEO SegmentedDropdownItem：行尾取值区占行宽 42%，取值右对齐并占满剩余宽度，
                        // 尾箭头固定在行尾（此前 Row 无宽度约束，取值不会右对齐/省略）。
                        modifier = Modifier.fillMaxWidth(0.42f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KitText(
                            text = items.getOrNull(safeIndex).orEmpty(),
                            kind = CouiTextKind.ItemValue,
                            color = summaryColor,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        KitIcon(
                            // 官方下拉尾箭头为 CouiIcons.Filled.Popup（coui_pop_up_next 同源），经 ItosIcons 统一入口。
                            imageVector = ItosIcons.Popup,
                            contentDescription = null,
                            modifier = Modifier.padding(start = 4.dp),
                            tint = summaryColor,
                        )
                    }
                },
                onClick = null,
                enabled = enabled,
            )
            KitMenu(
                // ItosEO SegmentedDropdownItem：菜单最小宽度 192dp（Kit Menu 自身 min 更小）。
                modifier = Modifier.widthIn(min = 192.dp),
                expanded = expanded,
                onDismissRequest = { expanded = false },
                items = items.mapIndexed { index, text ->
                    CouiMenuItem(value = index, text = text, selected = index == safeIndex)
                },
                onItemClick = { item ->
                    if (item.value in items.indices) {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onItemSelected(item.value)
                    }
                    expanded = false
                },
                showSelectionCheckmark = true,
                anchor = anchor,
            )
        }
        return
    }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedDropdownItem(
            icon = icon,
            title = title,
            summary = summary,
            items = items,
            enabled = enabled,
            selectedIndex = selectedIndex,
            onItemSelected = onItemSelected,
        )

        // COUI 的 OverlayDropdownPreference 需要页面处在 COUI 的 Scaffold 之下
        // （B2 的 CouiScreenTemplate 已保证），模糊与弹层定位都由根 Scaffold 提供。
        UiMode.Coui -> CouiOverlayDropdownPreference(
            items = items,
            selectedIndex = selectedIndex,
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
            showValue = true,
            onSelectedIndexChange = { index -> onItemSelected(index) },
        )

        else -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            OverlayDropdownPreference(
                title = title,
                modifier = modifier,
                summary = summary,
                startAction = icon?.let {
                    {
                        Icon(
                            imageVector = it,
                            contentDescription = title,
                            modifier = Modifier.padding(end = 6.dp),
                            tint = colorScheme.onBackground,
                        )
                    }
                },
                items = items,
                enabled = enabled,
                selectedIndex = selectedIndex,
                onSelectedIndexChange = { index ->
                    AppHaptics.perform(context, HapticType.TAP)
                    onItemSelected(index)
                },
            )
        }
    }
}
