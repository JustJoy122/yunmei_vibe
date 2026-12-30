// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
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
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.checkbox.Checkbox as KitCheckbox
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.radiobutton.RadioButton as KitRadioButton
import com.itos.coui.segmentbutton.SegmentedControl as KitSegmentedControl
import com.itos.coui.shape.CouiShape
import com.itos.coui.slider.Slider as KitSlider
import com.itos.coui.switch.Switch as KitSwitch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.CouiUnderlinedTextFieldColors
import com.itos.coui.textfield.UnderlinedTextField as KitUnderlinedTextField
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.TopAppBarButton as KitTopAppBarButton
import com.yunmei.vibe.R

/**
 * Itos 适配层的圆角档位（兼容页面里仍在引用的值）。新代码请直接用 COUI 官方形状：
 * Kit 组件自带的 `CouiShape(...)` / `CouiPageDefaults.shape`，不要再用这里的数值拼形状。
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
 * 按钮等宿主容器（Kit TopAppBarButton 等不写 Material LocalContentColor 的组件）给内部文字/图标
 * 规定的内容色。`Color.Unspecified` 表示没有宿主规定，此时文字/图标回落到 Kit/Material 的
 * `LocalContentColor`，再回落到主题 labelPrimary。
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
 * 解析 Itos 文字/图标的实际内容色：
 * 1. 调用方显式传入的 color；
 * 2. [LocalItosContentColor]（Itos 自有的内容色宿主，如 ItosIconButton / ItosCard）；
 * 3. `LocalContentColor`：COUI-Kit 的 `CouiTheme` / `Button` / `Item` 和 Material 的
 *    `Surface` / `Card` 都会写它（Kit 的 ProvideCouiContent 同时写 LocalCouiContentColor），
 *    因此按钮里的文字/图标自动跟随官方按钮的启用/禁用内容色，不再需要自造桥接；
 * 4. 主题 labelPrimary（主题外或未提供内容色时的兜底）。
 */
@Composable
private fun resolveItosContentColor(color: Color): Color {
    if (color != Color.Unspecified) return color
    val local = LocalItosContentColor.current
    if (local != Color.Unspecified) return local
    val inherited = LocalContentColor.current
    return if (inherited != Color.Unspecified) inherited else ItosTheme.colorScheme.labelPrimary
}

/**
 * Itos 文字。`style` 决定字体层级（字号/字重/行高），`color` 不传时按 [resolveItosContentColor]
 * 解析（按钮里跟随 Kit 官方按钮内容色）。
 *
 * 传 [kind] 时直接走 COUI-Kit 的 `Text(kind=...)`（官方 10 档字阶，见 [CouiTextKind]）；
 * 此时 `style`/`fontSize`/`fontWeight`/`lineHeight`/`letterSpacing` 等页面级覆盖不生效。
 * 不传 [kind] 时保留 foundation `BasicText` 路径，只为兼容页面现有的 [ItosTextStyles]
 * 定制（颜色仍走同一解析）。标准列表项/按钮/分组文案请优先传 [kind] 或用 Kit `Text`。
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
    kind: CouiTextKind? = null,
) {
    val resolvedColor = resolveItosContentColor(color)
    if (kind != null) {
        KitText(
            text = text,
            modifier = modifier,
            kind = kind,
            color = resolvedColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
        )
        return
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
private fun resolveItosIconTint(tint: Color): Color = resolveItosContentColor(tint)

/** Itos 图标（矢量）。渲染走 COUI-Kit 的 Icon；内容色解析见 [resolveItosContentColor]。 */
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
 * 顶栏/行尾使用的图标按钮。参考 ItosEO `component/coui/TopBarBackButton.kt:50-107`
 * 的 `ManagerTopBarButton`：位于 Itos 顶栏（[LocalItosTopBar]）且 API 34+ 时用官方
 * `TopAppBarButton`（COUI 材质/按压/轮廓光）；低版本或正文内回退为 48dp 触控区 +
 * `couiButtonFeedback` 列表按压反馈。
 *
 * [filled] 只影响正文/低版本回退分支：true 时画 40dp 圆形容器（复用主题 container 的
 * 行尾图标按钮），false 时不铺圆底（页面内的头像角标、行内直接动作等只保留触控区与反馈）。
 * 顶栏分支始终由 Kit 渲染官方顶栏按钮材质，不看 [filled]。
 */
