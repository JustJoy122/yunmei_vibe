package com.yunmei.vibe.ui.screen.subsettings

import com.yunmei.vibe.ui.navigation.safePop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.settings.VisualAndThemeItos
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.theme.ColorMode
import com.yunmei.vibe.ui.viewmodel.SettingsViewModel

/**
 * 「视觉与主题」二级页。
 *
 * 两组：主题配色（界面风格 / 取色 / 深色模式 / AMOLED / 色彩风格 / 色彩标准）、
 * 界面材质与尺寸（页面缩放 / 模糊 / 模糊样式 / 悬浮底栏 / 液态玻璃）。
 * 手势类设置已迁至「交互与手势」，本页不再包含预测性返回与页面切换手势。
 */
@Composable
fun VisualAndThemeScreen() {
    val navigator = LocalNavigator.current
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val currentPaletteStyle = PaletteStyle.fromNameOrNull(uiState.colorStyle) ?: PaletteStyle.TonalSpot
    val currentColorSpec = runCatching { ColorSpec.SpecVersion.valueOf(uiState.colorSpec) }
        .getOrDefault(ColorSpec.SpecVersion.SPEC_2021)

    val state = VisualAndThemeUiState(
        uiState = uiState,
        currentColorMode = ColorMode.fromValue(uiState.themeMode),
        currentPaletteStyle = currentPaletteStyle,
        currentColorSpec = currentColorSpec,
    )

    // dropUnlessResumed 本身是 @Composable，不能放进 remember 块内：先取出再作为 key 传入。
    val onBack = navigator.safePop()
    val actions = remember(viewModel, onBack) {
        VisualAndThemeActions(
            onBack = onBack,
            onSetUiModeIndex = { index ->
                viewModel.setUiMode(
                    when (index) {
                        0 -> UiMode.Miuix.value
                        1 -> UiMode.Material.value
                        else -> UiMode.Coui.value
                    }
                )
            },
            onSetCouiLibrary = viewModel::setCouiLibrary,
            onSetThemeMode = viewModel::setThemeMode,
            onSetColorMode = viewModel::setColorMode,
            onSetMiuixMonet = viewModel::setMiuixMonet,
            onSetAmoled = viewModel::setAmoled,
            onSetCouiDarkStyle = viewModel::setCouiDarkStyle,
            onSetKeyColor = viewModel::setKeyColor,
            onSetColorStyle = viewModel::setColorStyle,
            onSetColorSpec = viewModel::setColorSpec,
            onSetEnableBlur = viewModel::setEnableBlur,
            onSetBlurStyle = viewModel::setBlurStyle,
            onSetEnableFloatingBottomBar = viewModel::setEnableFloatingBottomBar,
            onSetEnableFloatingBottomBarBlur = viewModel::setEnableFloatingBottomBarBlur,
            onSetPageScale = viewModel::setPageScale,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> VisualAndThemeMiuix(state, actions)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            VisualAndThemeItos(state, actions)
        } else {
            VisualAndThemeCoui(state, actions)
        }
        else -> VisualAndThemeMaterial(state, actions)
    }
}
