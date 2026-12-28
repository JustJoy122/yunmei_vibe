package com.yunmei.vibe.ui.component.common

import com.yunmei.vibe.ui.component.coui.CouiAlertDialog
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionColors
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.dialog.Dialog as KitDialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.theme.CouiTheme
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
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
import kotlinx.coroutines.delay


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
    // Kit Dialog 没有退场完成回调；关闭后等它自己的 250 ms 退场窗口过去，再补发一次
    // onDismissFinished，供 ConfirmDialogHandleImpl 与「退场后再执行」的调用方继续。
    // 只在真正关过一次之后才回调，避免首帧误触发。
    var kitDialogWasShown by remember { mutableStateOf(false) }
    LaunchedEffect(showDialog.value) {
        if (showDialog.value) {
            kitDialogWasShown = true
        } else if (kitDialogWasShown) {
            kitDialogWasShown = false
            delay(250)
            onDismissFinished?.invoke()
        }
    }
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
    val dark = CouiTheme.isDark
    // 参考 DialogCoui.kt：材质只在窗口有 backdrop 源且 Kit 判定支持时启用，不再手写 SDK 版本判断。
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    val confirmBase = CouiDialogAction(
        text = confirmText,
        onClick = onConfirm,
        enabled = showDialog.value,
        style = if (visuals.destructive) CouiButtonStyle.Secondary else CouiButtonStyle.Primary,
    )
    val confirmAction = if (visuals.destructive) {
        confirmBase.copy(colors = itosDestructiveActionColors(dark, material != null))
    } else {
        confirmBase
    }
    KitDialog(
        visible = showDialog.value,
        onDismissRequest = onCancel,
        title = visuals.title,
        message = plainTextForCoui(visuals.content, visuals.isMarkdown, visuals.isHtml),
        actionRows = listOf(
            listOf(
                CouiDialogAction(text = cancelText, onClick = onCancel, enabled = showDialog.value),
                confirmAction,
            )
        ),
        placement = CouiDialogPlacement.Center,
        dark = dark,
        material = material,
        backdrop = backdrop,
    )
}

/**
 * 参考 KernelSU-ItosEO `DialogCoui.kt:54-64`：破坏性确认按钮的 Kit 配色。
 * 材质打开且宿主给了 themeTint 时用中性表面色，否则跟随 Kit 的 material 判定。
 */
@Composable
private fun itosDestructiveActionColors(dark: Boolean, material: Boolean): CouiDialogActionColors {
    val colors = CouiDialogDefaults.colors(dark)
    val tint = CouiTheme.materialTintFor(dark)
    val neutral = if (dark) Color(0x1AFFFFFF) else Color(0x14000000)
    val surface = when {
        !material || (tint.isSpecified && tint.alpha > 0f) -> neutral
        dark -> Color(0x33FFFFFF)
        else -> Color(0xA6FFFFFF)
    }
    return CouiDialogActionColors(surface, colors.destructive, neutral, colors.disabledAction)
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
