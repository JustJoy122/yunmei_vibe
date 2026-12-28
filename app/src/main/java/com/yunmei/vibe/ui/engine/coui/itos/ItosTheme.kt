// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.app.Activity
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.CouiTypography
import com.yunmei.vibe.ui.theme.AppSettings
import com.yunmei.vibe.ui.theme.rememberAppThemeColors

/**
 * Semantic tokens consumed by the Itos page layer.
 *
 * Kit exposes the core ColorOS roles (accent/surface/container/outline). Error and
 * warning roles follow the COUI-Kit role mapping in [toItosMaterialScheme], so the
 * destructive color comes from [CouiDialogDefaults.colors] instead of Monet's error.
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
    val secondaryButton: Color,
    val link: Color,
    val cardBackground: Color,
    val backgroundWithCard: Color,
) {
    val accent: Color get() = primary
}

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
 * Itos 自己的字阶见 [rememberItosTextStyles]，不再从 MaterialTheme.typography 派生。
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
    val dark = CouiTheme.isDark
    return remember(kit, material, dark) { buildItosColorScheme(kit, material, dark) }
}

private fun buildItosColorScheme(
    kit: CouiColorScheme,
    material: ColorScheme,
    dark: Boolean,
): ItosColorScheme = ItosColorScheme(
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
    warning = material.tertiary,
    success = kit.accent,
    tertiary = material.tertiary,
    cyan = material.secondary,
    violet = material.tertiary,
    divider = kit.outlineVariant,
    labelPrimary = kit.onSurface,
    labelSecondary = kit.onSurfaceVariant,
    labelTertiary = kit.onSurface.copy(alpha = 0.5f),
    secondaryButton = kit.container,
    link = kit.accent,
    cardBackground = kit.card,
    backgroundWithCard = kit.background,
)

/**
 * Itos 字阶：显式定义字号/行高/字重，不读取 MaterialTheme.typography 的派生值。
 * bodyLarge 取参考 `theme/Type.kt` 的 16sp / 24sp / 0.5sp；列表行标题/摘要使用
 * COUI 语义字阶（ItemTitle 16sp Medium、ItemSummary 13sp）由 Kit `Item` 自己渲染。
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
        background = background,
        onBackground = onSurface,
        surface = surface,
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
 * ItosCOUI theme: 云莓 AppSettings 取色 -> [CouiColorScheme] -> COUI 角色重映射后的
 * MaterialExpressiveTheme（expressive 动效 + COUI 形状档位 + 参考 Typography）+
 * Kit CouiTheme + 窗口 backdrop 源。不嵌套 suqi8 / Miuix 主题。
 */
@Composable
fun ItosTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeColors = rememberAppThemeColors(appSettings)
    val baseScheme = themeColors.colorScheme
    val darkTheme = themeColors.darkTheme
    val couiColors = remember(baseScheme) { baseScheme.toItosCouiColorScheme() }
    val materialScheme = remember(baseScheme, darkTheme, couiColors) { baseScheme.toItosMaterialScheme(darkTheme, couiColors) }
    val textStyles = rememberItosTextStyles()
    // 参考 CouiMaterial3Style.themeDefaults：Kit 的 body/label/menuItem 与对话框字体族都从宿主字阶派生。
    val couiTypography = remember {
        CouiTypography(
            body = textStyles.bodyM,
            label = textStyles.bodyXS,
            menuItem = textStyles.buttonM,
            chipLabelFontFamily = FontFamily.Default,
            dialogTitleFontFamily = FontFamily.Default,
            dialogMessageFontFamily = FontFamily.Default,
            dialogButtonFontFamily = FontFamily.Default,
            dialogInputFontFamily = FontFamily.Default,
            dialogCounterFontFamily = FontFamily.Default,
        )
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
                CouiTheme(
                    darkTheme = darkTheme,
                    colorScheme = couiColors,
                    typography = couiTypography,
                    content = content,
                )
            }
        }
    }
}
