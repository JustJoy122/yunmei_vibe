// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.CouiTypography
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * COUI-Kit 模板主题。
 *
 * 配色不再由 Kit 自己推导，而是与 Material / Miuix 共用 [rememberAppThemeColors] 的结果：
 * Material 配色是唯一来源，Miuix 通过 [mappedFrom] 映射同一份 scheme，COUI-Kit 则通过
 * [toCouiKitColorScheme] 映射同一份 scheme。三层嵌套的顺序与 [CouiTemplateTheme] 一致：
 * 页面里仍会复用 Material（发送日志面板、头像菜单等）与 Miuix 组件，不铺这两层它们会落回默认浅色。
 *
 * 状态栏 / 导航栏的图标明暗跟随 [AppThemeColors.darkTheme]。
 */
@Composable
fun CouiKitTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeColors = rememberAppThemeColors(appSettings)
    val scheme = themeColors.colorScheme
    val darkTheme = themeColors.darkTheme

    val couiColors = remember(scheme) { scheme.toCouiKitColorScheme() }
    val couiTypography = remember { CouiTypography() }
    val miuixColors = remember(scheme, darkTheme) {
        val base = if (darkTheme) miuixDarkColorScheme() else miuixLightColorScheme()
        base.mappedFrom(scheme)
    }

    // Some migrated pages still read suqi8 tokens for non-Common components. Keep that provider
    // available as a visual fallback while Kit components render with the nested Kit theme.
    CouiTemplateTheme(appSettings) {
        MaterialTheme(colorScheme = scheme) {
            MiuixTheme(colors = miuixColors) {
                CouiTheme(
                    darkTheme = darkTheme,
                    colorScheme = couiColors,
                    typography = couiTypography,
                ) {
                    LaunchedEffect(darkTheme) {
                        val window = (context as? Activity)?.window ?: return@LaunchedEffect
                        WindowInsetsControllerCompat(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !darkTheme
                            isAppearanceLightNavigationBars = !darkTheme
                        }
                    }
                    content()
                }
            }
        }
    }
}

/**
 * 把 Material [ColorScheme] 映射成 COUI-Kit 的 [CouiColorScheme]。
 *
 * 按 [CouiColorScheme] 构造器显式给出全部公开角色（`controlAccentOverride` 是私有构造参数，
 * 不传时 `controlAccent` 自动回落到 [CouiColorScheme.accent]）：
 * - accent 家族取 primary / onPrimary；`accentOnSurface`、`checkboxAccent`、`menuCheckboxAccent`
 *   跟随 primary，与 COUI 深色预设里强调文字取更亮的强调色一致；
 * - 顶层容器（`container` / `menuSurface`）取 `surfaceContainerHigh`，列表卡片 `card` 取
 *   `surfaceContainerLow`，页面底色 `background` 取 Material 的 `background`；
 * - 描边与次要文字取 `outlineVariant`、`onSurfaceVariant`。
 */
private fun ColorScheme.toCouiKitColorScheme(): CouiColorScheme = CouiColorScheme(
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
