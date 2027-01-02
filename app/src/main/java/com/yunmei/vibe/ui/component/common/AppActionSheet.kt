/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 跨主题的「动作面板」中间件：把 Material / Miuix / COUI 三套底部面板收口到一处，
 * 调用方只传 [ActionMenuItem] 列表，不再各自 `when (LocalUiMode.current)` 分派。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.runtime.Composable
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.coui.CouiActionSheet
import com.yunmei.vibe.ui.component.material.ActionMenuBottomSheet
import com.yunmei.vibe.ui.component.miuix.ActionMenuDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosActionSheet

/**
 * 统一动作面板：Material 用 [ActionMenuBottomSheet]（ModalBottomSheet），
 * Miuix 用 [ActionMenuDialog]（OverlayDialog），COUI 用 [CouiActionSheet]
 * （OverlayBottomSheet + 材质模糊，对齐官方 Demo）。
 *
 * Material 面板本身不显示标题与摘要；`title` 与 `summary` 用于 Miuix / COUI / Itos。
 *
 * @param show 是否展示（Material 的面板不进组合时不渲染）
 * @param title 面板标题
 * @param items 条目（图标 + 文案 + 点击）
 * @param onDismissRequest 关闭回调
 * @param summary 可选的摘要行（Miuix 走 ActionMenuDialog，Itos 走 ItosActionSheet；
 *   suqi8 COUI 的原生面板没有摘要槽，沿用原行为忽略）
 */
@Composable
fun AppActionSheet(
    show: Boolean,
    title: String,
    items: List<ActionMenuItem>,
    onDismissRequest: () -> Unit,
    summary: String? = null,
) {
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        // Itos 引擎统一走 ItosActionSheet：Kit BottomSheet + Group/Item/Divider +
        // 官方关闭按钮与 insets，与 ItosEO MultiSelectDialogCoui 的面板结构一致。
        ItosActionSheet(
            show = show,
            items = items,
            onDismiss = onDismissRequest,
            title = title.ifBlank { null },
            summary = summary,
        )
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
