package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.shape.CouiShape
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.material.TonalCard
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.isDynamicColor
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/**
 * 双主题提示条的统一入口。
 *
 * 调用方只关心「提示什么、什么级别、是否可点」；容器（Material 的 [TonalCard] 与
 * Miuix 的 Card）、文字样式（`bodyMedium` 与 14sp）、按压反馈（Tilt / Sink）都留在
 * 组件内部，页面侧不再出现 `when (LocalUiMode.current)`。
 *
 * 配色按 [level] 取语义色：Material 直接用 `errorContainer` / `tertiaryContainer`；
 * Miuix 在莫奈开启时同样取主题令牌，未开启时回落到 KernelSU 的固定告警色。
 *
 * @param message 提示正文。
 * @param level 语义级别，默认 [WarningLevel.Error]。
 * @param color 覆盖容器色；为空时按 [level] 取语义色。
 * @param onClick 非空时整卡可点（Material 用 [TonalCard] 的点击重载，Miuix 打开指示）。
 * @param action 行尾的附加内容（如「去设置」按钮）。
 */
@Composable
fun AppWarningCard(
    message: String,
    modifier: Modifier = Modifier,
    level: WarningLevel = WarningLevel.Error,
    color: Color? = null,
    onClick: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    when {
        LocalUiMode.current == UiMode.Material ->
            AppWarningCardMaterial(message, modifier, level, color, onClick, action)
        LocalUiMode.current == UiMode.Coui && LocalCouiEngine.current == CouiEngine.CouiItos ->
            AppWarningCardItos(message, modifier, level, color, onClick, action)
        else -> AppWarningCardMiuix(message, modifier, level, color, onClick, action)
    }
}

/**
 * Itos 引擎：照 ItosEO COUI 的字面实现还原，不自造：
 * - `HomeCoui.kt:294-322` 的局部 `WarningCard`：容器取 `MaterialTheme.colorScheme.errorContainer`
 *   （Error）/ `tertiaryContainer`（Notice），正文 `bodyMedium` + `contentColorFor(containerColor)`，
 *   内边距 horizontal 16dp / vertical 12dp，整卡可点时走 TonalCard 的 onClick 重载。
 * - `component/coui/TonalCard.kt:28-75`：M3 `Card` + `CouiShape(18.dp)`，`CardDefaults.cardColors(containerColor, contentColor)`；
 *   可点重载是 `Card(onClick, interactionSource)`（M3 自带 indication），不再叠 Kit `couiButtonFeedback`。
 * Itos 的 `MaterialTheme.colorScheme` 由 `ItosTheme` 重映射（errorContainer = error 12% 叠在卡片色上、
 * onErrorContainer = error；tertiaryContainer = accentContainer、onTertiaryContainer = onSurface）。
 *
 * 四轮：Itos 分支不再读 `MaterialTheme.colorScheme` / `contentColorFor`，只取 `ItosTheme.colorScheme`
 * 语义色并按上面同一公式推导（error 12% / accent 12% 叠 card、正文 error / onSurface）。`ItosColorScheme`
 * 目前没有 warning 专用容器/内容槽，若后续新增 `warningContainer` / `warningContent` 应替换这里的推导。
 */
@Composable
private fun AppWarningCardItos(
    message: String,
    modifier: Modifier,
    level: WarningLevel,
    color: Color?,
    onClick: (() -> Unit)?,
    action: (@Composable () -> Unit)?,
) {
    val scheme = ItosTheme.colorScheme
    val containerColor = color ?: when (level) {
        // ItosTheme.toItosMaterialScheme: errorContainer = error 12% compositeOver(card)。
        WarningLevel.Error -> scheme.error.copy(alpha = 0.12f).compositeOver(scheme.card)
        // ItosTheme.toItosMaterialScheme: tertiaryContainer = accentContainer = accent 12% compositeOver(card)。
        WarningLevel.Notice -> scheme.primary.copy(alpha = 0.12f).compositeOver(scheme.card)
    }
    // 与 ItosTheme 重映射的 onErrorContainer = error / onTertiaryContainer = onSurface 同值。
    val contentColor = when (level) {
        WarningLevel.Error -> scheme.error
        WarningLevel.Notice -> scheme.onSurface
    }
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )
    val shape = CouiShape(18.dp)
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            action?.invoke()
        }
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            interactionSource = remember { MutableInteractionSource() },
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
        ) {
            content()
        }
    }
}

