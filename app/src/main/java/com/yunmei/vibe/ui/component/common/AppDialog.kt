package com.yunmei.vibe.ui.component.common

import com.yunmei.vibe.ui.component.coui.couiDialogBlur
import com.yunmei.vibe.ui.component.coui.isCouiBackdropActive
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.overlay.OverlayDialog as CouiOverlayDialog
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.dialog.ConfirmDialogVisuals
import com.yunmei.vibe.ui.component.markdown.MarkdownContent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge
import com.yunmei.vibe.ui.component.coui.HideCouiBottomBarWhileComposed
import com.yunmei.vibe.ui.component.coui.LocalCouiDialogHostAvailable

/**
 * 确认对话框（替代直接使用 AlertDialog / WindowDialog）。
 *
 * 调用方只传内容与两个回调，容器差异封装在内部：
 * - Material：`AlertDialog` + 两个 `TextButton`（默认 OK / Cancel 文案取自系统资源）；
 * - Miuix：`WindowDialog` + 底部等宽两个 `TextButton`（主按钮用 primary 配色），
 *   并通过 `LocalDismissState` 触发窗口句柄的收起动画。
 *
 * [showDialog] 仍然由调用方持有，保持与既有 `ConfirmDialogHandle` 状态机一致；
 * 两条分支都在点击后把 `showDialog.value` 置为 false。
 */
@Composable
fun AppConfirmDialog(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> AppConfirmDialogMaterial(visuals, confirm, dismiss, showDialog)
        UiMode.Coui -> AppConfirmDialogCoui(
            visuals = visuals,
            confirm = confirm,
            dismiss = dismiss,
            showDialog = showDialog,
        )

        else -> AppConfirmDialogMiuix(visuals, confirm, dismiss, showDialog)
    }
}

@Composable
private fun AppConfirmDialogMaterial(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    if (!showDialog.value) return
    AlertDialog(
        onDismissRequest = {
            dismiss()
            showDialog.value = false
        },
        title = { MaterialText(visuals.title) },
        text = {
            WindowNavigationEventBridge()
            visuals.content?.let { content ->
                when {
                    visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)
                    visuals.isHtml -> MarkdownContent(content = content, isMarkdown = false)
                    else -> MaterialText(text = content)
                }
            }
        },
        confirmButton = {
            val confirmColor = if (visuals.destructive) {
                MaterialTheme.colorScheme.error
            } else {
                Color.Unspecified
            }
            MaterialTextButton(
                onClick = {
                    confirm()
                    showDialog.value = false
                }
            ) {
                MaterialText(
                    text = visuals.confirm ?: stringResource(id = android.R.string.ok),
                    color = confirmColor,
                )
            }
        },
        dismissButton = {
            MaterialTextButton(
                onClick = {
                    dismiss()
                    showDialog.value = false
                }
            ) {
                MaterialText(visuals.dismiss ?: stringResource(id = android.R.string.cancel))
            }
        }
    )
}

/**
 * COUI 分支：使用 COUI 的 `WindowDialog`，按钮用 COUI 的 `TextButton`。
 *
 * 与 Material/Miuix 分支的差异（暂时接受）：
 * - Markdown/HTML 内容不做富文本渲染，只按纯文本展示；
 * - 破坏性操作用 `visuals.destructive` 控制主按钮颜色，COUI 的
 *   `textButtonColors()` 目前没有暴露 error 档，故仅做提示文案层面的区分。
 */
/**
 * COUI 的 `WindowDialog` 的 `summary` 只有纯文本插槽，没有富文本渲染。
 *
 * 这里做一次极简的标记剥离：保留全部文字内容，只去掉标题井号、加粗/斜体星号、
 * 行内代码反引号、链接的方括号与圆括号，以及 HTML 标签。提示依然可读，
 * 只是没有加粗、没有链接样式。真正的富文本仍由 Material/Miuix 分支渲染。
 */
