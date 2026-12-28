// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.CouiTypography
import com.yunmei.vibe.ui.theme.AppSettings
import com.yunmei.vibe.ui.theme.rememberAppThemeColors

/**
 * Semantic tokens consumed by the Itos page layer.
 *
 * Kit exposes the core ColorOS roles (accent/surface/container/outline). Error,
 * warning and secondary roles are derived from the Material scheme that backs
 * both themes, so no RGB literals live here.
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

@Composable
fun rememberItosColorScheme(): ItosColorScheme {
    val kit = CouiTheme.colorScheme
    val material = MaterialTheme.colorScheme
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

@Composable
fun rememberItosTextStyles(): ItosTextStyles {
    val typography = MaterialTheme.typography
    return remember(typography) {
        ItosTextStyles(
            displayM = typography.headlineLarge.copy(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold),
            headlineM = typography.headlineMedium,
            headlineS = typography.headlineSmall,
            headlineXS = typography.titleLarge,
            bodyL = typography.bodyLarge,
            bodyM = typography.bodyMedium,
            bodyS = typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            bodyXS = typography.bodySmall,
            caption = typography.labelSmall,
            buttonL = typography.labelLarge,
            buttonM = typography.labelMedium,
            buttonS = typography.labelSmall,
        )
    }
}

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
 * ItosCOUI theme: Material color calculation (shared source of truth) -> Kit
 * theme -> window backdrop source. Deliberately never nests suqi8 or Miuix
 * theme providers; Kit presenters use the backdrop exposed here.
 */
@Composable
fun ItosTemplateTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeColors = rememberAppThemeColors(appSettings)
    val scheme = themeColors.colorScheme
    val darkTheme = themeColors.darkTheme
    val couiColors = remember(scheme) { scheme.toItosCouiColorScheme() }
    val couiTypography = remember { CouiTypography() }

    ProvideCouiMenuBackdrop { backdropModifier ->
        MaterialTheme(colorScheme = scheme) {
            CouiTheme(
                darkTheme = darkTheme,
                colorScheme = couiColors,
                typography = couiTypography,
            ) {
                Box(modifier = Modifier.fillMaxSize().then(backdropModifier)) {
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
