package com.yunmei.vibe.ui.component.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.component.coui.CouiAlertDialog
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 多级警告弹窗的统一样式：同一处定义标题 / 正文 / 按钮，两个调用方（开锁页的三级危险确认、
 * 个人中心的注销账号）都走这里，避免两处各写一套导致字号、对齐、动画不一致。
 *
 * 内容以 [step] 为 key 做交叉淡入（180ms，自下 1/4 高度滑入），**窗口本身不重建**：
 * 重建会重新走一遍暗场与位移动画，看着像闪了一下。
 *
 * 标题样式对齐各平台既有惯例——Material 用 `titleLarge` 居中，Miuix 用 `title4` 字号 +
 * Medium 字重居中（与 miuix `WindowDialog` 的标题完全一致）。
 *
 * @param step 当前级数；`<= 0` 表示不显示。
 * @param show 是否显示，默认由 [step] 推导。COUI 的 OverlayDialog 需要常驻挂载才能播完
 *   退场动画，调用方可在把 [step] 归零后仍保留组合、只把这里置为 `false`。
 */
@Composable
fun SteppedWarningDialog(
    step: Int,
    texts: (Int) -> WarningStepText,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    show: Boolean = step > 0,
    /** 仅 COUI：OverlayDialog 退场动画结束回调（调用方等它完成后再执行最终动作）。 */
    onDismissFinished: (() -> Unit)? = null,
) {
    // COUI 走 OverlayDialog，显隐与退场动画由 show 驱动：常驻挂载后 `step <= 0` 也要继续组合。
    // Miuix / Material 保持原来的「step<=0 直接不组合」语义不变。
    if (LocalUiMode.current != UiMode.Coui && step <= 0) return

    when (LocalUiMode.current) {
        UiMode.Miuix -> {
            OverlayDialog(
                show = true,
                title = null,
                onDismissRequest = onDismiss,
                content = {
                    SteppedWarningText(step = step, texts = texts, miuix = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MiuixTextButton(
                            modifier = Modifier.weight(1f),
                            text = dismissText,
                            onClick = onDismiss,
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        MiuixTextButton(
                            modifier = Modifier.weight(1f),
                            text = confirmText,
                            onClick = onConfirm,
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    }
                },
            )
        }

        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            // Itos 引擎：文案缓存与退场期间的禁用语义与 suqi8 分支一致；窗口、材质和按钮条
            // 交给 COUI-Kit 的 Dialog，通过 ItosAlertDialog 统一封装，绝不触碰 suqi8 组件。
            val lastStep = remember { mutableIntStateOf(step.coerceAtLeast(1)) }
            if (step > 0) lastStep.intValue = step
            val displayStep = if (step > 0) step else lastStep.intValue
            val lastConfirmText = remember { mutableStateOf(confirmText) }
            val lastDismissText = remember { mutableStateOf(dismissText) }
            if (step > 0) {
                lastConfirmText.value = confirmText
                lastDismissText.value = dismissText
            }
            val displayConfirmText = if (step > 0) confirmText else lastConfirmText.value
            val displayDismissText = if (step > 0) dismissText else lastDismissText.value
            // COUI-Kit Dialog 没有退场完成回调：show 由 true 变 false 后等它自己的退场窗口
            // （最长 250 ms）再补发一次 onDismissFinished，供「退场后再落盘 / 再注销」的调用方继续。
            var itosWasShown by remember { mutableStateOf(show) }
            LaunchedEffect(show) {
                if (show) {
                    itosWasShown = true
                } else if (itosWasShown) {
                    itosWasShown = false
                    delay(ITOS_DIALOG_EXIT_MS)
                    onDismissFinished?.invoke()
                }
            }
            ItosAlertDialog(
                show = show,
                title = null,
                onDismissRequest = { if (show) onDismiss() },
                actions = listOf(
                    CouiDialogAction(
                        text = displayDismissText,
                        onClick = { if (show) onDismiss() },
                        enabled = show,
                    ),
                    CouiDialogAction(
                        text = displayConfirmText,
                        onClick = { if (show) onConfirm() },
                        enabled = show,
                        style = CouiButtonStyle.Primary,
                    ),
                ),
                customContent = {
                    SteppedWarningTextItos(
                        step = displayStep,
                        texts = texts,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = ItosDialogDefaults.insideMargin.height)
                            .padding(horizontal = ItosDialogDefaults.insideMargin.width)
                            .verticalScroll(rememberScrollState()),
                    )
                },
            )
        } else {
            // 退场期间 step 可能已经归 0：COUI 分支保留最近一次的正式级数，
            // 避免退场的一帧文案突然闪回第一级（Miuix/Material 仍直接用 step）。
            val lastStep = remember { mutableIntStateOf(step.coerceAtLeast(1)) }
            if (step > 0) lastStep.intValue = step
            val displayStep = if (step > 0) step else lastStep.intValue
            // 按钮文案由调用方按 step 计算：step 归 0 后的退场期间保留最后一级的文案，
            // 避免确认/放弃按钮在退场的一帧闪回「继续 / 取消」。
            val lastConfirmText = remember { mutableStateOf(confirmText) }
            val lastDismissText = remember { mutableStateOf(dismissText) }
            if (step > 0) {
                lastConfirmText.value = confirmText
                lastDismissText.value = dismissText
            }
            val displayConfirmText = if (step > 0) confirmText else lastConfirmText.value
            val displayDismissText = if (step > 0) dismissText else lastDismissText.value
            // COUI：统一走 [CouiAlertDialog]（官方 OverlayDialog 封装，统一材质模糊、底色、描边与 window dim），
            // 文本用 COUI 字阶（标题 headlineS、正文 bodyS），强警告级正文走 error 色。
            // 官方规范：customContent 是标题/摘要之后的正文槽（无任何内边距、可伸缩），
            // content 是按钮条槽；因此标题/正文放进 customContent 并自补 insideMargin，
            // 按钮条保持原样由 DialogButtonBar 自己带边距。
            CouiAlertDialog(
                show = show,
                title = null,
                onDismissRequest = { if (show) onDismiss() },
                onDismissFinished = onDismissFinished,
                customContent = {
                    SteppedWarningTextCoui(
                        step = displayStep,
                        texts = texts,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = DialogDefaults.insideMargin.height)
                            .padding(horizontal = DialogDefaults.insideMargin.width)
                            .verticalScroll(rememberScrollState()),
                    )
                },
            ) {
                DialogButtonBar(
                    // 退场期间 show 已为 false：按钮禁用并拦截点击，避免再次推进步进或重复确认。
                    negative = DialogButtonBarAction(
                        text = displayDismissText,
                        enabled = show,
                        onClick = { if (show) onDismiss() },
                    ),
                    positive = DialogButtonBarAction(
                        text = displayConfirmText,
                        enabled = show,
                        recommended = true,
                        onClick = { if (show) onConfirm() },
                    ),
                )
            }
        }

        else -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = null,
                text = {
                    // 独立窗口里的返回事件要桥接给 miuix-nav，否则按返回键关不掉这个弹窗。
                    WindowNavigationEventBridge()
                    SteppedWarningText(step = step, texts = texts, miuix = false)
                },
                confirmButton = {
                    TextButton(onClick = onConfirm) { Text(text = confirmText) }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text(text = dismissText) }
                },
            )
        }
    }
}

