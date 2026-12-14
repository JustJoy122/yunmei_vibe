/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 分支的底部动作面板：把 Material 的 `ActionMenuBottomSheet` 换成
 * `OverlayBottomSheet`，从而能吃到页面录制的背景模糊，并跟 COUI 的圆角、
 * 描边、拖拽手柄保持一致。
 */

package com.yunmei.vibe.ui.component.coui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.component.ActionMenuItem
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.overlay.OverlayBottomSheet as CouiOverlayBottomSheet
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner

/**
 * COUI 风格的动作面板。
 *
 * 用 [CouiOverlayBottomSheet] 而不是 `WindowBottomSheet`：前者挂在页面的根 Scaffold 上，
 * 才能采到 `CouiScreenTemplate` 录制的内容层，得到与对话框一致的材质模糊；
 * 后者是独立窗口，采样不到页面内容。
 *
 * @param show 是否展开，`false` 时整个组合不产生内容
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
    if (!show) return
    // 面板挂在页面自己的 Scaffold 上，底栏在外壳 Scaffold 上，不隐藏就会被底栏压住。
    HideCouiBottomBarWhileComposed()
    val colorScheme = COUITheme.colorScheme
    val backdropActive = isCouiBackdropActive()
    CouiOverlayBottomSheet(
        show = true,
        title = title,
        backgroundModifier = Modifier.couiDialogBlur(),
        backgroundColor = if (backdropActive) {
            Color.Transparent
        } else {
            colorScheme.cardBackground
        },
        materialStroke = true,
        // 与 AppConfirmDialog 同理：模糊生效时不再叠 window dim，否则两层半透明会发灰。
        enableWindowDim = !backdropActive,
        showDragHandle = true,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(COUIRoundCorner.M))
                        .clickable { item.onClick() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiIcon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = colorScheme.labelSecondary,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    CouiText(
                        text = item.label,
                        style = COUITheme.textStyles.bodyM,
                        color = colorScheme.labelPrimary,
                    )
                }
            }
        }
    }
}
