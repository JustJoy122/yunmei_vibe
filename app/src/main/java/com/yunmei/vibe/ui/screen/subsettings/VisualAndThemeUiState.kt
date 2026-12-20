package com.yunmei.vibe.ui.screen.subsettings

import androidx.compose.runtime.Immutable
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.yunmei.vibe.ui.screen.settings.SettingsUiState
import com.yunmei.vibe.ui.theme.ColorMode

/** 「视觉与主题」二级页状态：主题、取色与界面材质/尺寸。 */
@Immutable
data class VisualAndThemeUiState(
    val uiState: SettingsUiState,
    val currentColorMode: ColorMode,
    val currentPaletteStyle: PaletteStyle,
    val currentColorSpec: ColorSpec.SpecVersion,
)

@Immutable
data class VisualAndThemeActions(
    val onBack: () -> Unit,
    val onSetUiModeIndex: (Int) -> Unit,
    /** COUI 实现引擎：`suqi8`（默认）或 `itos`；旧值 `coui_kit` 读取时回退 `suqi8`。 */
    val onSetCouiLibrary: (String) -> Unit,
    val onSetThemeMode: (Int) -> Unit,
    val onSetColorMode: (ColorMode) -> Unit,
    val onSetMiuixMonet: (Boolean) -> Unit,
    val onSetAmoled: (Boolean) -> Unit,
    /** COUI 深色模式档位（Enhanced / Medium / Gentle）；`null` 表示自动跟随系统。 */
    val onSetCouiDarkStyle: (String?) -> Unit,
    val onSetKeyColor: (Int) -> Unit,
    val onSetColorStyle: (String) -> Unit,
    val onSetColorSpec: (String) -> Unit,
    val onSetEnableBlur: (Boolean) -> Unit,
    val onSetBlurStyle: (String) -> Unit,
    val onSetEnableFloatingBottomBar: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBarBlur: (Boolean) -> Unit,
    val onSetPageScale: (Float) -> Unit,
)