@Composable
fun ItosIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val contentColor = if (enabled) scheme.labelPrimary else scheme.disabledButton
    if (android.os.Build.VERSION.SDK_INT >= 34 && LocalItosTopBar.current) {
        val renderer = remember { runCatching { CouiFloatingRenderer.standalone() }.getOrNull() }
        if (renderer != null) {
            KitTopAppBarButton(
                modifier = modifier,
                onClick = onClick,
                enabled = enabled,
                renderer = renderer,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColor,
                    LocalItosContentColor provides contentColor,
                ) { content() }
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
                .then(if (filled) Modifier.background(scheme.container) else Modifier)
                .couiButtonFeedback(
                    dark = ItosTheme.isDark,
                    interactionSource = interaction,
                    enabled = enabled,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides contentColor,
                LocalItosContentColor provides contentColor,
            ) { content() }
        }
    }
}

// ---------------------------------------------------------------------------
// 按钮
// ---------------------------------------------------------------------------

/**
 * 兼容别名：Itos 按钮配色直接使用 COUI-Kit 官方的 [CouiButtonColors]
 * （surface / content / disabledSurface / disabledContent），不再自造一套容器色模型。
 */
typealias ItosButtonColors = CouiButtonColors

/**
 * Itos 按钮默认值全部直接委托 COUI-Kit 的 [CouiButtonDefaults]：44dp 最小高度、
 * 12/4dp 内边距、官方字阶，以及 primary/secondary/transparent 三套官方配色。
 *
 * [buttonColorsPrimary] 即官方 `primaryColors()`：强调色底 + 白字（不是旧实现的 onPrimary
 * 文字）；[buttonColors] 即官方 `secondaryColors()`。[textButtonColorsTransparent] 在官方
 * `transparentColors()` 基础上保留一个可选的文字色覆盖（云莓产品定制：透明按钮仍用主题强调色
 * 或页面指定的白色文字）。
 */
object ItosButtonDefaults {
    val MinHeight: Dp = CouiButtonDefaults.minHeight
    val contentPadding: PaddingValues = CouiButtonDefaults.contentPadding

    @Composable
    fun buttonColors(): CouiButtonColors = CouiButtonDefaults.secondaryColors()

    @Composable
    fun buttonColorsPrimary(): CouiButtonColors = CouiButtonDefaults.primaryColors()

    @Composable
    fun textButtonColorsTransparent(
        textColor: Color = ItosTheme.colorScheme.primary,
    ): CouiButtonColors = CouiButtonDefaults.transparentColors().copy(content = textColor)
}

/**
 * Itos 按钮。点击、按压形变、轮廓光、禁用内容色与无障碍语义都委托给 COUI-Kit 的 `Button`；
 * [colors] 必须是官方 [CouiButtonColors]（由 [ItosButtonDefaults] 返回，或调用方基于
 * `CouiButtonDefaults.*Colors()` 自行 copy）。Kit 按钮内部会 ProvideCouiContent 写入
 * 启用/禁用内容色与 Button 字阶，所以内容里的 `ItosText` / `ItosIcon` / `KitText(kind=Button)`
 * 自动跟随，不再有自造的 Itos 内容色桥接。
 */
