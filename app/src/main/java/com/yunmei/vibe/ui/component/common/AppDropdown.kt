/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 使用该模式原生的下拉选择行。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.LocalCouiLibrary
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as KitMenu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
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
    if (LocalUiMode.current == UiMode.Coui && LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        var expanded by remember { mutableStateOf(false) }
        val anchor = rememberCouiMenuAnchor()
        androidx.compose.foundation.layout.Box(modifier = modifier) {
            androidx.compose.foundation.layout.Box(modifier = Modifier.couiMenuAnchor(anchor)) {
                KitItem(
                    title = { KitText(text = title, kind = CouiTextKind.ItemTitle) },
                    summary = summary?.let { { KitText(text = it, kind = CouiTextKind.ItemSummary) } },
                    icon = icon?.let {
                        {
                            KitIcon(
                                imageVector = it,
                                contentDescription = title,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    },
                    trailing = {
                        androidx.compose.foundation.layout.Row {
                            KitText(
                                text = items.getOrElse(selectedIndex) { "" },
                                kind = CouiTextKind.ItemValue,
                                color = com.itos.coui.theme.CouiTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 16.dp),
                            )
                            KitIcon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = com.itos.coui.theme.CouiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = { if (enabled) anchor.open { expanded = true } },
                    enabled = enabled,
                )
            }
            KitMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                items = items.mapIndexed { index, text ->
                    CouiMenuItem(value = index, text = text, selected = index == selectedIndex)
                },
                onItemClick = { item ->
                    expanded = false
                    onItemSelected(item.value)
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
