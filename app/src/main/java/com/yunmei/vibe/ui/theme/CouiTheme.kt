/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 主题分支（实验）。
 *
 * COUI 的根主题：不再自己算颜色，而是把云莓的设置交给官方的 ThemeController，
 * 由 COUI 内部用 colorsFromSeed / platformDynamicColors 产出整套 Colors。
 * 这样强调色、莫奈取色、深浅模式、配色风格与色彩标准都由库负责，
 * 云莓只提供「模式 / 种子色 / 色板 / 标准」四个参数。
 */

package com.yunmei.vibe.ui.theme

import android.app.Activity
import android.content.SharedPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.dynamiccolor.ColorSpec
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.data.repository.SettingsRepository
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUIThemeColor
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode as CouiColorSchemeMode
import io.github.suqi8.coui.kmp.theme.Colors as CouiColors
import io.github.suqi8.coui.kmp.theme.DarkStyle as CouiDarkStyle
import io.github.suqi8.coui.kmp.theme.ThemeColorSpec as CouiColorSpec
import io.github.suqi8.coui.kmp.theme.ThemeController as CouiThemeController
import io.github.suqi8.coui.kmp.theme.ThemePaletteStyle as CouiPaletteStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * 云莓的 [ColorMode] 映射到 COUI 的 [CouiColorSchemeMode]。
 *
 * 莫奈开关由 `colorMode.isMonet` 决定，不再一律走 Monet 分支：
 * - 开：Monet*，深浅由档位决定，色源由 [toCouiKeyColor] 决定（`keyColor == 0` 时库回落到
 *   `platformDynamicColors` 读壁纸取色，有种子色则按种子色推导）；
 * - 关：System / Light / Dark 静态色板，强调色由 [toCouiThemeColor] 交给 `withThemeColor`。
 *
 * 与 Miuix 的「莫奈取色」开关、Material 的 `dynamicColor = keyColor == 0` 语义对齐。
 */
internal fun AppSettings.toCouiColorSchemeMode(): CouiColorSchemeMode = when {
    colorMode.isMonet -> when {
        colorMode == ColorMode.MONET_LIGHT -> CouiColorSchemeMode.MonetLight
        colorMode.isDark -> CouiColorSchemeMode.MonetDark
        else -> CouiColorSchemeMode.MonetSystem
    }
    colorMode == ColorMode.LIGHT -> CouiColorSchemeMode.Light
    colorMode.isDark -> CouiColorSchemeMode.Dark
    else -> CouiColorSchemeMode.System
}

/**
 * 给 controller 的 [CouiThemeController.isDark]：`null` 表示跟随系统。
 */
internal fun AppSettings.toCouiIsDark(): Boolean? = when (colorMode) {
    ColorMode.SYSTEM, ColorMode.MONET_SYSTEM -> null
    ColorMode.LIGHT, ColorMode.MONET_LIGHT -> false
    ColorMode.DARK, ColorMode.DARK_AMOLED, ColorMode.MONET_DARK -> true
}

/**
 * 种子色：用户手选了强调色就给，`0`（默认 / 跟随壁纸）交给库去读系统取色。
 */
internal fun AppSettings.toCouiKeyColor(): Color? =
    if (keyColor != 0) Color(keyColor) else null

/**
 * 静态色板的强调色家族（莫奈关闭时生效）。
 *
 * `ThemeController` 的注释写明 [CouiThemeController.themeColor] 只在 System / Light / Dark
 * 三个静态模式下叠加（`withThemeColor`），Monet* 模式忽略它；这里与 [toCouiKeyColor] 同源，
 * 用户手选了强调色才给，`0` 时返回 null 走 COUI 自带蓝色家族。
 */
internal fun AppSettings.toCouiThemeColor(): COUIThemeColor? =
    if (keyColor != 0) COUIThemeColor.fromColor(Color(keyColor)) else null

/**
 * 色板风格：两边枚举名一一对应（TonalSpot / Neutral / Vibrant / …），
 * 用名字映射即可；未知名字回落到 TonalSpot。
 */
internal fun AppSettings.toCouiPaletteStyle(): CouiPaletteStyle =
    runCatching { CouiPaletteStyle.valueOf(paletteStyle.toMiuixCouiSupportedOrDefault().toString()) }
        .getOrDefault(CouiPaletteStyle.TonalSpot)

/**
 * COUI 深色模式档位映射：官方 `DarkStyle` 枚举 Enhanced / Medium / Gentle 分别对应
 * 增强 / 适中 / 柔和；`null`（自动）与任何未知值都返回 `null`，交给官方按系统设置处理。
 * 该档位只作用于深色配色，浅色模式下 COUI 内部不会抬升背景。
 */
internal fun String?.toCouiDarkStyle(): CouiDarkStyle? = when (this) {
    SettingsRepository.COUI_DARK_STYLE_ENHANCED -> CouiDarkStyle.Enhanced
    SettingsRepository.COUI_DARK_STYLE_MEDIUM -> CouiDarkStyle.Medium
    SettingsRepository.COUI_DARK_STYLE_GENTLE -> CouiDarkStyle.Gentle
    else -> null
}

