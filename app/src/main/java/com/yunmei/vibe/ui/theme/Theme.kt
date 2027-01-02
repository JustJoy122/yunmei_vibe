package com.yunmei.vibe.ui.theme
import com.yunmei.vibe.data.preferences.SettingsPrefs

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosTemplateTheme
import io.github.suqi8.coui.kmp.theme.ThemePaletteStyle as CouiPaletteStyle
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle as MiuixPaletteStyle

enum class ColorMode(val value: Int) {
    SYSTEM(0),
    LIGHT(1),
    DARK(2),
    MONET_SYSTEM(3),
    MONET_LIGHT(4),
    MONET_DARK(5),
    DARK_AMOLED(6);

    companion object {
        fun fromValue(value: Int) = entries.find { it.value == value } ?: SYSTEM
    }

    val isSystem: Boolean get() = value == 0 || value == 3
    val isDark: Boolean get() = value == 2 || value == 5 || value == 6
    val isAmoled: Boolean get() = value == 6
    val isMonet: Boolean get() = value >= 3

    fun toNonMonetMode(): Int = when (this) {
        MONET_SYSTEM -> 0
        MONET_LIGHT -> 1
        MONET_DARK, DARK_AMOLED -> 2
        else -> value
    }

    fun toMonetMode(): Int = when (this) {
        SYSTEM -> 3
        LIGHT -> 4
        DARK -> 5
        else -> value
    }
}

data class AppSettings(
    val colorMode: ColorMode,
    val keyColor: Int,
    val paletteStyle: PaletteStyle,
    val colorSpec: ColorSpec.SpecVersion,
    /** 深色模式下是否使用纯黑背景（AMOLED），独立于深浅色选择的开关。 */
    val amoled: Boolean,
)

/**
 * KernelSU 本体的色板规则（manager/app/src/main/java/me/weishu/kernelsu/ui/theme/Theme.kt）：
 * SPEC_2025 只对部分色板风格成立，其余风格仍按 SPEC_2021 推导，避免与上游取色结果不一致。
 */
val PaletteStyle.supportsSpec2025: Boolean
    get() = this == PaletteStyle.TonalSpot ||
        this == PaletteStyle.Neutral ||
        this == PaletteStyle.Vibrant ||
        this == PaletteStyle.Expressive

fun ColorSpec.SpecVersion.effectiveFor(style: PaletteStyle): ColorSpec.SpecVersion =
    if (this == ColorSpec.SpecVersion.SPEC_2025 && !style.supportsSpec2025) {
        ColorSpec.SpecVersion.SPEC_2021
    } else {
        this
    }

// materialKolor 6.1.0 added palette styles and color specs that Miuix 0.9.4 and COUI 2.3.0
// do not expose yet (for example Cmf and SPEC_2026). The same preference is shared across
// themes, so only offer the common subset in their settings pages and normalize values that
// were saved by the Material theme before handing them to Miuix/COUI.
internal val miuixCouiPaletteStyles: List<PaletteStyle> =
    PaletteStyle.KnownStyles.filter { style ->
        runCatching { MiuixPaletteStyle.valueOf(style.toString()) }.isSuccess &&
            runCatching { CouiPaletteStyle.valueOf(style.toString()) }.isSuccess
    }

internal fun PaletteStyle.toMiuixCouiSupportedOrDefault(): PaletteStyle =
    takeIf { it in miuixCouiPaletteStyles } ?: PaletteStyle.TonalSpot

internal val miuixCouiColorSpecs: List<ColorSpec.SpecVersion> =
    ColorSpec.SpecVersion.entries.filter {
        it == ColorSpec.SpecVersion.SPEC_2021 || it == ColorSpec.SpecVersion.SPEC_2025
    }

internal fun ColorSpec.SpecVersion.toMiuixCouiSupportedOrDefault(): ColorSpec.SpecVersion =
    takeIf { it in miuixCouiColorSpecs } ?: ColorSpec.SpecVersion.SPEC_2021

// Neutral aliases for engines outside the Miuix/COUI-suqi8 pair. They expose the same
// shared preference whitelist without making an Itos page import Miuix-named helpers.
internal val couiSharedPaletteStyles: List<PaletteStyle> get() = miuixCouiPaletteStyles

internal fun PaletteStyle.toCouiSharedSupportedOrDefault(): PaletteStyle =
    toMiuixCouiSupportedOrDefault()

internal val couiSharedColorSpecs: List<ColorSpec.SpecVersion> get() = miuixCouiColorSpecs

internal fun ColorSpec.SpecVersion.toCouiSharedSupportedOrDefault(): ColorSpec.SpecVersion =
    toMiuixCouiSupportedOrDefault()