@Composable
fun ItosButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CouiButtonColors = ItosButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = ItosButtonDefaults.contentPadding,
    minHeight: Dp = ItosButtonDefaults.MinHeight,
    content: @Composable BoxScope.() -> Unit,
) {
    val primaryColors = CouiButtonDefaults.primaryColors()
    val style = when {
        colors.surface == Color.Transparent -> CouiButtonStyle.Transparent
        colors == primaryColors -> CouiButtonStyle.Primary
        else -> CouiButtonStyle.Secondary
    }
    KitButton(
        // 触控高度不低于 Kit 官方 44dp（页面仍可能显式传旧的 40dp，这里按官方下限兜底）。
        modifier = modifier.defaultMinSize(minHeight = maxOf(minHeight, CouiButtonDefaults.minHeight)),
        onClick = onClick,
        enabled = enabled,
        style = style,
        colors = colors,
        contentPadding = insideMargin,
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

/**
 * 文字按钮：透明底的官方按钮样式。默认（未传 [textStyle] 或传 `TextStyle.Default`）走
 * `KitText(kind = CouiTextKind.Button)`：官方 Button 字阶，内容色取 `CouiTheme.contentColor`
 * （跟随 Kit 按钮按启用/禁用写入的内容色）。调用方显式传入自定义 [textStyle] 时按该字阶
 * 渲染，内容色同样取 `CouiTheme.contentColor`，保持与官方按钮一致的启停色。
 */
@Composable
fun ItosTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = CouiButtonDefaults.minHeight,
    insideMargin: PaddingValues = CouiButtonDefaults.contentPadding,
    colors: CouiButtonColors = ItosButtonDefaults.textButtonColorsTransparent(),
    textStyle: TextStyle = TextStyle.Default,
) {
    ItosButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        insideMargin = insideMargin,
        minHeight = minHeight,
    ) {
        if (textStyle == TextStyle.Default) {
            KitText(text = text, kind = CouiTextKind.Button)
        } else {
            ItosText(text = text, style = textStyle, color = CouiTheme.contentColor)
        }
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
 * Itos 卡片：参考 ItosEO `component/coui/TonalCard.kt` 的 `TonalCard`，由 Material3 `Card`
 * 提供官方材质（色调面/阴影/轮廓），圆角取 COUI 的 18dp 档位。
 *
 * 交互三支与参考一致：
 * - [onLongClick] 非空：`combinedClickable`（点击 + 长按，可长按不可点时 [onClick] 传 null）；
 * - [onClick] 非空：Material3 `Card(onClick=…)`（官方 ripple + Role.Button + 启用态）；
 * - 都为 null：纯展示 Card，不提供点击语义。
 * [outlineColor] 非透明时作为 1dp 边框传给 Card；[interactionSource] 只在可交互分支生效。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItosCard(
    modifier: Modifier = Modifier,
    colors: ItosCardColors = ItosCardDefaults.defaultColors(),
    shape: Shape = ItosCardShape,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = colors.outlineColor
        .takeIf { it != Color.Transparent }
        ?.let { BorderStroke(1.dp, it) }
    val cardColors = CardDefaults.cardColors(
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
    )
    // 内容色完全交给 Material3 Card 的官方 Surface（写 LocalContentColor）；不再叠自己的
    // Itos 内容色局部量，避免卡片里的 Kit 按钮禁用态内容色被卡片色盖掉。
    val body: @Composable ColumnScope.() -> Unit = {
        Column(modifier = Modifier.padding(insideMargin)) {
            content()
        }
    }
    when {
        onLongClick != null -> Card(
            modifier = modifier
                .clip(shape)
                .combinedClickable(
                    enabled = enabled,
                    onClick = onClick ?: {},
                    onLongClick = onLongClick,
                    onLongClickLabel = null,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                ),
            shape = shape,
            colors = cardColors,
            border = border,
            content = body,
        )
        onClick != null -> Card(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            colors = cardColors,
            border = border,
            interactionSource = interactionSource,
            content = body,
        )
        else -> Card(
            modifier = modifier,
            shape = shape,
            colors = cardColors,
            border = border,
            content = body,
        )
    }
}

/**
 * 卡片/分组内部的分隔线：直接委托 Kit `layout.Divider`，两侧缩进 0（由卡片内容行自己的
 * 左右内边距对齐），默认色取主题 outlineVariant（与 Kit 一致）。
 */
@Composable
fun ItosCardDivider(
    modifier: Modifier = Modifier,
    color: Color = ItosTheme.colorScheme.outlineVariant,
) {
    KitDivider(
        modifier = modifier,
        startIndent = 0.dp,
        endIndent = 0.dp,
        color = color,
    )
}

/**
 * Itos 基础可点击容器。宿主（Kit Group / AppCard）已经画了卡片底色，这里只负责
 * 行内边距、可点击范围与官方列表按压反馈（`couiButtonFeedback(list = true)`），不重复铺底色。
 *
 * 二轮对齐 `CouiPageDefaults`：行高至少 48dp、默认行内边距 16/10dp、默认形状取官方分组
 * 圆角 `CouiPageDefaults.shape`（24dp, 平滑系数 3）。放在列表行里时调用方可自行传
 * [insideMargin]（例如 home 开门卡只留左右 16dp，纵向留白由内容列自己给）。
 */
@Composable
fun ItosBasicComponent(
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues = PaddingValues(
        horizontal = CouiPageDefaults.rowPadding,
        vertical = CouiPageDefaults.contentPadding,
    ),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    shape: Shape = CouiPageDefaults.shape,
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
            .defaultMinSize(minHeight = CouiPageDefaults.rowMinHeight)
            .then(clickableModifier)
            .padding(insideMargin),
        content = content,
    )
}

// ---------------------------------------------------------------------------
// 偏好行
// ---------------------------------------------------------------------------

/**
 * 输入行：直接使用 COUI-Kit 的 `UnderlinedTextField`，由它负责标题、聚焦下划线、清除按钮、
 * 光标与无障碍语义。根布局直接应用传入的 [modifier]（支持 `weight(1f)`）。
 *
 * 二轮补齐透传：[placeholder]、[counter]（及 [counterIsError]）、[leading]、[trailing]、
 * [colors]、[contentPadding]、[textStyle]，页面不再需要绕回 Kit 原始组件。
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
    placeholder: String? = null,
    counter: String? = null,
    counterIsError: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    colors: CouiUnderlinedTextFieldColors = CouiTextFieldDefaults.underlinedColors(),
    contentPadding: PaddingValues? = null,
    textStyle: TextStyle = TextStyle.Default,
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
        colors = colors,
        contentPadding = contentPadding,
        textStyle = textStyle,
        title = title,
        placeholder = placeholder,
        counter = counter,
        counterIsError = counterIsError,
        leading = leading,
        trailing = trailing,
    )
}

/**
 * 三态偏好行的共享骨架：参考 ItosEO `component/coui/CouiList.kt` 的 `CouiListItem`。
 * 行本体交给 Kit `Item`（48dp 最小行高、16/10dp 行内边距、ItemTitle/ItemSummary 官方字阶），
 * 选中/勾选时整行铺 `accent.copy(alpha = 0.12f)` 高亮（Kit 的 Item 不画选中底色，宿主的
 * `Group` 负责裁剪圆角）。交互由调用方通过 [interactionModifier] 提供（toggleable / selectable
 * 或 Kit `Item` 的 onClick），所以这里 `onClick = null`，点击、语义与反馈只有一处；
 * [modifier]/背景必须排在交互反馈之前，保证高亮画在反馈下面。
 */
@Composable
private fun ItosPreferenceRow(
    title: String,
    summary: String?,
    checked: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    interactionModifier: Modifier,
    trailing: @Composable () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val titleColor = if (enabled) scheme.labelPrimary else scheme.disabledContent
    val summaryColor = if (enabled) scheme.labelSecondary else scheme.disabledContent
    val summarySlot: (@Composable () -> Unit)? = if (summary.isNullOrEmpty()) {
        null
    } else {
        {
            KitText(
                text = summary,
                kind = CouiTextKind.ItemSummary,
                color = summaryColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    KitItem(
        modifier = modifier
            .background(if (checked && enabled) scheme.primary.copy(alpha = 0.12f) else Color.Transparent)
            .then(interactionModifier),
        title = {
            KitText(
                text = title,
                kind = CouiTextKind.ItemTitle,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        summary = summarySlot,
        trailing = trailing,
        onClick = null,
        enabled = enabled,
    )
}

/**
 * 单选型标记行（通用「勾选标记」语义）：参考 ItosEO `CouiList.kt` 的 `CouiListItem` 行骨架。
 * 二轮改为官方 [KitRadioButton] 作为尾标（不再用 ItosIcons.Ok/CheckCircle 勾），整行语义为
 * 可选中的单选行（Role.RadioButton + selected），选中行高亮 12% 强调色。
 *
 * - [onClick] 非空：整行 `selectable(selected = checked, role = RadioButton)` + 官方列表按压反馈；
 * - [onClick] 为空：整行是禁用的选中态单选行（例如「当前账号」），仍朗读 selected/role，
 *   但不可点（不触发任何动作）。
 * 尾部顺序与官方 `Item` 一致：[endActions] 在前，[KitRadioButton] 单选尾标置尾
 * （参考 ItosEO `CouiList.kt`：动作槽在左、尾部标记独占最右）；行内直接动作请用
 * filled=false 的 ItosIconButton。
 */
@Composable
fun ItosMarkPreference(
    title: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    summary: String? = null,
    endActions: @Composable RowScope.() -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val rowEnabled = enabled && onClick != null
    val selectionModifier = if (onClick != null) {
        Modifier
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
                list = true,
            )
            .selectable(
                selected = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
    } else {
        Modifier.selectable(
            selected = checked,
            interactionSource = interaction,
            indication = null,
            enabled = false,
            role = Role.RadioButton,
            onClick = {},
        )
    }
    ItosPreferenceRow(
        title = title,
        summary = summary,
        checked = checked,
        enabled = rowEnabled,
        modifier = modifier,
        interactionModifier = selectionModifier,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                endActions()
                KitRadioButton(
                    selected = checked,
                    enabled = rowEnabled,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        },
    )
}

/**
 * 开关偏好行：整行 `toggleable(role = Role.Switch, value = checked)` + 官方列表按压反馈 +
 * 选中态 12% 高亮；尾控件是官方 Kit `Switch`（`onCheckedChange = null`，点击/无障碍语义
 * 只由整行持有，不会出现双 toggleable）。滑块区域拖动通过 `onDragCheckedChange` 交给同一
 * 个业务回调；轻触整行时按 ItosEO 习惯发 VirtualKey 触感。Kit Switch 动画/无障碍/整行语义
 * 均保留。
 */
@Composable
fun ItosSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    summary: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    ItosPreferenceRow(
        title = title,
        summary = summary,
        checked = checked,
        enabled = enabled,
        modifier = modifier,
        interactionModifier = Modifier
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
                list = true,
            )
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { target ->
                    haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onCheckedChange(target)
                },
            ),
        trailing = {
            KitSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                interactionSource = interaction,
                onDragCheckedChange = { target ->
                    if (enabled) onCheckedChange(target)
                },
            )
        },
    )
}

/**
 * 单选偏好行：整行 `selectable(selected, role = Role.RadioButton)` + 官方列表按压反馈 +
 * 选中态 12% 高亮；尾控件是官方 Kit `RadioButton`（仅绘制，语义由整行持有）。
 * 配合 `Modifier.selectableGroup()` 的父容器使用。
 */
@Composable
fun ItosRadioPreference(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    summary: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    ItosPreferenceRow(
        title = title,
        summary = summary,
        checked = selected,
        enabled = enabled,
        modifier = modifier,
        interactionModifier = Modifier
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
                list = true,
            )
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onSelect,
            ),
        trailing = {
            KitRadioButton(
                selected = selected,
                enabled = enabled,
                modifier = Modifier.padding(start = 8.dp),
            )
        },
    )
}

