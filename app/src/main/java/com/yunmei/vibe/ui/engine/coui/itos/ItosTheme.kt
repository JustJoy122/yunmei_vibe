// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.ui.theme.AppSettings
import com.yunmei.vibe.ui.theme.rememberAppThemeColors

/**
 * Semantic tokens consumed by the Itos page layer.
 *
 * 来源分三类（二轮返工后）：
 * - 结构色（background/surface/container/card/onSurface/outline…）来自 COUI-Kit [CouiColorScheme]，
 *   它由 [CouiMaterial3Style] 的同一套 Material 角色派生；
 * - 状态色 error/errorContainer/onError 来自重映射后的 Material scheme（`CouiDialogDefaults` 的
 *   destructive），与 Kit 对话框一致；
 * - 强调/提示色 warning/success 取 COUI 原生固定色板 [CouiColor]（日/夜各自色值），
 *   tertiary/cyan/violet 取**原始** Material scheme（未重映射的 `rememberAppThemeColors` 结果），
 *   不再从被重映射成 accent 的角色反推。
 */
@Immutable
data class ItosColorScheme(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val container: Color,
    val card: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outlineVariant: Color,
    val error: Color,
    val errorContainer: Color,
    val onError: Color,
    val warning: Color,
    val success: Color,
    val tertiary: Color,
    val cyan: Color,
    val violet: Color,
    val divider: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val disabledContent: Color,
    val disabledButton: Color,
    val secondaryButton: Color,
    val link: Color,
    val cardBackground: Color,
    val backgroundWithCard: Color,
) {
    val accent: Color get() = primary
}

/**
 * 云莓 Itos 页面仍在直接读取的字阶集合。**不是 COUI 官方字阶**：COUI 官方字阶是
 * `CouiTextKind`（ItemTitle/ItemSummary/ItemValue/GroupTitle/GroupFooter/TopBar/Button…），
 * 由 Kit `Text(kind=…)` 渲染。新代码请优先用 `ItosText(kind=…)` 或 Kit `Text`；
 * 这里的字段只为兼容既有页面（AppSlider、AboutItos 等大量直接读取）而保留。
 */
@Immutable
data class ItosTextStyles(
    val displayM: TextStyle,
    val headlineM: TextStyle,
    val headlineS: TextStyle,
    val headlineXS: TextStyle,
    val bodyL: TextStyle,
    val bodyM: TextStyle,
    val bodyS: TextStyle,
    val bodyXS: TextStyle,
    val caption: TextStyle,
    val buttonL: TextStyle,
    val buttonM: TextStyle,
    val buttonS: TextStyle,
)

object ItosTheme {
    val isDark: Boolean
        @Composable get() = CouiTheme.isDark

    val colorScheme: ItosColorScheme
        @Composable get() = rememberItosColorScheme()

    val textStyles: ItosTextStyles
        @Composable get() = rememberItosTextStyles()
}

/**
 * 原始 Material scheme（`rememberAppThemeColors` 的结果，动画插值后）。只供
 * [rememberItosColorScheme] 读取未被 COUI 重映射的语义色（tertiary/cyan/violet），
 * 不直接提供给页面。
 */
internal val LocalItosBaseColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * 参考 KernelSU-ItosEO `Theme/CouiTheme.kt:36-42`：Material 形状角色按 COUI 的
 * 8 / 12 / 14 / 18 / 28dp 圆角档位提供，供仍读取 MaterialTheme.shapes 的组件使用。
 */
private val ItosShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * 参考 KernelSU-ItosEO `theme/Type.kt:9-17`：只覆盖 bodyLarge 一档，其余沿用 M3 默认。
 * 这也是 `CouiMaterial3Style.themeDefaults` 派生 Kit body/label/menuItem 字阶的输入。
 * 页面自己的字阶见 [rememberItosTextStyles]（非官方），标准组件文案走 Kit `Text(kind=…)`。
 */
private val ItosTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
)

@Composable
fun rememberItosColorScheme(): ItosColorScheme {
    val kit = CouiTheme.colorScheme
    val material = androidx.compose.material3.MaterialTheme.colorScheme
    // 主题外（单测/预览）没有本地 base 时回退到当前 Material scheme。
    val base = LocalItosBaseColorScheme.current ?: material
    val dark = CouiTheme.isDark
    return remember(kit, material, base, dark) { buildItosColorScheme(kit, material, base, dark) }
}

