package com.yunmei.vibe.ui.theme

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.rememberDynamicColorScheme
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

@SuppressLint("NewApi")
@Composable
fun MiuixTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    // AMOLED：独立的 amoled 开关与历史遗留的 DARK_AMOLED 模式等价；Miuix 侧只压黑中性面族（参考 InstallerX）。
    val amoledMode = darkTheme && (appSettings.amoled || appSettings.colorMode.isAmoled)
    // Miuix exposes fewer palette styles/specs than materialKolor 6.1.0; keep the preview,
    // custom colors and controller on the same supported subset when the shared preference
    // was written by the Material theme.
    val colorStyle = appSettings.paletteStyle.toMiuixCouiSupportedOrDefault()
    val colorSpec = appSettings.colorSpec.toMiuixCouiSupportedOrDefault()

    val miuixPaletteStyle = try {
        ThemePaletteStyle.valueOf(colorStyle.toString())
    } catch (_: Exception) {
        ThemePaletteStyle.TonalSpot
    }

    val miuixColorSpec = if (colorSpec.effectiveFor(colorStyle) == ColorSpec.SpecVersion.SPEC_2025) {
        ThemeColorSpec.Spec2025
    } else {
        ThemeColorSpec.Spec2021
    }

    // materialKolor 6.1.0（COUI 2.3.0 的传递依赖）与 Miuix 0.9.4 的旧 scheme.DynamicScheme
    // 不兼容。Miuix 的 ThemeController 在 Monet 分支（含 platformDynamicColors 的系统调色板
    // 与低版本回退）仍可能调用旧 colorsFromSeed，因此这里完全绕开库内动态取色：
    // 用 material-kolor-material3 推导明暗两套 MD3 配色并映射覆盖，ThemeController 只走
    // System / Light / Dark 静态分支。未开启莫奈且未手选强调色时沿用 Miuix 默认色板。
    val dynamicByMonet = appSettings.colorMode.isMonet && isDynamicColorSupported
    val lightSeed: Color? = when {
        appSettings.keyColor != 0 -> Color(appSettings.keyColor)
        dynamicByMonet -> dynamicBaseColorScheme(context, false).primary
        else -> null
    }
    val darkSeed: Color? = when {
        appSettings.keyColor != 0 -> Color(appSettings.keyColor)
        dynamicByMonet -> dynamicBaseColorScheme(context, true).primary
        else -> null
    }
    val seedLightScheme: ColorScheme? = lightSeed?.let { seed ->
        rememberDynamicColorScheme(
            seedColor = seed,
            isDark = false,
            isAmoled = false,
            style = colorStyle,
            specVersion = colorSpec.effectiveFor(colorStyle),
        )
    }
    val seedDarkScheme: ColorScheme? = darkSeed?.let { seed ->
        rememberDynamicColorScheme(
            seedColor = seed,
            isDark = true,
            isAmoled = amoledMode,
            style = colorStyle,
            specVersion = colorSpec.effectiveFor(colorStyle),
        )
    }
    val customLightColors = seedLightScheme?.let { scheme ->
        remember(scheme) { lightColorScheme().mappedFrom(scheme) }
    }
    val customDarkColors = seedDarkScheme?.let { scheme ->
        remember(scheme) { darkColorScheme().mappedFrom(scheme) }
    }

    val controller = remember(
        appSettings.colorMode,
        appSettings.keyColor,
        amoledMode,
        darkTheme,
        miuixPaletteStyle,
        miuixColorSpec,
        customLightColors,
        customDarkColors,
    ) {
        ThemeController(
            when {
                customLightColors != null && customDarkColors != null ->
                    if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light
                appSettings.colorMode == ColorMode.SYSTEM -> ColorSchemeMode.System
                appSettings.colorMode == ColorMode.LIGHT -> ColorSchemeMode.Light
                else -> if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light
            },
            lightColors = customLightColors ?: lightColorScheme(),
            darkColors = customDarkColors ?: darkColorScheme(),
            keyColor = null,
            isDark = darkTheme,
            paletteStyle = miuixPaletteStyle,
            colorSpec = miuixColorSpec,
        )
    }

    MiuixTheme(
        controller = controller,
        content = {
            LaunchedEffect(darkTheme) {
                val window = (context as? Activity)?.window ?: return@LaunchedEffect
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            // AMOLED 深色下把中性面族压黑：Miuix 的 Colors 由 ThemeController 生成，
            // 库内没有 isAmoled 参数，这里照 InstallerX 的做法在外层再套一层 colors 覆盖。
            val colors = MiuixTheme.colorScheme
            MiuixTheme(colors = if (amoledMode) colors.amoledBlackened() else colors) {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                ) {
                    content()
                }
            }
        },
    )
}