/**
 * 复选偏好行：整行 `toggleable(role = Role.Checkbox)` + 官方列表按压反馈 + 勾选态 12% 高亮；
 * 尾控件是官方 Kit `Checkbox`（仅绘制，语义由整行持有）。
 */
@Composable
fun ItosCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    summary: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    ItosPreferenceRow(
        title = title,
        summary = summary,
        checked = checked,
        enabled = enabled,
        modifier = modifier,
        interactionModifier = Modifier
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
                list = true,
            )
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        trailing = {
            KitCheckbox(
                checked = checked,
                enabled = enabled,
                modifier = Modifier.padding(start = 8.dp),
            )
        },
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
// 标准控件入口（薄包装官方 Kit 控件，语义与触控/触感由包装器补全）
// ---------------------------------------------------------------------------

/**
 * 开关控件。官方 Kit `Switch` 在 `onCheckedChange != null` 时已自带 48dp 最小触控、整控件
 * toggleable(role = Switch) 语义与触感反馈；这里只做命名统一，参数含义同 Kit。
 */
@Composable
fun ItosSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    KitSwitch(
        modifier = modifier,
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
    )
}

/**
 * 复选控件。Kit `Checkbox` 只绘制 24dp 图形、不带点击/语义，因此包装器补 48dp 触控区、
 * `toggleable(role = Checkbox)`（含 checked 语义）与 VirtualKey 触感；列表行里请直接用
 * [ItosCheckboxPreference]（控件仅作尾标，不重复注册交互）。
 */
