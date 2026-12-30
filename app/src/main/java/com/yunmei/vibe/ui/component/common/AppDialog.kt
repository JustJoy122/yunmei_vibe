package com.yunmei.vibe.ui.component.common

import com.yunmei.vibe.ui.component.coui.CouiAlertDialog
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.KitDismissFinishedEffect
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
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
    /** 仅 COUI：OverlayDialog 退场动画播放完毕回调；其它主题忽略。 */
    onDismissFinished: (() -> Unit)? = null,
) {
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        AppConfirmDialogKit(visuals, confirm, dismiss, showDialog, onDismissFinished)
        return
    }
    when (LocalUiMode.current) {
        UiMode.Material -> AppConfirmDialogMaterial(visuals, confirm, dismiss, showDialog)
        UiMode.Coui -> AppConfirmDialogCoui(
            visuals = visuals,
            confirm = confirm,
            dismiss = dismiss,
            showDialog = showDialog,
            onDismissFinished = onDismissFinished,
        )

        else -> AppConfirmDialogMiuix(visuals, confirm, dismiss, showDialog)
    }
}

@Composable
private fun AppConfirmDialogKit(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
    onDismissFinished: (() -> Unit)? = null,
) {
    // Kit 弹窗没有退场完成回调：关闭后等退场窗口过去再补发一次 onDismissFinished，
    // 与 ItosUpdateDialog / SteppedWarningDialog / BackupRestoreSection 共用同一实现。
    KitDismissFinishedEffect(show = showDialog.value, onFinished = onDismissFinished)
    val cancelText = visuals.dismiss ?: stringResource(id = android.R.string.cancel)
    val confirmText = visuals.confirm ?: stringResource(id = android.R.string.ok)
    val onCancel: () -> Unit = {
        if (showDialog.value) {
            dismiss()
            showDialog.value = false
        }
    }
    val onConfirm: () -> Unit = {
        if (showDialog.value) {
            confirm()
            showDialog.value = false
        }
    }
    val content = visuals.content
    // Markdown/HTML 不进纯文本摘要槽，改走 content 槽渲染（与 Material/Miuix 的内容处理对齐）。
    val richText = !content.isNullOrEmpty() && (visuals.isMarkdown || visuals.isHtml)
    ItosAlertDialog(
        show = showDialog.value,
        title = visuals.title,
        summary = if (richText) null else content,
        onDismissRequest = onCancel,
        actions = listOf(
            CouiDialogAction(text = cancelText, onClick = onCancel, enabled = showDialog.value),
            CouiDialogAction(text = confirmText, onClick = onConfirm, enabled = showDialog.value),
        ),
        destructive = visuals.destructive,
        customContent = if (richText) {
            {
                // Kit Dialog 的 content 槽在滚动 Column 内、没有水平内边距：补上正文的左右内边距
                // 与底部间距（CouiDialogDefaults.contentPadding / messageBottom）。
                // 正文复用项目统一的 MarkdownContent 入口；它当前是纯文本实现（见该类 KDoc），
                // 只在 Material/Miuix 弹窗里自己滚动。Kit 的 content 槽已在 verticalScroll 内，
                // 这里关闭内层滚动，让 Kit 外层统一处理长正文，避免双层滚动和无限高度约束。
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CouiDialogDefaults.contentPadding)
                        .padding(bottom = CouiDialogDefaults.messageBottom),
                ) {
                    MarkdownContent(
                        content = content.orEmpty(),
                        isMarkdown = !visuals.isHtml,
                        scrollable = false,
                    )
                }
            }
        } else {
            null
        },
    )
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
 * COUI 的 `OverlayDialog` 的 `summary` 只有纯文本插槽，没有富文本渲染。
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

/**
 * COUI 分支：所有 COUI 确认框统一走 [CouiAlertDialog]（官方 `OverlayDialog` 的包装，
 * 统一了材质模糊、底色、描边、圆角、边距与 window dim），按钮条统一用官方 `DialogButtonBar`。
 *
 * 与 Material/Miuix 分支的差异：Markdown/HTML 内容不做富文本渲染，只按纯文本展示。
 * 破坏性操作的确认按钮走 `neutral`（COUI 把 `neutral` 画成 error 色文字）。
 */
@Composable
private fun AppConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
    onDismissFinished: (() -> Unit)? = null,
) {
    val cancelText = visuals.dismiss ?: stringResource(id = android.R.string.cancel)
    val confirmText = visuals.confirm ?: stringResource(id = android.R.string.ok)
    val onCancel: () -> Unit = {
        // 退场动画期间按钮/蒙层仍可点：已收起后一律忽略，避免重复回调或重复发结果。
        if (showDialog.value) {
            dismiss()
            showDialog.value = false
        }
    }
    val onConfirm: () -> Unit = {
        if (showDialog.value) {
            confirm()
            showDialog.value = false
        }
    }
    CouiAlertDialog(
        show = showDialog.value,
        title = visuals.title,
        summary = plainTextForCoui(visuals.content, visuals.isMarkdown, visuals.isHtml),
        onDismissRequest = onCancel,
        onDismissFinished = onDismissFinished,
    ) {
        // 官方弹窗按钮条：胶囊按钮、副按钮与主按钮左右并排（放不下自动纵向堆叠），
        // 破坏性操作走 neutral（COUI 把它画成错误色），普通确认走 positive 并标记 recommended。
        DialogButtonBar(
            negative = DialogButtonBarAction(text = cancelText, enabled = showDialog.value, onClick = onCancel),
            positive = if (visuals.destructive) {
                null
            } else {
                DialogButtonBarAction(
                    text = confirmText,
                    enabled = showDialog.value,
                    recommended = true,
                    onClick = onConfirm,
                )
            },
            neutral = if (visuals.destructive) {
                DialogButtonBarAction(text = confirmText, enabled = showDialog.value, onClick = onConfirm)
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