private fun buildItosColorScheme(
    kit: CouiColorScheme,
    material: ColorScheme,
    base: ColorScheme,
    dark: Boolean,
): ItosColorScheme {
    // COUI 原生固定色板（CouiColor.Day/Night），不随莫奈重映射。
    val warning = if (dark) CouiColor.Night.YELLOW else CouiColor.Day.YELLOW
    val success = if (dark) CouiColor.Night.GREEN else CouiColor.Day.GREEN
    return ItosColorScheme(
        isDark = dark,
        primary = kit.accent,
        onPrimary = kit.onAccent,
        background = kit.background,
        surface = kit.surface,
        surfaceVariant = kit.container,
        container = kit.container,
        card = kit.card,
        onSurface = kit.onSurface,
        onSurfaceVariant = kit.onSurfaceVariant,
        outlineVariant = kit.outlineVariant,
        error = material.error,
        errorContainer = material.errorContainer,
        onError = material.onError,
        warning = warning,
        success = success,
        // 原始（未重映射）Material scheme 的角色，独立于 accent。
        tertiary = base.tertiary,
        cyan = base.secondary,
        violet = base.tertiary,
        divider = kit.outlineVariant,
        labelPrimary = kit.onSurface,
        labelSecondary = kit.onSurfaceVariant,
        labelTertiary = kit.onSurface.copy(alpha = 0.5f),
        disabledContent = kit.onSurface.copy(alpha = 0.30f),
        disabledButton = kit.onSurface.copy(alpha = 0.38f),
        secondaryButton = kit.container,
        link = kit.accent,
        cardBackground = kit.card,
        backgroundWithCard = kit.background,
    )
}

/**
 * 云莓页面兼容字阶：显式定义字号/行高/字重，不读取 MaterialTheme.typography。
 * 非 COUI 官方字阶（官方见 `CouiTextKind`，共 10 档）；列表行标题/摘要/取值由 Kit `Item`
 * 自己按 ItemTitle(16sp Medium)/ItemSummary(13sp)/ItemValue(14sp) 渲染。
 */
@Composable
fun rememberItosTextStyles(): ItosTextStyles {
    val styles = remember {
        ItosTextStyles(
            displayM = TextStyle(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold),
            headlineM = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
            headlineS = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight(550)),
            headlineXS = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium),
            bodyL = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp, fontWeight = FontWeight.Normal),
            bodyM = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
            bodyS = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
            bodyXS = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
            caption = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp, fontWeight = FontWeight.Normal),
            buttonL = TextStyle(fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            buttonM = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            buttonS = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        )
    }
    return styles
}

/**
 * 把云莓的取色结果（[appSettings] -> Monet Material scheme）映射为 Kit 的
 * [CouiColorScheme]。accent 取云莓自己的 primary，背景/表面/容器沿用 Material 的
 * surface 角色，因此仍跟随 AppSettings 的明暗、种子色、配色风格与 AMOLED 开关。
 * 这是 [CouiMaterial3Style.themeDefaults] 的同一套角色来源（区别是不做 HCT 增强）。
 */
private fun ColorScheme.toItosCouiColorScheme(): CouiColorScheme = CouiColorScheme(
    accent = primary,
    onAccent = onPrimary,
    surface = surface,
    container = surfaceContainerHigh,
    onSurface = onSurface,
    onSurfaceVariant = onSurfaceVariant,
    outlineVariant = outlineVariant,
    accentOnSurface = primary,
    menuSurface = surfaceContainerHigh,
    checkboxAccent = primary,
    menuCheckboxAccent = primary,
    background = background,
    card = surfaceContainerLow,
)