@Composable
fun ItosCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(
                if (onCheckedChange != null) {
                    Modifier
                        .couiButtonFeedback(
                            dark = ItosTheme.isDark,
                            interactionSource = interaction,
                            enabled = enabled,
                        )
                        .toggleable(
                            value = checked,
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled,
                            role = Role.Checkbox,
                            onValueChange = { target ->
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onCheckedChange(target)
                            },
                        )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        KitCheckbox(checked = checked, enabled = enabled)
    }
}

/**
 * 单选控件。Kit `RadioButton` 只绘制 24dp 图形、不带点击/语义，因此包装器补 48dp 触控区、
 * `selectable(role = RadioButton)`（含 selected 语义）与联合按压反馈；父容器请加
 * `Modifier.selectableGroup()`。列表行里请直接用 [ItosRadioPreference]。
 */
@Composable
fun ItosRadioButton(
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .couiButtonFeedback(
                dark = ItosTheme.isDark,
                interactionSource = interaction,
                enabled = enabled,
            )
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onSelect,
            ),
        contentAlignment = Alignment.Center,
    ) {
        KitRadioButton(selected = selected, enabled = enabled)
    }
}

/**
 * 滑块控件：薄包装官方 Kit `Slider`（自带 144/48dp 最小尺寸、progressSemantics、
 * 拖动手势与触感），只暴露常用业务参数。
 */
@Composable
fun ItosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: () -> Unit = {},
) {
    KitSlider(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
    )
}

/**
 * 受控胶囊分段选择器：薄包装官方 Kit `SegmentedControl`（普通填色形态，适合 Group/页面内；
 * 透明模糊 backdrop 形态由需要它的页面直接调用 Kit 并自带 renderer）。
 */
@Composable
fun ItosSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
) {
    KitSegmentedControl(
        modifier = modifier,
        labels = labels,
        selectedIndex = selectedIndex,
        onSelected = onSelected,
        enabled = enabled,
        small = small,
    )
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
 * 空态/结果态占位：图标 + 标题 + 说明。`Success` 用强调色对勾（ItosEO `Icons.Rounded.Check`），
 * `Failed` 用错误色告警（`Icons.Rounded.Warning`）。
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

/** 兼容页面（VisualAndThemeItos 等）仍在引用的底栏 Home 线框图标，复用 ItosEO 的官方矢量资源。 */
val ItosLineHome: ImageVector
    @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_home_outline)
