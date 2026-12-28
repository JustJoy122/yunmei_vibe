// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.painter.Painter
import com.itos.coui.button.Button as KitButton
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.shape.CouiShape
import com.itos.coui.textfield.UnderlinedTextField as KitUnderlinedTextField

/**
 * Itos 适配层的圆角档位。与 [ItosTheme] 同属一层，页面可直接传给 `RoundedCornerShape(...)`。
 */
object ItosRoundCorner {
    val XS: Dp = 8.dp
    val S: Dp = 12.dp
    val M: Dp = 16.dp
    val L: Dp = 20.dp
    val XL: Dp = 24.dp
    val Full: Dp = 999.dp
}

/**
 * 按钮等宿主容器给内部文字/图标规定的内容色。`Color.Unspecified` 表示没有宿主规定，
 * 此时文字/图标回落到主题的 labelPrimary。
 */
internal val LocalItosContentColor = staticCompositionLocalOf { Color.Unspecified }

@Composable
internal fun ProvideItosContentColor(color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalItosContentColor provides color, content = content)
}

// ---------------------------------------------------------------------------
// 文字与图标
// ---------------------------------------------------------------------------

/**
 * Itos 文字。`style` 决定字体层级（字号/字重/行高），`color` 不传时：
 * 在按钮等内容色宿主里继承宿主内容色，否则取主题 labelPrimary。
 */
@Composable
fun ItosText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = ItosTheme.textStyles.bodyM,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    onTextLayout: ((androidx.compose.ui.text.TextLayoutResult) -> Unit)? = null,
) {
    val scheme = ItosTheme.colorScheme
    val resolvedColor = when {
        color != Color.Unspecified -> color
        LocalItosContentColor.current != Color.Unspecified -> LocalItosContentColor.current
        else -> scheme.labelPrimary
    }
    val merged = style.copy(
        color = resolvedColor,
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize else style.fontSize,
        fontWeight = fontWeight ?: style.fontWeight,
        textDecoration = textDecoration ?: style.textDecoration,
        letterSpacing = if (letterSpacing != TextUnit.Unspecified) letterSpacing else style.letterSpacing,
        lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight else style.lineHeight,
    )
    Text(
        text = text,
        modifier = modifier,
        color = Color.Unspecified,
        textAlign = textAlign,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = merged,
    )
}

@Composable
private fun resolveItosIconTint(tint: Color): Color {
    val scheme = ItosTheme.colorScheme
    return when {
        tint != Color.Unspecified -> tint
        LocalItosContentColor.current != Color.Unspecified -> LocalItosContentColor.current
        else -> scheme.labelPrimary
    }
}

/** Itos 图标（矢量）。渲染走 COUI-Kit 的 Icon。 */
@Composable
fun ItosIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    KitIcon(
        modifier = modifier,
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = resolveItosIconTint(tint),
    )
}

/** Itos 图标（位图/画笔，例如应用图标的单色版本）。 */
@Composable
fun ItosIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    KitIcon(
        modifier = modifier,
        painter = painter,
        contentDescription = contentDescription,
        tint = resolveItosIconTint(tint),
    )
}

/** 顶部栏/卡片行尾使用的无底色图标按钮。点击区不小于 40dp，内容 24dp 左右由调用方给。 */
@Composable
fun ItosIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        ProvideItosContentColor(
            if (enabled) ItosTheme.colorScheme.labelPrimary else ItosTheme.colorScheme.labelTertiary,
            content,
        )
    }
}

// ---------------------------------------------------------------------------
// 按钮
// ---------------------------------------------------------------------------

@Immutable
data class ItosButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color = containerColor.copy(alpha = 0.38f),
    val disabledContentColor: Color = contentColor.copy(alpha = 0.6f),
)

