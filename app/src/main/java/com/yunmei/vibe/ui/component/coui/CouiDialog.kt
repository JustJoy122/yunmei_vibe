/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 弹窗/面板的统一外观中间件。
 *
 * 对齐官方 Demo（`example/.../utils/PanelBlur.kt` 的 `panelBlur` 与
 * `demo/dialogs/DialogDemo.kt` / `BottomSheetDemo.kt`）：
 * - 能采样页面背景时：`backgroundModifier` 挂 COUI 材质模糊、底色透明、`materialStroke = true`；
 * - 不能采样时：不挂模糊、底色退回 COUI 的默认不透明底色（dialog = surface，bottomSheet = surface）、
 *   `materialStroke = false`。
 * 所有弹窗只通过这里的 `CouiAlertDialog` / `CouiInputDialog` 与 `CouiActionSheet` 组合，
 * 不在调用点各自拼 blur/底色/描边参数。
 */

package com.yunmei.vibe.ui.component.coui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.layout.BottomSheetDefaults
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.layout.ListDialogItem
import io.github.suqi8.coui.kmp.overlay.OverlayListDialog as CouiOverlayListDialog
import io.github.suqi8.coui.kmp.overlay.OverlayDialog as CouiOverlayDialog
import io.github.suqi8.coui.kmp.overlay.OverlayInputDialog as CouiOverlayInputDialog

/**
 * COUI 弹窗/面板的材质三件套：背景模糊、底色、材质描边。
 * 三者必须成组切换（与官方 `PanelBlur` 一致），不能单独改其中一项。
 */
@Immutable
data class CouiPanelMaterial(
    val backgroundModifier: Modifier,
    val backgroundColor: Color,
    val materialStroke: Boolean,
)

/** 对话框材质：模糊可用走 `DIALOG` 档，否则退回 COUI 默认的 `DialogDefaults.backgroundColor()`。 */
@Composable
fun rememberCouiDialogPanel(): CouiPanelMaterial {
    val backdropActive = isCouiBackdropActive()
    return CouiPanelMaterial(
        backgroundModifier = if (backdropActive) Modifier.couiDialogBlur() else Modifier,
        backgroundColor = if (backdropActive) Color.Transparent else DialogDefaults.backgroundColor(),
        materialStroke = backdropActive,
    )
}

/** 底部面板材质：模糊可用走 `BOTTOM_SHEET` 档，否则退回 `BottomSheetDefaults.backgroundColor()`。 */
@Composable
fun rememberCouiSheetPanel(): CouiPanelMaterial {
    val backdropActive = isCouiBackdropActive()
    return CouiPanelMaterial(
        backgroundModifier = if (backdropActive) Modifier.couiBottomSheetBlur() else Modifier,
        backgroundColor = if (backdropActive) Color.Transparent else BottomSheetDefaults.backgroundColor(),
        materialStroke = backdropActive,
    )
}

/**
 * 统一的 COUI Overlay 对话框：套用 [rememberCouiDialogPanel] 的材质、按官方 Demo 保持
 * `enableWindowDim = true`（默认值），并在显示期间让外壳底栏让位。
 *
 * 标题 / 正文样式、圆角、最大宽度、内外边距全部沿用 COUI 的 `OverlayDialog` 默认值，
 * 调用点不再自行覆写。按钮条使用官方 `DialogButtonBar`，不要再手写按钮 `Row`。
 */
@Composable
fun CouiAlertDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    customContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (show) HideCouiBottomBarWhileComposed()
    val panel = rememberCouiDialogPanel()
    CouiOverlayDialog(
        show = show,
        modifier = modifier,
        backgroundModifier = panel.backgroundModifier,
        title = title,
        summary = summary,
        backgroundColor = panel.backgroundColor,
        // 退场动画期间 show 已为 false，但弹层仍可接收点击/返回：门控后不再向上转发。
        onDismissRequest = onDismissRequest?.let { request -> { if (show) request() } },
        onDismissFinished = onDismissFinished,
        materialStroke = panel.materialStroke,
        customContent = customContent,
        content = content,
    )
}

/**
 * 统一的 COUI Overlay 输入对话框：与 [CouiAlertDialog] 共用材质，并沿用官方
 * `OverlayInputDialog` 的输入框、密码可见性切换与按钮条。
 */
@Composable
fun CouiInputDialog(
    show: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    label: String = "",
    showPasswordToggle: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    negative: DialogButtonBarAction? = null,
    positive: DialogButtonBarAction? = null,
    neutral: DialogButtonBarAction? = null,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
) {
    if (show) HideCouiBottomBarWhileComposed()
    val panel = rememberCouiDialogPanel()
    CouiOverlayInputDialog(
        show = show,
        value = value,
        onValueChange = { newValue -> if (show) onValueChange(newValue) },
        modifier = modifier,
        backgroundModifier = panel.backgroundModifier,
        title = title,
        summary = summary,
        label = label,
        showPasswordToggle = showPasswordToggle,
        keyboardOptions = keyboardOptions,
        negative = negative.gatedByShow(show),
        positive = positive.gatedByShow(show),
        neutral = neutral.gatedByShow(show),
        backgroundColor = panel.backgroundColor,
        onDismissRequest = onDismissRequest?.let { request -> { if (show) request() } },
        onDismissFinished = onDismissFinished,
        materialStroke = panel.materialStroke,
    )
}

/**
 * 统一的 COUI 列表选择/操作对话框：走 [rememberCouiDialogPanel] 的材质（模糊、底色、描边成组切换），
 * 标题、边距、圆角与 window dim 沿用官方 OverlayListDialog 默认值。
 * 列表项使用官方 ListDialogItem，不再手写行与勾选图标。
 */
@Composable
fun CouiListDialog(
    show: Boolean,
    items: List<ListDialogItem>,
    onItemClick: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    negative: DialogButtonBarAction? = null,
    positive: DialogButtonBarAction? = null,
    neutral: DialogButtonBarAction? = null,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
) {
    if (show) HideCouiBottomBarWhileComposed()
    val panel = rememberCouiDialogPanel()
    CouiOverlayListDialog(
        show = show,
        items = items,
        onItemClick = { index -> if (show) onItemClick(index) },
        modifier = modifier,
        backgroundModifier = panel.backgroundModifier,
        title = title,
        summary = summary,
        negative = negative.gatedByShow(show),
        positive = positive.gatedByShow(show),
        neutral = neutral.gatedByShow(show),
        backgroundColor = panel.backgroundColor,
        onDismissRequest = onDismissRequest?.let { request -> { if (show) request() } },
        onDismissFinished = onDismissFinished,
        materialStroke = panel.materialStroke,
    )
}

/**
 * 退场期间的按钮门控：show=false 后一律禁用并拦截点击回调。
 * 官方 `DialogButtonBar` 直接把 [DialogButtonBarAction.enabled] 交给 `CouiButton`，
 * 但按钮/蒙层在退场动画里仍有可点窗口，所以这里同时兜底包装 `onClick`。
 */
private fun DialogButtonBarAction?.gatedByShow(show: Boolean): DialogButtonBarAction? = this?.let { action ->
    action.copy(
        enabled = action.enabled && show,
        onClick = { if (show) action.onClick() },
    )
}