/**
 * 把 material-kolor 推导出的 MD3 配色映射到 Miuix 的 [Colors]。
 *
 * 只覆盖与品牌色相关的角色，其余（禁用态、滑杆、窗口遮罩等）沿用默认色板的取值，
 * 避免低版本覆盖了强调色却在禁用态/对比度上出现新的问题。
 */
internal fun Colors.mappedFrom(colorScheme: ColorScheme): Colors = copy(
    primary = colorScheme.primary,
    onPrimary = colorScheme.onPrimary,
    primaryVariant = colorScheme.primaryContainer,
    onPrimaryVariant = colorScheme.onPrimaryContainer,
    primaryContainer = colorScheme.primaryContainer,
    onPrimaryContainer = colorScheme.onPrimaryContainer,
    secondary = colorScheme.secondary,
    onSecondary = colorScheme.onSecondary,
    secondaryVariant = colorScheme.secondaryContainer,
    onSecondaryVariant = colorScheme.onSecondaryContainer,
    secondaryContainer = colorScheme.secondaryContainer,
    onSecondaryContainer = colorScheme.onSecondaryContainer,
    tertiaryContainer = colorScheme.tertiaryContainer,
    onTertiaryContainer = colorScheme.onTertiaryContainer,
    error = colorScheme.error,
    onError = colorScheme.onError,
    errorContainer = colorScheme.errorContainer,
    onErrorContainer = colorScheme.onErrorContainer,
    background = colorScheme.background,
    onBackground = colorScheme.onBackground,
    onBackgroundVariant = colorScheme.onSurfaceVariant,
    surface = colorScheme.surface,
    onSurface = colorScheme.onSurface,
    surfaceVariant = colorScheme.surfaceVariant,
    onSurfaceSecondary = colorScheme.onSurface.copy(alpha = 0.8f).compositeOver(colorScheme.surface),
    onSurfaceVariantSummary = colorScheme.onSurfaceVariant,
    onSurfaceVariantActions = colorScheme.onSurfaceVariant,
    surfaceContainer = colorScheme.surfaceContainer,
    onSurfaceContainer = colorScheme.onSurface,
    onSurfaceContainerVariant = colorScheme.onSurfaceVariant,
    surfaceContainerHigh = colorScheme.surfaceContainerHigh,
    onSurfaceContainerHigh = colorScheme.onSurface.copy(alpha = 0.8f).compositeOver(colorScheme.surfaceContainerHigh),
    surfaceContainerHighest = colorScheme.surfaceContainerHighest,
    onSurfaceContainerHighest = colorScheme.onSurface,
    outline = colorScheme.outline,
    dividerLine = colorScheme.outlineVariant,
)


/**
 * 把 Miuix 的中性「面族」压成纯黑（AMOLED）。
 *
 * 对齐 InstallerX `ui/theme/InstallerTheme.kt:163` 的 `colors.copy(surface = Color.Black)` 思路，
 * 但本项目页面底色用 `surfaceContainer`、卡片用 `surfaceContainerHigh`，故一并覆盖。
 */
private fun Colors.amoledBlackened(): Colors = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainer = Color.Black,
    surfaceContainerHigh = Color.Black,
    surfaceContainerHighest = Color.Black,
)
