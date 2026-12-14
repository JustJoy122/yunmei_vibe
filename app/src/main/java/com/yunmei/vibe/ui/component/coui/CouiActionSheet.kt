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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.component.ActionMenuItem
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
        backgroundModifier = if (backdropActive) Modifier.couiDialogBlur() else Modifier,
        backgroundColor = if (backdropActive) {
            Color.Transparent
        } else {
            colorScheme.cardBackground
        },
        materialStroke = backdropActive,
        // 与 AppConfirmDialog 同理：模糊生效时不再叠 window dim，否则两层半透明会发灰。
        enableWindowDim = !backdropActive,
        showDragHandle = true,
        onDismissRequest = onDismiss,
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
                                    onClick = { item.onClick() },
                                )
                            }
                        }
                    }
                }
                // 让最后一行避开导航栏与手势条，与官方 Demo 的 SheetBottomSpacer 一致。
                Spacer(
                    modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars),
                )
            }
        }
    }
}