object ItosButtonDefaults {
    val MinHeight: Dp = 44.dp
    val contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 4.dp)

    /** 次级按钮：浅色底 + 主文字色。 */
    @Composable
    fun buttonColors(): ItosButtonColors {
        val scheme = ItosTheme.colorScheme
        return ItosButtonColors(
            containerColor = scheme.secondaryButton,
            contentColor = scheme.labelPrimary,
            disabledContainerColor = scheme.secondaryButton.copy(alpha = 0.5f),
            disabledContentColor = scheme.labelTertiary,
        )
    }

    /** 主按钮：强调色底 + onPrimary 文字。 */
    @Composable
    fun buttonColorsPrimary(): ItosButtonColors {
        val scheme = ItosTheme.colorScheme
        return ItosButtonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
            disabledContainerColor = scheme.primary.copy(alpha = 0.38f),
            disabledContentColor = scheme.onPrimary.copy(alpha = 0.8f),
        )
    }

    /** 透明底文字按钮（例如关于页的“查看源代码”）。 */
    @Composable
    fun textButtonColorsTransparent(
        textColor: Color = ItosTheme.colorScheme.primary,
    ): ItosButtonColors = ItosButtonColors(
        containerColor = Color.Transparent,
        contentColor = textColor,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = textColor.copy(alpha = 0.38f),
    )
}

/**
 * Itos 按钮。点击、按压形变、轮廓光与无障碍语义都委托给 COUI-Kit 的 `Button`；
 * 这里只按 [ItosButtonColors] 选择官方样式并桥接适配层的内容色。
 */
@Composable
fun ItosButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ItosButtonColors = ItosButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = ItosButtonDefaults.contentPadding,
    minHeight: Dp = ItosButtonDefaults.MinHeight,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val style = when {
        colors.containerColor == Color.Transparent -> CouiButtonStyle.Transparent
        colors.containerColor == scheme.primary -> CouiButtonStyle.Primary
        else -> CouiButtonStyle.Secondary
    }
    KitButton(
        modifier = modifier.defaultMinSize(minHeight = minHeight),
        onClick = onClick,
        enabled = enabled,
        style = style,
        contentPadding = insideMargin,
    ) {
        ProvideItosContentColor(if (enabled) colors.contentColor else colors.disabledContentColor) {
            Box(contentAlignment = Alignment.Center, content = content)
        }
    }
}

/**
 * 文字按钮：透明底、无边框，文字色由 [colors] 决定（默认主题强调色）。
 */
@Composable
fun ItosTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 40.dp,
    insideMargin: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    colors: ItosButtonColors = ItosButtonDefaults.textButtonColorsTransparent(),
    textStyle: TextStyle = ItosTheme.textStyles.buttonM,
) {
    ItosButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        insideMargin = insideMargin,
        minHeight = minHeight,
    ) {
        ItosText(text = text, style = textStyle, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------------------
// 卡片与基础容器
// ---------------------------------------------------------------------------

@Immutable
data class ItosCardColors(
    val containerColor: Color,
    val contentColor: Color,
    val outlineColor: Color = Color.Transparent,
)

object ItosCardDefaults {
    @Composable
    fun defaultColors(
        containerColor: Color = ItosTheme.colorScheme.card,
        contentColor: Color = ItosTheme.colorScheme.labelPrimary,
        outlineColor: Color = Color.Transparent,
    ): ItosCardColors = ItosCardColors(
        containerColor = containerColor,
        contentColor = contentColor,
        outlineColor = outlineColor,
    )
}

/**
 * Itos 卡片：圆角容器 + 内边距，内容放在 [ColumnScope]。
 * 默认取主题 card 底色；与 COUI-Kit 的 Group 使用同一圆角权重。
 */
@Composable
fun ItosCard(
    modifier: Modifier = Modifier,
    colors: ItosCardColors = ItosCardDefaults.defaultColors(),
    shape: Shape = CouiShape(ItosRoundCorner.XL, 3f),
    insideMargin: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.containerColor)
            .padding(insideMargin),
    ) {
        ProvideItosContentColor(colors.contentColor) {
            content()
        }
    }
}

/**
 * Itos 基础可点击容器。宿主（AppCard / Kit Group）已经画了卡片底色，这里只负责
 * 行内边距、可点击范围与点击反馈，不重复铺底色。
 * 放在列表行里时传给 [insideMargin] 的行内边距由调用方决定。
 */
@Composable
fun ItosBasicComponent(
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(ItosRoundCorner.M),
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (enabled && onClick != null) {
        Modifier.clip(shape).clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(clickableModifier)
            .padding(insideMargin),
        content = content,
    )
}

// ---------------------------------------------------------------------------
// 偏好行
// ---------------------------------------------------------------------------