/**
 * 参考 KernelSU-ItosEO `theme/CouiTheme.kt:115-179` 的 `withCouiSurfaces`：
 * 把云莓算出的 Material scheme 再按 COUI 角色重映射一遍。error 取 COUI 的 destructive，
 * surface 系列映射到 Kit 的 card/container/surface，surfaceTint 置透明。
 * primary/secondary/tertiary 与三组 fixed 角色同样按参考 `nativeCouiColorScheme` 重映射：
 * primary/tertiary 取 accentOnSurface，onPrimary/onTertiary 取 onAccent，容器用强调色
 * 12% 叠在 card 上，secondary 取 onSurfaceVariant，fixed 系列取 accent/container/card。
 *
 * 参考 `CouiTheme.kt:63-66`（materialkolor 分支）：Material 的 `background` 与 `surface`
 * 都改用 `surfaceContainer`（AMOLED 下它仍是纯黑），避免页面底色与卡片容器脱节。
 */
private fun ColorScheme.toItosMaterialScheme(dark: Boolean, coui: CouiColorScheme): ColorScheme {
    val card = coui.card.compositeOver(coui.background)
    val errorColor = CouiDialogDefaults.colors(dark).destructive
    val inverse = if (dark) CouiPresets.Light else CouiPresets.Dark
    val accentContainer = coui.accent.copy(alpha = 0.12f).compositeOver(card)
    return copy(
        primary = coui.accentOnSurface,
        onPrimary = coui.onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = coui.onSurface,
        inversePrimary = inverse.accentOnSurface,
        secondary = coui.onSurfaceVariant,
        onSecondary = coui.surface,
        secondaryContainer = coui.container,
        onSecondaryContainer = coui.onSurface,
        tertiary = coui.accentOnSurface,
        onTertiary = coui.onAccent,
        tertiaryContainer = accentContainer,
        onTertiaryContainer = coui.onSurface,
        primaryFixed = accentContainer,
        primaryFixedDim = coui.accent,
        onPrimaryFixed = coui.onSurface,
        onPrimaryFixedVariant = coui.onSurfaceVariant,
        secondaryFixed = coui.container,
        secondaryFixedDim = card,
        onSecondaryFixed = coui.onSurface,
        onSecondaryFixedVariant = coui.onSurfaceVariant,
        tertiaryFixed = accentContainer,
        tertiaryFixedDim = coui.accent,
        onTertiaryFixed = coui.onSurface,
        onTertiaryFixedVariant = coui.onSurfaceVariant,
        background = surfaceContainer,
        onBackground = onSurface,
        surface = surfaceContainer,
        onSurface = onSurface,
        surfaceVariant = surfaceContainerHigh,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = Color.Transparent,
        inverseSurface = inverse.surface,
        inverseOnSurface = inverse.onSurface,
        error = errorColor,
        onError = Color.White,
        errorContainer = errorColor.copy(alpha = 0.12f).compositeOver(card),
        onErrorContainer = errorColor,
        outline = onSurfaceVariant,
        outlineVariant = outlineVariant,
        surfaceDim = background,
        surfaceBright = card,
        surfaceContainerLowest = background,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surfaceContainerHigh,
    )
}

/**
 * 参考 KernelSU-ItosEO `theme/ThemeExt.kt` 的 `ColorScheme.animateAsState()`：
 * 切换明暗、种子色、配色风格或 AMOLED 时，所有 Material 色彩角色用 spring() 渐变。
 */