object ThemeController {
    fun getAppSettings(context: Context): AppSettings {
        val prefs = SettingsPrefs.of(context)
        val uiMode = prefs.getString(SettingsPrefs.UI_MODE, UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
        var colorModeValue = prefs.getInt(SettingsPrefs.COLOR_MODE, ColorMode.SYSTEM.value)

        // Miuix 与 COUI 共用 miuix_monet 这一个「莫奈取色」开关（两套设置页都写它），
        // 因此两套 UI 都要按它归一化 colorMode；Material 由 keyColor == 0 决定动态取色，不走这里。
        if (uiMode == "miuix" || uiMode == "coui") {
            val miuixMonet = prefs.getBoolean(SettingsPrefs.MIUIX_MONET, false)
            val keyColor = prefs.getInt(SettingsPrefs.KEY_COLOR, 0)
            val colorMode = ColorMode.fromValue(colorModeValue)
            // 低版本没有系统动态取色：勾了莫奈但没手选强调色时回落到普通深浅色；
            // 手选了强调色则保留莫奈模式，由莫奈调色器用该强调色作种子生成配色。
            val monetUsable = isDynamicColorSupported || keyColor != 0
            colorModeValue = when {
                !miuixMonet && colorMode.isMonet -> colorMode.toNonMonetMode()
                miuixMonet && !colorMode.isMonet && monetUsable -> colorMode.toMonetMode()
                else -> colorModeValue
            }
        }

        val colorMode = ColorMode.fromValue(colorModeValue)
        val keyColor = prefs.getInt(SettingsPrefs.KEY_COLOR, 0)
        val paletteStyleStr = prefs.getString(SettingsPrefs.COLOR_STYLE, PaletteStyle.TonalSpot.toString())
        // 偏好里可能是旧版本/非法风格名：解析失败时回落默认值（TonalSpot 同时是偏好默认值）。
        val paletteStyle = paletteStyleStr?.let { PaletteStyle.fromNameOrNull(it) } ?: PaletteStyle.TonalSpot
        val colorSpecStr = prefs.getString(SettingsPrefs.COLOR_SPEC, ColorSpec.SpecVersion.Default.name)
        // 同上：默认值取 ColorSpec.SpecVersion.Default（与偏好默认值一致）。
        val colorSpec = runCatching {
            ColorSpec.SpecVersion.valueOf(colorSpecStr ?: ColorSpec.SpecVersion.Default.name)
        }.getOrDefault(ColorSpec.SpecVersion.Default)
        val amoled = prefs.getBoolean(SettingsPrefs.AMOLED, false)

        return AppSettings(colorMode, keyColor, paletteStyle, colorSpec, amoled)
    }
}

@Composable
fun TemplateTheme(
    appSettings: AppSettings? = null,
    uiMode: UiMode = LocalUiMode.current,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val currentAppSettings = appSettings ?: ThemeController.getAppSettings(context)

    when (uiMode) {
        UiMode.Miuix -> MiuixTemplateTheme(
            appSettings = currentAppSettings,
            content = content
        )

        UiMode.Material -> MaterialTemplateTheme(
            appSettings = currentAppSettings,
            content = content
        )

        // 实验分支：COUI 只接管排版与配色，业务层仍走 LocalUiMode 分派；
        // COUI 内部再按 LocalCouiEngine 分到两套互不嵌套的实现库。
        UiMode.Coui -> when (LocalCouiEngine.current) {
            CouiEngine.CouiItos -> ItosTemplateTheme(appSettings = currentAppSettings) { content() }
            // LocalCouiEngine 在 UiMode.Coui 下只会是上面两个值；其余情况兜底走 suqi8。
            CouiEngine.CouiSuqi8, CouiEngine.Material, CouiEngine.Miuix ->
                CouiTemplateTheme(appSettings = currentAppSettings, content = content)
        }
    }
}

@Composable
@ReadOnlyComposable
fun isInDarkTheme(): Boolean {
    return when (LocalColorMode.current) {
        1, 4 -> false  // Force light mode
        2, 5, 6 -> true   // Force dark mode
        else -> isSystemInDarkTheme()  // Follow system (0 or default)
    }
}


val LocalColorMode = staticCompositionLocalOf { 0 }

val LocalEnableBlur = staticCompositionLocalOf { false }

/** 顶栏模糊样式是否为「渐进」：由 MainActivity 依据设置注入，低版本渲染层会再判一次 RuntimeShader。 */
val LocalUseProgressiveBlur = staticCompositionLocalOf { false }

val LocalEnableFloatingBottomBar = staticCompositionLocalOf { false }

val LocalEnableFloatingBottomBarBlur = staticCompositionLocalOf { false }
