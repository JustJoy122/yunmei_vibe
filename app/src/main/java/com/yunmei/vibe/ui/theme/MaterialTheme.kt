package com.yunmei.vibe.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.material3.ColorScheme
import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.material3.rememberDynamicColorScheme

/** 主题计算结果的轻量载体：Material 与 COUI 共用同一套配色与深浅判定。 */
@Immutable
data class AppThemeColors(
    val colorScheme: ColorScheme,
    val darkTheme: Boolean,
)

/**
 * 计算当前偏好对应的 Material 配色。Material 主题直接使用它，COUI 主题把它映射成
 * COUI 的 Colors —— 两条渲染路径因此共享同一个种子色 / 深浅 / 色彩风格，不会各算一套。
 */
@SuppressLint("NewApi")
@Composable
fun rememberAppThemeColors(appSettings: AppSettings): AppThemeColors {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    // AMOLED：独立的 amoled 开关与历史遗留的 DARK_AMOLED 模式等价。
    val amoledMode = darkTheme && (appSettings.amoled || appSettings.colorMode.isAmoled)
    val dynamicColor = appSettings.keyColor == 0
    val colorStyle = appSettings.paletteStyle
    val colorSpec = appSettings.colorSpec

    val colorScheme = key(darkTheme, amoledMode, appSettings.keyColor, colorStyle, colorSpec) {
        if (dynamicColor) {
            // 系统取色只需按深浅色读一次：原先每次重组都重读系统取色资源，属无谓开销。
            val baseScheme = remember(context, darkTheme) {
                dynamicBaseColorScheme(context, darkTheme)
            }
            rememberDynamicColorScheme(
                seedColor = Color.Unspecified,
                isDark = darkTheme,
                isAmoled = amoledMode,
                style = colorStyle,
                specVersion = colorSpec.effectiveFor(colorStyle),
                primary = baseScheme.primary,
                secondary = baseScheme.secondary,
                tertiary = baseScheme.tertiary,
                neutral = baseScheme.surface,
                neutralVariant = baseScheme.surfaceVariant,
                error = baseScheme.error
            )
        } else {
            rememberDynamicColorScheme(
                seedColor = Color(appSettings.keyColor),
                isDark = darkTheme,
                isAmoled = amoledMode,
                style = colorStyle,
                specVersion = colorSpec.effectiveFor(colorStyle),
            )
        }.amoledBackground(amoledMode)
    }

    return AppThemeColors(colorScheme = colorScheme, darkTheme = darkTheme)
}

@SuppressLint("NewApi")
@Composable
fun MaterialTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val themeColors = rememberAppThemeColors(appSettings)
    val colorScheme = themeColors.colorScheme
    val darkTheme = themeColors.darkTheme

    LaunchedEffect(darkTheme) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
