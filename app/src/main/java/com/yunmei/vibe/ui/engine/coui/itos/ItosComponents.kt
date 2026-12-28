// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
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
import com.itos.coui.button.Button as KitButton
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.itos.coui.textfield.UnderlinedTextField as KitUnderlinedTextField
import com.itos.coui.topappbar.TopAppBarButton as KitTopAppBarButton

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

/**
 * 当前组合是否位于 Itos 顶栏（`ItosLargeTopAppBar` 的标题/导航/动作槽）内。
 * 参考 ItosEO `TopBarBackButton.kt` 的 `LocalManagerCouiToolbar`：只有顶栏里的图标按钮才用
 * Kit `TopAppBarButton`（它要求顶栏背景源）；正文、列表行等普通位置的同名按钮回退为
 * 48dp 触控 + 40dp 圆形容器的自绘反馈，避免在正文里采样顶栏材质或被要求 backdrop。
 */
internal val LocalItosTopBar = staticCompositionLocalOf { false }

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
 *
 * 渲染走 foundation 的 BasicText（与 Kit `Text` 同一底层）。Kit `Text` 只接受 9 个
 * 固定 [CouiTextKind]、不支持页面现有的 fontSize/lineHeight/letterSpacing 覆盖，因此
 * 通用 `ItosText` 保留 TextStyle 入口；字阶来自 [ItosTheme.textStyles]（显式定义，
 * 不再从 MaterialTheme.typography 派生）。标准列表项文案改用 Kit `Text(kind=...)`。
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
        textAlign = textAlign ?: style.textAlign,
    )
    BasicText(
        text = text,
        modifier = modifier,
        style = merged,
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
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

/**
 * 顶栏/行尾使用的无底色图标按钮。参考 ItosEO `component/coui/TopBarBackButton.kt:50-107`
 * 的 `ManagerTopBarButton`：仅当位于 Itos 顶栏（[LocalItosTopBar]）且 API 34+ 才用官方
 * `TopAppBarButton`（COUI 材质/按压/轮廓光）；低版本或正文内回退为 48dp 触控区 + 40dp
 * 圆形容器 + `couiButtonFeedback` 列表按压反馈。
 */
@Composable
fun ItosIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val contentColor = if (enabled) scheme.labelPrimary else scheme.labelTertiary
    if (android.os.Build.VERSION.SDK_INT >= 34 && LocalItosTopBar.current) {
        val renderer = remember { runCatching { CouiFloatingRenderer.standalone() }.getOrNull() }
        if (renderer != null) {
            KitTopAppBarButton(
                modifier = modifier,
                onClick = onClick,
                enabled = enabled,
                renderer = renderer,
            ) {
                ProvideItosContentColor(contentColor, content)
            }
            return
        }
    }
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(scheme.container)
                .couiButtonFeedback(
                    dark = ItosTheme.isDark,
                    interactionSource = interaction,
                    enabled = enabled,
                ),
            contentAlignment = Alignment.Center,
        ) {
            ProvideItosContentColor(contentColor, content)
        }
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
    // colors 必须显式透传：Kit 的 style 只决定反馈/材质预设，省略 colors 时 Kit 会按 style
    // 取默认预设（会把自定义的容器/内容/禁用色全部丢掉）。
    val kitColors = CouiButtonColors(
        surface = colors.containerColor,
        content = colors.contentColor,
        disabledSurface = colors.disabledContainerColor,
        disabledContent = colors.disabledContentColor,
    )
    KitButton(
        modifier = modifier.defaultMinSize(minHeight = minHeight),
        onClick = onClick,
        enabled = enabled,
        style = style,
        colors = kitColors,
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
 * Itos 卡片：参考 ItosEO `component/coui/TonalCard.kt` 的 `TonalCard`，由 Material3
 * `Card` 提供官方材质（色调面/阴影/轮廓），圆角取 COUI 的 18dp 档位。
 */
@Composable
fun ItosCard(
    modifier: Modifier = Modifier,
    colors: ItosCardColors = ItosCardDefaults.defaultColors(),
    shape: Shape = ItosCardShape,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = colors.containerColor,
            contentColor = colors.contentColor,
        ),
    ) {
        Column(modifier = Modifier.padding(insideMargin)) {
            ProvideItosContentColor(colors.contentColor) {
                content()
            }
        }
    }
}

/**
 * Itos 基础可点击容器。宿主（AppCard / Kit Group）已经画了卡片底色，这里只负责
 * 行内边距、可点击范围与官方列表按压反馈（`couiButtonFeedback(list = true)`），
 * 不重复铺底色。放在列表行里时传给 [insideMargin] 的行内边距由调用方决定。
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
    val interaction = remember { MutableInteractionSource() }
    val clickableModifier = if (enabled && onClick != null) {
        Modifier
            .clip(shape)
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
                list = true,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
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
 * 勾选型偏好行：参考 ItosEO `component/coui/CouiList.kt` 的 `CouiListItem`，行本体交给
 * Kit `Item`（48dp 最小行高、16dp 行内边距、ItemTitle/ItemSummary 语义字阶、点击反馈与
 * 无障碍语义），标题（可带摘要）+ 尾部选中标记 + 可选的额外操作槽。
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
    KitItem(
        modifier = modifier,
        title = {
            KitText(
                text = title,
                kind = CouiTextKind.ItemTitle,
                color = scheme.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        summary = summary?.takeIf { it.isNotEmpty() }?.let { text ->
            {
                KitText(
                    text = text,
                    kind = CouiTextKind.ItemSummary,
                    color = scheme.labelSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        trailing = {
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
        },
        onClick = onClick,
    )
}

/**
 * 状态行：参考 ItosEO `CouiListItem`，单行时「标题在左 + 取值（ItemValue 14sp）在右、
 * 单行省略」；传入 [bottomAction] 时标题行仍走 Kit `Item`，取值由该槽自行承载（可换行），
 * 槽内自带左右内边距。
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
    val titleSlot: @Composable () -> Unit = {
        KitText(
            text = title,
            kind = CouiTextKind.ItemTitle,
            color = scheme.labelPrimary,
        )
    }
    val trailingSlot: @Composable () -> Unit = {
        if (status.isNotEmpty()) {
            KitText(
                text = status,
                kind = CouiTextKind.ItemValue,
                color = scheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
    if (bottomAction == null) {
        KitItem(
            modifier = modifier,
            title = titleSlot,
            trailing = trailingSlot,
            onClick = onClick,
        )
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            KitItem(
                modifier = Modifier.fillMaxWidth(),
                title = titleSlot,
                trailing = trailingSlot,
                onClick = onClick,
            )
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

/**
 * 圆形进度。Kit 2.3.0 没有圆形 indeterminate 进度组件（只有线形/滑块 ProgressBar），
 * 保留 Material3 `CircularProgressIndicator` 并登记为缺口。
 */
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

/** 适配层的卡面形状：参考 ItosEO `TonalCard.kt` 的 `CouiShape(18.dp)`。 */
val ItosCardShape: Shape
    get() = CouiShape(18.dp)

/**
 * 兼容页面（VisualAndThemeItos 等）仍在引用的底栏 Home 线框图标。
 * 官方 `CouiIcons` 位于独立制品 `com.github.itoseo.coui-kit:coui-icons`，当前未引入，保留 M3 图标。
 */
val ItosLineHome: ImageVector
    get() = Icons.Outlined.Home