/**
 * 输入行：直接使用 COUI-Kit 的 `UnderlinedTextField`，由它负责标题、聚焦下划线、
 * 清除按钮、光标与无障碍语义。根布局直接应用传入的 [modifier]（支持 `weight(1f)`）。
 */
@Composable
fun ItosInputPreference(
    value: String,
    onValueChange: (String) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    showClearButton: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
) {
    KitUnderlinedTextField(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        readOnly = readOnly,
        clearable = showClearButton,
        minLines = 1,
        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        title = title,
    )
}

/**
 * 勾选型偏好行：标题（可带摘要）+ 尾部选中标记 + 可选的额外操作槽。
 * `onClick` 为 null 时整行不可点（例如当前账号）。
 */
@Composable
fun ItosMarkPreference(
    title: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    summary: String? = null,
    endActions: @Composable RowScope.() -> Unit = {},
) {
    val scheme = ItosTheme.colorScheme
    val styles = ItosTheme.textStyles
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 52.dp)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ItosText(
                text = title,
                style = styles.bodyL,
                color = scheme.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!summary.isNullOrEmpty()) {
                ItosText(
                    text = summary,
                    style = styles.bodyS,
                    color = scheme.labelSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (checked) {
            ItosIcon(
                imageVector = ItosIcons.Ok,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(20.dp),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = endActions)
    }
}

/**
 * 状态行：单行时「标题在左 + 取值的 status 在右（单行省略）」；
 * 传入 [bottomAction] 时标题在上，取值由该槽自行承载（可换行），槽内自带左右内边距。
 */
@Composable
fun ItosStatusPreference(
    title: String,
    status: String,
    modifier: Modifier = Modifier,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val scheme = ItosTheme.colorScheme
    val styles = ItosTheme.textStyles
    val rowModifier = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(rowModifier)
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItosText(
                text = title,
                style = styles.bodyM,
                color = scheme.labelPrimary,
                modifier = Modifier.weight(1f),
            )
            if (status.isNotEmpty()) {
                ItosText(
                    text = status,
                    style = styles.bodyM,
                    color = scheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f, fill = false),
                )
            }
        }
        if (bottomAction != null) {
            Box(modifier = Modifier.padding(top = 2.dp)) {
                bottomAction()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 状态占位与进度
// ---------------------------------------------------------------------------

enum class ItosCompleteStateType {
    None,
    Success,
    Failed,
    Waiting,
}

/**
 * 空态/结果态占位：图标 + 标题 + 说明。`Success` 用强调色对勾，`Failed` 用错误色感叹号。
 */
@Composable
fun ItosCompleteState(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    type: ItosCompleteStateType = ItosCompleteStateType.None,
    action: (@Composable () -> Unit)? = null,
) {
    val scheme = ItosTheme.colorScheme
    val styles = ItosTheme.textStyles
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (type) {
            ItosCompleteStateType.Success -> {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(scheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    ItosIcon(
                        imageVector = ItosIcons.Ok,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            ItosCompleteStateType.Failed -> {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(scheme.error.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    ItosIcon(
                        imageVector = ItosIcons.Report,
                        contentDescription = null,
                        tint = scheme.error,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            ItosCompleteStateType.Waiting -> {
                ItosCircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
            }
            ItosCompleteStateType.None -> Unit
        }
        ItosText(
            text = title,
            style = styles.headlineXS,
            color = scheme.labelPrimary,
            textAlign = TextAlign.Center,
        )
        if (!subtitle.isNullOrEmpty()) {
            ItosText(
                text = subtitle,
                style = styles.bodyS,
                color = scheme.labelSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        if (action != null) {
            Box(modifier = Modifier.padding(top = 16.dp)) {
                action()
            }
        }
    }
}

@Composable
fun ItosCircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = ItosTheme.colorScheme.primary,
    strokeWidth: Dp = 3.dp,
) {
    CircularProgressIndicator(
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth,
    )
}

/** 「线框主页」图标，供主题预览底部的图标行使用。 */
val ItosLineHome: ImageVector
    get() = Icons.Outlined.Home

/** 适配层的卡面形状（供需要显式指定形状的调用方复用）。 */
val ItosCardShape: Shape
    get() = CouiShape(ItosRoundCorner.XL, 3f)
