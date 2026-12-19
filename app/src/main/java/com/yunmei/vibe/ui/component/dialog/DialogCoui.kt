/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 分支的加载弹窗：与 Material/Miuix 两版语义一致（阻塞、无取消、无点外关闭），
 * 但渲染走 COUI 的 `OverlayLoadingDialog`——挂在页面/根 Scaffold 的弹层宿主上，
 * 吃同款材质模糊与圆角，不再弹平台的 Material Dialog。
 */

package com.yunmei.vibe.ui.component.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import com.yunmei.vibe.ui.component.coui.HideCouiBottomBarWhileComposed
import com.yunmei.vibe.ui.component.coui.rememberCouiDialogPanel
import io.github.suqi8.coui.kmp.overlay.OverlayLoadingDialog as CouiOverlayLoadingDialog

/**
 * 加载中弹窗（COUI）。
 *
 * 与 Material/Miuix 两版一致：调用方用 `LoadingDialogHandle.show()/hide()` 控制，
 * 弹窗本身不可关闭（`onDismissRequest = null`）。
 */
@Composable
fun LoadingDialogCoui(showDialog: MutableState<Boolean>) {
    val show = showDialog.value
    // 只有真正显示时才让底栏让位：常驻挂载后 show=false 时不能一直把底栏藏住。
    if (show) HideCouiBottomBarWhileComposed()
    val panel = rememberCouiDialogPanel()
    CouiOverlayLoadingDialog(
        show = show,
        backgroundModifier = panel.backgroundModifier,
        backgroundColor = panel.backgroundColor,
        materialStroke = panel.materialStroke,
        // 加载中不可取消：不传 onDismissRequest，用户只能等操作结束。
        onDismissRequest = null,
    )
}
