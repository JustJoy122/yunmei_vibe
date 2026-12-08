package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.preference.WindowDropdownPreference as CouiWindowDropdownPreference
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 下拉选择的统一中间件。
 *
 * - Material 走 [SegmentedDropdownItem]（分段卡片里的行，展开时用 popup 菜单）；
 * - Miuix 走 [OverlayDropdownPreference]（preference 行，展开时用 overlay 面板）；
 * - COUI 走 `coui-preference` 的 `WindowDropdownPreference`（弹窗式，`showValue = true`
 *   会把当前取值显示在行的右侧——裸 `WindowDropdownMenu` 不显示取值，所以不用它）。
 *
 * 触感：Material 由 `SegmentedDropdownItem` 自己播；COUI 与 Miuix 在这里补一次 TAP。
 * 调用方**不要**再自己播，否则会震两下。
 *
 * 不提供 `modifier`：Material 的 `SegmentedDropdownItem` 没有这个参数（它是分段列表里的一行，
 * 尺寸由所在 `SegmentedColumn` 决定），暴露一个只在其它两档生效的参数会制造不一致。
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

        UiMode.Coui -> {
            val context = LocalContext.current
            CouiWindowDropdownPreference(
                items = items,
                selectedIndex = selectedIndex,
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
                showValue = true,
                onSelectedIndexChange = { index ->
                    AppHaptics.perform(context, HapticType.TAP)
                    onItemSelected(index)
                },
            )
        }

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
