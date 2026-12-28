// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.dialog.LoadingDialog as CouiLoadingDialog
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.R

/**
 * 弹窗内容边距：既可直接当 [PaddingValues] 用（`.padding(margin)`），
 * 也把四边拆成 [width] / [height] 供调用方只补横向或纵向。
 */
@Immutable
data class ItosDialogMargin(
    val width: Dp,
    val height: Dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = width
    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = width
    override fun calculateTopPadding(): Dp = height
    override fun calculateBottomPadding(): Dp = height
}

/** Itos 弹窗的视觉参数，与 COUI-Kit 的 DialogDefaults 对齐。 */
object ItosDialogDefaults {
    val insideMargin: ItosDialogMargin = ItosDialogMargin(width = 24.dp, height = 24.dp)
    val shape: Shape = CouiDialogDefaults.shape
    val maxWidth: Dp = CouiDialogDefaults.maxWidth
    val maxHeight: Dp = CouiDialogDefaults.maxHeight
    val horizontalMargin: Dp = CouiDialogDefaults.horizontalMargin
    val bottomMargin: Dp = CouiDialogDefaults.bottomMargin
    val buttonHeight: Dp = CouiDialogDefaults.buttonHeight
}

/**
 * Itos 普通弹窗：直接用 COUI-Kit 的 [CouiDialog]，由它绘制轮廓、材质与按钮条。
 *
 * - 每个 [CouiDialogAction] 占一行；两枚时左取消右确认、横排，与 Kit 默认规范一致。
 * - [customContent] 是 Kit 的 `content` 槽，没有横向内边距，调用方需自行补
 *   `ItosDialogDefaults.insideMargin.width`，与标题/正文左缘对齐。
 * - [show] 透传给 `visible`：关闭后 Kit 保留自己的退场窗口，调用方不要立即移除节点。
 * - API 33+ 使用 Kit 材质；API 31–32 自动回退为 Kit 轮廓与语义色面板。
 */
@Composable
fun ItosAlertDialog(
    show: Boolean,
    title: String? = null,
    summary: String? = null,
    onDismissRequest: (() -> Unit)? = null,
    actions: List<CouiDialogAction>,
    customContent: (@Composable () -> Unit)? = null,
) {
    require(actions.isNotEmpty()) { "ItosAlertDialog needs at least one action" }
    val dark = CouiTheme.isDark
    val material = if (Build.VERSION.SDK_INT >= 33) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    val content: @Composable ColumnScope.() -> Unit = {
        customContent?.invoke()
    }
    val dismiss = { if (show) onDismissRequest?.invoke() }
    when (actions.size) {
        1 -> CouiDialog(
            onDismissRequest = dismiss,
            confirmAction = actions[0],
            dark = dark,
            title = title,
            message = summary,
            material = material,
            visible = show,
            content = content,
        )
        2 -> CouiDialog(
            onDismissRequest = dismiss,
            confirmAction = actions[1],
            dismissAction = actions[0],
            dark = dark,
            title = title,
            message = summary,
            material = material,
            visible = show,
            content = content,
        )
        else -> CouiDialog(
            onDismissRequest = dismiss,
            actionRows = actions.map { listOf(it) },
            dark = dark,
            title = title,
            message = summary,
            material = material,
            visible = show,
            content = content,
        )
    }
}

/** Itos 加载弹窗：使用 COUI-Kit 的 [CouiLoadingDialog]，保留其材质、转场与无障碍语义。 */
@Composable
fun ItosLoadingDialog(
    show: Boolean,
    message: String? = null,
    onDismissRequest: (() -> Unit)? = null,
) {
    val dark = CouiTheme.isDark
    CouiLoadingDialog(
        visible = show,
        message = message ?: stringResource(R.string.processing),
        onDismissRequest = onDismissRequest,
        dark = dark,
        material = if (Build.VERSION.SDK_INT >= 33) {
            CouiDialogDefaults.material(dark)
        } else {
            null
        },
    )
}

/**
 * 列表弹窗的一行。
 *
 * @param textColor 选中态用主题强调色；`Color.Unspecified` 表示未选中（文本取默认主色）。
 */
@Immutable
data class ItosListDialogItem(
    val text: String,
    val summary: String? = null,
    val enabled: Boolean = true,
    val textColor: Color = Color.Unspecified,
)

/**
 * Itos 列表选择弹窗。同样由 COUI-Kit 绘制外壳与材质；点击可用行只回调 [onItemClick]，
 * 是否收起由调用方决定。底部提供关闭按钮，便于不熟悉系统返回手势的用户退出。
 */
@Composable
fun ItosListDialog(
    show: Boolean,
    title: String,
    items: List<ItosListDialogItem>,
    onDismissRequest: () -> Unit,
    onItemClick: (index: Int) -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val dark = CouiTheme.isDark
    val material = if (Build.VERSION.SDK_INT >= 33) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    val closeText = stringResource(R.string.close)
    val dismiss = { if (show) onDismissRequest() }
    CouiDialog(
        onDismissRequest = dismiss,
        confirmAction = CouiDialogAction(
            text = closeText,
            onClick = dismiss,
            enabled = show,
            style = CouiButtonStyle.Secondary,
        ),
        dark = dark,
        title = title.takeIf { it.isNotEmpty() },
        material = material,
        visible = show,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            items.forEachIndexed { index, item ->
                val selected = item.textColor != Color.Unspecified
                val textColor = when {
                    !item.enabled -> scheme.labelTertiary
                    selected -> item.textColor
                    else -> scheme.labelPrimary
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable(enabled = item.enabled) {
                            if (show) onItemClick(index)
                        }
                        .padding(horizontal = ItosDialogDefaults.insideMargin.width, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        ItosText(
                            text = item.text,
                            style = ItosTheme.textStyles.bodyL,
                            color = textColor,
                        )
                        if (item.summary != null) {
                            ItosText(
                                text = item.summary,
                                style = ItosTheme.textStyles.bodyS,
                                color = if (item.enabled) scheme.labelSecondary else scheme.labelTertiary,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    if (selected) {
                        ItosIcon(
                            imageVector = ItosIcons.Ok,
                            contentDescription = null,
                            tint = item.textColor,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(24.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