private fun plainTextForCoui(source: String?, isMarkdown: Boolean, isHtml: Boolean): String? {
    if (source.isNullOrBlank()) return source
    val withoutTags = if (isHtml) source.replace(Regex("<[^>]+>"), "") else source
    if (!isMarkdown) return withoutTags
    return withoutTags
        .replace(Regex("```[\\s\\S]*?```"), "")
        .replace(Regex("`([^`]*)`"), "$1")
        .replace(Regex("\\*\\*([^*]*)\\*\\*"), "$1")
        .replace(Regex("__([^_]*)__"), "$1")
        .replace(Regex("\\*([^*\\n]+)\\*"), "$1")
        .replace(Regex("_([^_\\n]+)_"), "$1")
        .replace(Regex("!?\\[([^\\]]*)]\\(([^)]*)\\)"), "$1（$2）")
        .replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
        .replace(Regex("(?m)^\\s{0,3}[-*+]\\s+"), "· ")
        .replace(Regex("(?m)^\\s{0,3}\\d+\\.\\s+"), "· ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
}

@Composable
private fun AppConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    // COUI 的 OverlayDialog 挂在页面 Scaffold 的弹层列表里；组合在模板之外（例如共享页面
    // 里与 `when` 平级调用的 `rememberConfirmDialog`）时找不到宿主，弹窗根本不会渲染，表现
    // 为「点了没反应」。这种情况回退到平台 AlertDialog，保证确认框照样能弹出来。
    if (!LocalCouiDialogHostAvailable.current) {
        AppConfirmDialogMaterial(visuals, confirm, dismiss, showDialog)
        return
    }
    // 弹窗打开期间让底栏让位：COUI 的 OverlayDialog 挂在页面 Scaffold 上，
    // 外壳的底栏画在它之上，不隐藏就会压住弹窗底部的按钮。
    if (showDialog.value) HideCouiBottomBarWhileComposed()
    // OverlayDialog 挂在根 Scaffold 的弹层里，才能吃到页面录制的背景模糊；
    // WindowDialog 是独立窗口，采样不到页面内容。
    val backdropActive = isCouiBackdropActive()
    val cancelText = visuals.dismiss ?: stringResource(id = android.R.string.cancel)
    val confirmText = visuals.confirm ?: stringResource(id = android.R.string.ok)
    val onCancel: () -> Unit = {
        dismiss()
        showDialog.value = false
    }
    val onConfirm: () -> Unit = {
        confirm()
        showDialog.value = false
    }
    CouiOverlayDialog(
        show = showDialog.value,
        backgroundModifier = Modifier.couiDialogBlur(),
        backgroundColor = if (backdropActive) {
            Color.Transparent
        } else {
            COUITheme.colorScheme.backgroundWithCard
        },
        materialStroke = true,
        // 模糊已经充当遮罩：再叠一层 COUI 的 window dim，两层半透明相加就会发灰发脏。
        // 没有模糊（低版本 / 无 backdrop）时仍保留原生 dim，保证弹窗与背景可区分。
        enableWindowDim = !backdropActive,
        title = visuals.title,
        summary = plainTextForCoui(visuals.content, visuals.isMarkdown, visuals.isHtml),
        onDismissRequest = onCancel,
    ) {
        // 官方弹窗按钮条：胶囊按钮、副按钮与主按钮左右并排（放不下自动纵向堆叠），
        // 破坏性操作走 neutral（COUI 把它画成错误色），普通确认走 positive 并标记 recommended。
        DialogButtonBar(
            negative = DialogButtonBarAction(text = cancelText, onClick = onCancel),
            positive = if (visuals.destructive) {
                null
            } else {
                DialogButtonBarAction(
                    text = confirmText,
                    recommended = true,
                    onClick = onConfirm,
                )
            },
            neutral = if (visuals.destructive) {
                DialogButtonBarAction(text = confirmText, onClick = onConfirm)
            } else {
                null
            },
        )
    }
}

@Composable
private fun AppConfirmDialogMiuix(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    WindowDialog(
        show = showDialog.value,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
        title = visuals.title,
        onDismissRequest = {
            dismiss()
            showDialog.value = false
        },
        content = {
            Layout(
                content = {
                    val dismissState = LocalDismissState.current
                    visuals.content?.let { content ->
                        when {
                            visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)
                            visuals.isHtml -> MarkdownContent(content = content, isMarkdown = false)
                            else -> MiuixText(text = content)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        MiuixTextButton(
                            text = visuals.dismiss ?: stringResource(id = android.R.string.cancel),
                            onClick = {
                                dismiss()
                                dismissState?.invoke()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(20.dp))
                        MiuixTextButton(
                            text = visuals.confirm ?: stringResource(id = android.R.string.ok),
                            onClick = {
                                confirm()
                                dismissState?.invoke()
                            },
                            modifier = Modifier.weight(1f),
                            colors = if (visuals.destructive) {
                                ButtonDefaults.textButtonColors(
                                    color = colorScheme.error,
                                    textColor = colorScheme.onError,
                                )
                            } else {
                                ButtonDefaults.textButtonColorsPrimary()
                            }
                        )
                    }
                }
            ) { measurables, constraints ->
                if (measurables.size != 2) {
                    val button = measurables[0].measure(constraints)
                    layout(constraints.maxWidth, button.height) {
                        button.place(0, 0)
                    }
                } else {
                    val button = measurables[1].measure(constraints)
                    val lazyList = measurables[0].measure(constraints.copy(maxHeight = constraints.maxHeight - button.height))
                    layout(constraints.maxWidth, lazyList.height + button.height) {
                        lazyList.place(0, 0)
                        button.place(0, lazyList.height)
                    }
                }
            }
        }
    )
}
