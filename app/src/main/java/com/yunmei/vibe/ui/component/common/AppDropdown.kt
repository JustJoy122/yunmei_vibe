package com.yunmei.vibe.ui.component.common

import io.github.suqi8.coui.kmp.menu.WindowDropdownMenu as CouiWindowDropdownMenu
import io.github.suqi8.coui.kmp.basic.DropdownEntry as CouiDropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem as CouiDropdownItem
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.yunmei.vibe.ui.LocalUiMode
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 下拉选择的统一中间件。
 *
 * Material 走 [SegmentedDropdownItem]（分段卡片里的行，展开时用 popup 菜单）；
 * Miuix 走 [OverlayDropdownPreference]（preference 行，展开时用 overlay 面板）。
 *
 * 两边的触感由组件内部统一处理：Material 侧由 `SegmentedDropdownItem` 自己在点击时播 TAP，
 * Miuix 侧由这里在选项回调之前补一次 TAP——调用方**不要**再自己播，否则 Miuix 会震两下。
 *
 * 不提供 `modifier`：Material 的 `SegmentedDropdownItem` 没有这个参数（它是分段列表里的一行，
 * 尺寸由所在 `SegmentedColumn` 决定），暴露一个只在 Miuix 生效的参数会制造两边不一致。
 */
@Composable
fun AppDropdown(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
) {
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

        // COUI 的下拉在 coui-preference 模块：WindowDropdownMenu（弹窗式）。
        // DropdownEntry/DropdownItem 是它的数据模型，这里按 items + selectedIndex 映射。
        UiMode.Coui -> CouiWindowDropdownMenu(
            entry = CouiDropdownEntry(
                items = items.mapIndexed { index, label ->
                    CouiDropdownItem(
                        text = label,
                        selected = index == selectedIndex,
                        onClick = { onItemSelected(index) },
                    )
                },
            ),
            title = title,
            summary = summary,
            startAction = icon?.let {
                {
                    CouiIcon(
                        imageVector = it,
                        contentDescription = title,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                }
            },
            enabled = enabled,
        )

        else -> {
            val context = LocalContext.current
            OverlayDropdownPreference(
                title = title,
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

/** miuix 下拉的独立版本，供 Miuix 与 COUI 两个分支复用。 */
@Composable
private fun MiuixDropdownFallback(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    icon: ImageVector?,
    summary: String?,
    enabled: Boolean,
) {
    val context = LocalContext.current
    OverlayDropdownPreference(
        title = title,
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