/**
 * 色彩标准：沿用云莓既有规则——Spec2025 只对部分色板成立，其余降级 Spec2021。
 */
internal fun AppSettings.toCouiColorSpec(): CouiColorSpec {
    val effective = colorSpec.toMiuixCouiSupportedOrDefault()
        .effectiveFor(paletteStyle.toMiuixCouiSupportedOrDefault())
    return if (effective == ColorSpec.SpecVersion.SPEC_2025) {
        CouiColorSpec.Spec2025
    } else {
        CouiColorSpec.Spec2021
    }
}

/**
 * COUI 的 [CouiColors] 反向映射出一份 Material [ColorScheme]。
 *
 * 只映射云莓仍在使用的少量 Material 组件（发送日志面板、头像选择面板、Snackbar、
 * 以及首页里未迁移的 Material 实现）需要的角色，其余角色保留 Material 默认值。
 * 页面底色不在这里决定 —— 由 COUI `Scaffold` 的 `backgroundWithCard` 提供。
 */
private fun CouiColors.toMaterialScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = secondaryContainer,
        onPrimaryContainer = labelPrimary,
        inversePrimary = secondaryContainer,
        secondary = secondary,
        onSecondary = labelPrimary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = labelPrimary,
        tertiary = secondary,
        onTertiary = labelPrimary,
        tertiaryContainer = secondaryContainer,
        onTertiaryContainer = labelPrimary,
        error = error,
        onError = onError,
        errorContainer = errorTextBg,
        onErrorContainer = error,
        background = background,
        onBackground = labelPrimary,
        surface = surface,
        onSurface = labelPrimary,
        surfaceVariant = containerSolid,
        onSurfaceVariant = labelSecondary,
        surfaceTint = primary,
        inverseSurface = labelPrimary,
        inverseOnSurface = background,
        surfaceDim = background,
        surfaceContainerLowest = background,
        surfaceContainerLow = backgroundWithCard,
        surfaceContainer = card,
        surfaceContainerHigh = cardPressed,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceBright = surface,
        outline = outline,
        outlineVariant = divider,
        scrim = mask,
    )
}

/**
 * COUI 主题入口。
 *
 * 三层嵌套的顺序保持不变，原因：COUI 模式下仍有页面/组件复用另外两套实现
 * （底栏与侧栏走 Miuix，发送日志面板与头像菜单走 Material），
 * 若不铺这两层，它们会落回各自的默认浅色。
 *
 * COUI 深色档位（[SettingsPrefs.COUI_DARK_STYLE]）不走 `AppSettings`，这里直接监听同一个
 * `settings` SharedPreferences：注册在 [DisposableEffect] 里、离开组合时注销，修改后立即更新
 * 状态并重建 controller，主题即时生效。只接受 `COUI_DARK_STYLE_VALUES` 中的枚举名，其余（含
 * 旧版本遗留的非法值）读作自动（`null`）；自动时由官方 `ThemeController` 跟随系统深色设置。
 *
 * @param appSettings 云莓当前的外观设置，只在它变化时重建 [CouiThemeController]。
 */
@Composable
fun CouiTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { SettingsPrefs.of(context) }
    var couiDarkStyle by remember(prefs) {
        mutableStateOf(
            prefs.getString(SettingsPrefs.COUI_DARK_STYLE, null)
                ?.takeIf { it in SettingsRepository.COUI_DARK_STYLE_VALUES }
        )
    }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
            if (key == null || key == SettingsPrefs.COUI_DARK_STYLE) {
                couiDarkStyle = shared.getString(SettingsPrefs.COUI_DARK_STYLE, null)
                    ?.takeIf { it in SettingsRepository.COUI_DARK_STYLE_VALUES }
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val controller = remember(appSettings, couiDarkStyle) {
        CouiThemeController(
            colorSchemeMode = appSettings.toCouiColorSchemeMode(),
            keyColor = appSettings.toCouiKeyColor(),
            colorSpec = appSettings.toCouiColorSpec(),
            paletteStyle = appSettings.toCouiPaletteStyle(),
            isDark = appSettings.toCouiIsDark(),
            themeColor = appSettings.toCouiThemeColor(),
            darkStyle = couiDarkStyle.toCouiDarkStyle(),
        )
    }
    val isDark = appSettings.toCouiIsDark() ?: isSystemInDarkTheme()
    val couiColors = controller.currentColors()
    val materialScheme = remember(couiColors, isDark) { couiColors.toMaterialScheme(isDark) }
    val miuixColors = remember(materialScheme, isDark) {
        val base = if (isDark) miuixDarkColorScheme() else miuixLightColorScheme()
        base.mappedFrom(materialScheme)
    }

    MaterialTheme(colorScheme = materialScheme) {
        MiuixTheme(colors = miuixColors) {
            COUITheme(
                controller = controller,
                content = {
                    LaunchedEffect(isDark) {
                        val window = (context as? Activity)?.window ?: return@LaunchedEffect
                        WindowInsetsControllerCompat(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !isDark
                            isAppearanceLightNavigationBars = !isDark
                        }
                    }
                    content()
                },
            )
        }
    }
}