@Composable
private fun ColorScheme.animateAsState(): ColorScheme {
    @Composable
    fun animateColor(color: Color): Color = animateColorAsState(
        targetValue = color,
        animationSpec = spring(),
        label = "theme_color_animation",
    ).value

    return ColorScheme(
        primary = animateColor(primary),
        onPrimary = animateColor(onPrimary),
        primaryContainer = animateColor(primaryContainer),
        onPrimaryContainer = animateColor(onPrimaryContainer),
        inversePrimary = animateColor(inversePrimary),
        secondary = animateColor(secondary),
        onSecondary = animateColor(onSecondary),
        secondaryContainer = animateColor(secondaryContainer),
        onSecondaryContainer = animateColor(onSecondaryContainer),
        tertiary = animateColor(tertiary),
        onTertiary = animateColor(onTertiary),
        tertiaryContainer = animateColor(tertiaryContainer),
        onTertiaryContainer = animateColor(onTertiaryContainer),
        background = animateColor(background),
        onBackground = animateColor(onBackground),
        surface = animateColor(surface),
        onSurface = animateColor(onSurface),
        surfaceVariant = animateColor(surfaceVariant),
        onSurfaceVariant = animateColor(onSurfaceVariant),
        surfaceTint = animateColor(surfaceTint),
        inverseSurface = animateColor(inverseSurface),
        inverseOnSurface = animateColor(inverseOnSurface),
        error = animateColor(error),
        onError = animateColor(onError),
        errorContainer = animateColor(errorContainer),
        onErrorContainer = animateColor(onErrorContainer),
        outline = animateColor(outline),
        outlineVariant = animateColor(outlineVariant),
        scrim = animateColor(scrim),
        surfaceBright = animateColor(surfaceBright),
        surfaceDim = animateColor(surfaceDim),
        surfaceContainer = animateColor(surfaceContainer),
        surfaceContainerHigh = animateColor(surfaceContainerHigh),
        surfaceContainerHighest = animateColor(surfaceContainerHighest),
        surfaceContainerLow = animateColor(surfaceContainerLow),
        surfaceContainerLowest = animateColor(surfaceContainerLowest),
        primaryFixed = animateColor(primaryFixed),
        primaryFixedDim = animateColor(primaryFixedDim),
        onPrimaryFixed = animateColor(onPrimaryFixed),
        onPrimaryFixedVariant = animateColor(onPrimaryFixedVariant),
        secondaryFixed = animateColor(secondaryFixed),
        secondaryFixedDim = animateColor(secondaryFixedDim),
        onSecondaryFixed = animateColor(onSecondaryFixed),
        onSecondaryFixedVariant = animateColor(onSecondaryFixedVariant),
        tertiaryFixed = animateColor(tertiaryFixed),
        tertiaryFixedDim = animateColor(tertiaryFixedDim),
        onTertiaryFixed = animateColor(onTertiaryFixed),
        onTertiaryFixedVariant = animateColor(onTertiaryFixedVariant),
    )
}

/**
 * Itos COUI theme: 云莓 AppSettings 取色 -> [CouiColorScheme] -> COUI 角色重映射后的
 * MaterialExpressiveTheme（expressive 动效 + COUI 形状档位 + 参考 Typography）+
 * Kit CouiTheme + 窗口 backdrop 源。不嵌套 suqi8 / Miuix 主题。
 *
 * 二轮返工（对齐 ItosEO `CouiTheme.kt`）：
 * - 颜色动画：原始 base scheme 先 `animateAsState()`，COUI/Material 两套角色都由动画后的
 *   颜色派生，切换主题时同步渐变；
 * - 不再手写 `CouiTypography`：Kit 字阶改用默认 `CouiTypography()`（官方值）；
 *   `materialTint` 与 `CouiMaterial3Style.themeDefaults` 一致取 Material 的 surface，
 *   使顶栏按钮等通过 `CouiTheme.materialTintFor(dark)` 拿到染色基准色；
 * - `Coui.initialize(defaultStyle = CouiMaterial3Style())` 已在 YunMeiApp.onCreate 调用，
 *   未显式传主题的 Kit 组件（对话框、菜单、弹窗等）走官方 Material 派生路径。
 */
@Composable
fun ItosTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeColors = rememberAppThemeColors(appSettings)
    val darkTheme = themeColors.darkTheme
    val animatedBaseScheme = themeColors.colorScheme.animateAsState()
    val couiColors = remember(animatedBaseScheme) { animatedBaseScheme.toItosCouiColorScheme() }
    val materialScheme = remember(animatedBaseScheme, darkTheme, couiColors) {
        animatedBaseScheme.toItosMaterialScheme(darkTheme, couiColors)
    }

    MaterialExpressiveTheme(
        colorScheme = materialScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = ItosShapes,
        typography = ItosTypography,
    ) {
        ProvideCouiMenuBackdrop { backdropModifier ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backdropModifier)
                    .background(materialScheme.background),
            ) {
                LaunchedEffect(darkTheme) {
                    val window = (context as? Activity)?.window ?: return@LaunchedEffect
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                CompositionLocalProvider(LocalItosBaseColorScheme provides animatedBaseScheme) {
                    CouiTheme(
                        darkTheme = darkTheme,
                        colorScheme = couiColors,
                        materialTint = materialScheme.surface,
                        content = content,
                    )
                }
            }
        }
    }
}
