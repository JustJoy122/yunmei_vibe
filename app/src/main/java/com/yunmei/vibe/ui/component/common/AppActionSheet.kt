/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 跨主题的「动作面板」中间件：把 Material / Miuix / COUI 三套底部面板收口到一处，
 * 调用方只传 [ActionMenuItem] 列表，不再各自 `when (LocalUiMode.current)` 分派。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.LocalCouiLibrary
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.coui.CouiActionSheet
import com.yunmei.vibe.ui.component.material.ActionMenuBottomSheet
import com.yunmei.vibe.ui.component.miuix.ActionMenuDialog
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.sheet.BottomSheet as KitBottomSheet
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText

/**
 * 统一动作面板：Material 用 [ActionMenuBottomSheet]（ModalBottomSheet），
 * Miuix 用 [ActionMenuDialog]（OverlayDialog），COUI 用 [CouiActionSheet]
 * （OverlayBottomSheet + 材质模糊，对齐官方 Demo）。
 *
 * Material 面板本身不显示标题与摘要；`title` 与 `summary` 只用于 Miuix / COUI。
 *
 * @param show 是否展示（Material 的面板不进组合时不渲染）
 * @param title 面板标题
 * @param items 条目（图标 + 文案 + 点击）
 * @param onDismissRequest 关闭回调
 * @param summary 可选的摘要行（仅 Miuix 使用）
 */
@Composable
fun AppActionSheet(
    show: Boolean,
    title: String,
    items: List<ActionMenuItem>,
    onDismissRequest: () -> Unit,
    summary: String? = null,
) {
    if (LocalUiMode.current == UiMode.Coui && LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        val visible = remember { mutableStateOf(show) }
        SideEffect { visible.value = show }
        KitBottomSheet(
            visible = visible,
            onDismissRequest = onDismissRequest,
            titleContent = if (title.isNotBlank()) {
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
                            modifier = androidx.compose.ui.Modifier.size(24.dp),
                        )
                    },
                    onClick = {
                        visible.value = false
                        item.onClick()
                    },
                )
            }
        }
        return
    }
    when (LocalUiMode.current) {
        UiMode.Miuix -> ActionMenuDialog(
            show = show,
            title = title,
            summary = summary,
            items = items,
            onDismissRequest = onDismissRequest,
        )

        UiMode.Material -> if (show) {
            ActionMenuBottomSheet(
                items = items,
                onDismiss = onDismissRequest,
            )
        }

        UiMode.Coui -> CouiActionSheet(
            show = show,
            title = title,
            items = items,
            onDismiss = onDismissRequest,
        )
    }
}
