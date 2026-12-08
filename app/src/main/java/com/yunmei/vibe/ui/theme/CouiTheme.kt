/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 主题分支（实验）。
 *
 * COUI 的根主题：把「云莓自己算出来的 Material 配色」映射进 COUI 的 Colors，
 * 这样强调色、莫奈取色、深浅模式与色彩风格在三条渲染路径上是同一套来源，
 * 不会出现「首页是蓝的、二级页是 COUI 默认蓝、深色模式不生效」这类分叉。
 */

package com.yunmei.vibe.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.Colors
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * 把 [ColorScheme] 映射为 COUI 的 [Colors]。
 *
 * 只映射云莓实际用到的角色：强调色、错误色、页面/卡片底色、三档文字色、分隔线与按钮底色。
 * COUI 内建的那批固定语义色（红/橙/紫等）保持它自己的默认值，不强行覆盖。
 */
private fun ColorScheme.toCouiColors(darkTheme: Boolean): Colors {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        error = error,
        onError = onError,
        background = surface,
        surface = surface,
        backgroundWithCard = surface,
        card = surfaceContainer,
        cardBackground = surfaceContainer,
        cardPressed = surfaceContainerHigh,
        bar = surfaceContainer,
        bottomBar = surfaceContainer,
        secondaryButton = surfaceContainerHigh,
        sliderBackground = surfaceVariant,
        containerSolid = surfaceContainerHigh,
        fillSolid = surfaceContainerHigh,
        labelPrimary = onBackground,
        labelSecondary = onSurfaceVariant,
        labelTertiary = outline,
        divider = outlineVariant,
        outline = outline,
        isDark = darkTheme,
    )
}

/**
 * COUI 主题入口。
 *
 * 与 [MaterialTemplateTheme] 共用 [rememberAppThemeColors]，因此：
 * - 选了强调色 / 莫奈取色 → COUI 的主色与卡片底色同步变化；
 * - 切深色 → [Colors.isDark] 与整套底色同时切换；
 * - AMOLED → 页面底色沿用 Material 侧的纯黑结果。
 *
 * 同时把 Material 与 Miuix 两套主题一起铺上同一份配色：COUI 分支里仍有页面复用
 * Material 实现（首页），底栏与侧栏复用 Miuix 实现，若不铺这两层，它们会落到
 * 各自的默认浅色上（表现为「底栏是日间样式、没有取色」）。
 */
@Composable
fun CouiTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val theme = rememberAppThemeColors(appSettings)
    val colors = remember(theme.colorScheme, theme.darkTheme) {
        theme.colorScheme.toCouiColors(theme.darkTheme)
    }
    val miuixColors = remember(theme.colorScheme, theme.darkTheme) {
        val base = if (theme.darkTheme) miuixDarkColorScheme() else miuixLightColorScheme()
        base.mappedFrom(theme.colorScheme)
    }
    val context = LocalContext.current

    MaterialTheme(colorScheme = theme.colorScheme) {
        MiuixTheme(colors = miuixColors) {
            COUITheme(
                colors = colors,
                content = {
                    LaunchedEffect(theme.darkTheme) {
                        val window = (context as? Activity)?.window ?: return@LaunchedEffect
                        WindowInsetsControllerCompat(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !theme.darkTheme
                            isAppearanceLightNavigationBars = !theme.darkTheme
                        }
                    }
                    content()
                },
            )
        }
    }
}