@Composable
private fun AppWarningCardMaterial(
    message: String,
    modifier: Modifier,
    level: WarningLevel,
    color: Color?,
    onClick: (() -> Unit)?,
    action: (@Composable () -> Unit)?,
) {
    val containerColor = color ?: level.materialContainerColor()
    val contentColor = level.materialContentColor()
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
            )
            action?.invoke()
        }
    }
    if (onClick != null) {
        TonalCard(modifier = modifier, containerColor = containerColor, onClick = onClick) {
            content()
        }
    } else {
        TonalCard(modifier = modifier, containerColor = containerColor) {
            content()
        }
    }
}

@Composable
private fun AppWarningCardMiuix(
    message: String,
    modifier: Modifier,
    level: WarningLevel,
    color: Color?,
    onClick: (() -> Unit)?,
    action: (@Composable () -> Unit)?,
) {
    MiuixCard(
        modifier = modifier,
        insideMargin = PaddingValues(0.dp),
        colors = MiuixCardDefaults.defaultColors(
            color = color ?: level.miuixContainerColor(),
            contentColor = level.miuixContentColor(),
        ),
        pressFeedbackType = if (level == WarningLevel.Notice) PressFeedbackType.Sink else PressFeedbackType.Tilt,
        showIndication = onClick != null,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiuixText(
                text = message,
                color = level.miuixContentColor(),
                fontSize = 14.sp,
            )
            action?.invoke()
        }
    }
}

/**
 * KernelSU 原版 WarningCard（level = Error）的告警容器色。
 * 首页 Banner 的异常分支复用同一取色，保证告警语义一致。
 */
@Composable
internal fun warningCardContainerColor(): Color = WarningLevel.Error.miuixContainerColor()

/** 告警内容色（文字 / 图标）：莫奈开用 onErrorContainer，否则用固定告警红。 */
@Composable
internal fun warningCardContentColor(): Color = WarningLevel.Error.miuixContentColor()

@Composable
private fun WarningLevel.materialContainerColor(): Color = when (this) {
    WarningLevel.Error -> MaterialTheme.colorScheme.errorContainer
    WarningLevel.Notice -> MaterialTheme.colorScheme.tertiaryContainer
}

@Composable
private fun WarningLevel.materialContentColor(): Color = when (this) {
    WarningLevel.Error -> MaterialTheme.colorScheme.onErrorContainer
    WarningLevel.Notice -> MaterialTheme.colorScheme.onTertiaryContainer
}

@Composable
private fun WarningLevel.miuixContainerColor(): Color = when {
    isDynamicColor && this == WarningLevel.Notice -> colorScheme.tertiaryContainer
    isDynamicColor -> colorScheme.errorContainer
    isInDarkTheme() && this == WarningLevel.Notice -> Color(0xFF3E2F1B)
    isInDarkTheme() -> Color(0xFF310808)
    this == WarningLevel.Notice -> Color(0xFFFFF0DB)
    else -> Color(0xFFF8E2E2)
}

@Composable
private fun WarningLevel.miuixContentColor(): Color = when {
    isDynamicColor && this == WarningLevel.Notice -> colorScheme.onTertiaryContainer
    isDynamicColor -> colorScheme.onErrorContainer
    this == WarningLevel.Notice -> Color(0xFFF5A623)
    else -> Color(0xFFF72727)
}
