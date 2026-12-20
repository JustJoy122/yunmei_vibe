/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 分支的底部动作面板：把 Material 的 `ActionMenuBottomSheet` 换成
 * `OverlayBottomSheet`，从而能吃到页面录制的背景模糊，并跟 COUI 的圆角、
 * 描边、拖拽手柄保持一致。
 */

package com.yunmei.vibe.ui.component.coui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.LocalCouiLibrary
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.sheet.BottomSheet as KitBottomSheet
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.overlay.OverlayBottomSheet as CouiOverlayBottomSheet
import io.github.suqi8.coui.kmp.preference.ArrowPreference as CouiArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

/**
 * COUI 风格的动作面板。
 *
 * 用 [CouiOverlayBottomSheet] 而不是 `WindowBottomSheet`：前者挂在页面的根 Scaffold 上，
 * 才能采到 `CouiScreenTemplate` 录制的内容层，得到与对话框一致的材质模糊；
 * 后者是独立窗口，采样不到页面内容。
 *
 * 内容结构照抄官方 `demo/dialogs/BottomSheetDemo.kt`：面板本身不加内边距，
 * 内容用 `LazyColumn` + `contentPadding(horizontal = 16.dp)`，动作放进一张
 * `secondaryContainer` 卡片，行用 `ArrowPreference`，分割线由 `CardListGroup` 负责。
 *
 * @param show 是否展开；`false` 时由 COUI 的 `OverlayBottomSheet` 自己走退场动画，
 *   所以本组件可以常驻挂载，不能在这里提前 return；退场期间条目点击与
 *   `onDismiss` 都会被门控，只有 `show = true` 时才会上报
 * @param items 条目（图标 + 文案 + 点击），与 Material/Miuix 共用同一模型
 * @param onDismiss 关闭回调
 * @param title 面板标题，`null` 时由 COUI 只画拖拽手柄
 */
@Composable
fun CouiActionSheet(
    show: Boolean,
    items: List<ActionMenuItem>,
    onDismiss: () -> Unit,
    title: String? = null,
) {
    if (LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        CouiActionSheetKit(show = show, items = items, onDismiss = onDismiss, title = title)
        return
    }
    // 面板挂在页面自己的 Scaffold 上，底栏在外壳 Scaffold 上，不隐藏就会被底栏压住。
    // 只有真正显示时才让底栏让位：常驻挂载后 show=false 时不能一直把底栏藏住。
    if (show) HideCouiBottomBarWhileComposed()
    // 退场动画期间面板节点仍组合、仍可能收到触摸：通过 State 读最新的 show，
    // 避免旧闭包在 show=false 时再次触发条目（重复 launch SAF / 重复分享）或再次 onDismiss。
    val interactive = rememberUpdatedState(show)
    val colorScheme = COUITheme.colorScheme
    val panel = rememberCouiSheetPanel()
    CouiOverlayBottomSheet(
        show = show,
        title = title,
        backgroundModifier = panel.backgroundModifier,
        backgroundColor = panel.backgroundColor,
        materialStroke = panel.materialStroke,
        showDragHandle = true,
        onDismissRequest = { if (interactive.value) onDismiss() },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .scrollEndHaptic()
                .overScrollVertical(),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.padding(bottom = 12.dp),
                    colors = CardDefaults.defaultColors(color = colorScheme.secondaryContainer),
                ) {
                    CardListGroup {
                        items.forEach { item ->
                            item {
                                CouiArrowPreference(
                                    title = item.label,
                                    startAction = {
                                        CouiIcon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = { if (interactive.value) item.onClick() },
                                )
                            }
                        }
                    }
                }
                // 让最后一行避开导航栏与手势条，与官方 Demo 的 SheetBottomSpacer 一致。
                Spacer(
                    modifier = Modifier.windowInsetsBottomHeight(
                        WindowInsets.navigationBars.union(WindowInsets.captionBar),
                    ),
                )
            }
        }
    }
}

/**
 * COUI-Kit 分支：用 Kit 的独立窗口 [KitBottomSheet]（`visible: MutableState<Boolean>`）。
 *
 * - `show` 仍是唯一事实源：本地 `visible` 用 [SideEffect] 同步，外部关闭（`show -> false`）
 *   只改 `visible`，不会把面板从组合里摘掉，Kit 才能播退场动画；
 * - 面板内部请求关闭（返回 / 点外）只回调 `onDismiss`，不直接改 `visible`，
 *   由调用方的 `show` 驱动关闭，与原 suqi8 路径的 gating 语义一致；
 * - 条目点击保持原语义：只回调 `item.onClick()`（各调用点自行把 `show` 置 false），
 *   退场期间用 `rememberUpdatedState(show)` 拦截，避免重复触发。
 */
@Composable
private fun CouiActionSheetKit(
    show: Boolean,
    items: List<ActionMenuItem>,
    onDismiss: () -> Unit,
    title: String?,
) {
    val visible = remember { mutableStateOf(show) }
    SideEffect { visible.value = show }
    val interactive = rememberUpdatedState(show)
    KitBottomSheet(
        visible = visible,
        onDismissRequest = { if (interactive.value) onDismiss() },
        showDragHandle = true,
        titleContent = if (title != null) {
            { KitText(text = title, kind = CouiTextKind.SheetTitle) }
        } else null,
    ) {
        items.forEach { item ->
            KitItem(
                title = { KitText(text = item.label, kind = CouiTextKind.ItemTitle) },
                icon = {
                    KitIcon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = { if (interactive.value) item.onClick() },
            )
        }
    }
}