/** 标题 + 正文：以 [step] 为 key 交叉淡入，窗口不重建。 */
@Composable
private fun SteppedWarningText(
    step: Int,
    texts: (Int) -> WarningStepText,
    miuix: Boolean,
) {
    AnimatedContent(
        targetState = step,
        transitionSpec = {
            val spec = tween<Float>(durationMillis = STEP_TRANSITION_MS)
            (
                fadeIn(animationSpec = spec) +
                    slideInVertically(animationSpec = tween(durationMillis = STEP_TRANSITION_MS)) { it / 4 }
                ).togetherWith(fadeOut(animationSpec = spec))
        },
        label = "warningStep",
    ) { current ->
        // 关键：文案按 current 取，不能直接用外部传入的“当前级文案”——
        // 否则过渡期间淡出的旧内容会立刻显示新文字。
        val stepText = texts(current)
        val title = stepText.title
        val message = stepText.message
        Column {
            Text(
                text = title,
                style = if (miuix) {
                    MaterialTheme.typography.titleLarge.copy(
                        fontSize = MiuixTheme.textStyles.title4.fontSize,
                        fontWeight = FontWeight.Medium,
                    )
                } else {
                    MaterialTheme.typography.titleLarge
                },
                textAlign = TextAlign.Center,
                color = if (miuix) MiuixTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = if (miuix) {
                    MaterialTheme.typography.bodyMedium.copy(fontSize = MiuixTheme.textStyles.body1.fontSize)
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                textAlign = TextAlign.Center,
                color = when {
                    stepText.isStrong && miuix -> MiuixTheme.colorScheme.error
                    stepText.isStrong -> MaterialTheme.colorScheme.error
                    miuix -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** COUI 版标题 + 正文：标题 headlineS、正文 bodyS，强警告级正文用 error 色。 */
@Composable
private fun SteppedWarningTextCoui(
    step: Int,
    texts: (Int) -> WarningStepText,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = step,
        modifier = modifier,
        transitionSpec = {
            val spec = tween<Float>(durationMillis = STEP_TRANSITION_MS)
            (
                fadeIn(animationSpec = spec) +
                    slideInVertically(animationSpec = tween(durationMillis = STEP_TRANSITION_MS)) { it / 4 }
                ).togetherWith(fadeOut(animationSpec = spec))
        },
        label = "warningStepCoui",
    ) { current ->
        val stepText = texts(current)
        Column {
            CouiText(
                text = stepText.title,
                style = COUITheme.textStyles.headlineS,
                color = COUITheme.colorScheme.labelPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CouiText(
                text = stepText.message,
                style = COUITheme.textStyles.bodyS,
                color = if (stepText.isStrong) {
                    COUITheme.colorScheme.error
                } else {
                    COUITheme.colorScheme.labelSecondary
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
/**
 * 某一级的标题与正文。
 *
 * @param isStrong 正文用错误色（红字）。用于「不可逆 / 数据会丢」这类强警告级。
 */
data class WarningStepText(
    val title: String,
    val message: String,
    val isStrong: Boolean = false,
)

/** 一级 → 下一级的过渡时长。 */
internal const val STEP_TRANSITION_MS = 180

/** COUI-Kit Dialog 的最长退场窗口（毫秒）：之后才补发 onDismissFinished。 */
private const val ITOS_DIALOG_EXIT_MS = 250L

/** Itos 版标题 + 正文：标题 headlineS、正文 bodyS，强警告级正文用 error 色。 */
@Composable
private fun SteppedWarningTextItos(
    step: Int,
    texts: (Int) -> WarningStepText,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = step,
        modifier = modifier,
        transitionSpec = {
            val spec = tween<Float>(durationMillis = STEP_TRANSITION_MS)
            (
                fadeIn(animationSpec = spec) +
                    slideInVertically(animationSpec = tween(durationMillis = STEP_TRANSITION_MS)) { it / 4 }
                ).togetherWith(fadeOut(animationSpec = spec))
        },
        label = "warningStepItos",
    ) { current ->
        val stepText = texts(current)
        Column {
            ItosText(
                text = stepText.title,
                style = ItosTheme.textStyles.headlineS,
                color = ItosTheme.colorScheme.labelPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ItosText(
                text = stepText.message,
                style = ItosTheme.textStyles.bodyS,
                color = if (stepText.isStrong) {
                    ItosTheme.colorScheme.error
                } else {
                    ItosTheme.colorScheme.labelSecondary
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
