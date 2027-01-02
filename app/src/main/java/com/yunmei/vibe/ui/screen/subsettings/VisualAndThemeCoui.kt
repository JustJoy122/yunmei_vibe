/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 「视觉与主题」二级页 —— COUI 实现。
 *
 * 与 Material / Miuix 两版共用同一份状态与 Actions，差异只在渲染层：
 *  - 骨架走 CouiScreenTemplate（Scaffold + topBar 插槽），分组走 AppCard；
 *  - 开关、下拉、滑块走 AppSettingItem / AppDropdown / AppSlider；
 *  - 预览卡与取色色板复用 VisualAndThemeMaterial 里已验证的推导逻辑（internal），
 *    避免三份 material-kolor 计算各写一遍、色板与实际主题对不上；
 *  - COUI 没有 Segmented / Tab 组件，深色模式三档用三个 CouiButton 自绘分段。
 */

package com.yunmei.vibe.ui.screen.subsettings

import io.github.suqi8.coui.kmp.icon.COUIIcons

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.extended.Background
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.HorizontalSplit
import io.github.suqi8.coui.kmp.icon.extended.Layers
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Photos
import io.github.suqi8.coui.kmp.icon.extended.ScreenCapture
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.icon.extended.Theme
import io.github.suqi8.coui.kmp.icon.extended.Tune
import io.github.suqi8.coui.kmp.icon.extended.VerticalSplit
import io.github.suqi8.coui.kmp.icon.extended.ZoomOut
import com.yunmei.vibe.R
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.coui.CouiLineHome
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiLazyScreenTemplate
import com.yunmei.vibe.ui.theme.ColorMode
import com.yunmei.vibe.ui.theme.keyColorOptions
import com.yunmei.vibe.ui.theme.miuixCouiColorSpecs
import com.yunmei.vibe.ui.theme.miuixCouiPaletteStyles
import com.yunmei.vibe.ui.theme.toMiuixCouiSupportedOrDefault
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

@Composable
internal fun VisualAndThemeCoui(
    state: VisualAndThemeUiState,
    actions: VisualAndThemeActions,
) {
    val topBar = rememberAppTopBarState()
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle.toMiuixCouiSupportedOrDefault()
    val colorSpec = state.currentColorSpec.toMiuixCouiSupportedOrDefault()
    val context = LocalContext.current

    val isDark = currentColorMode.isDark ||
        currentColorMode.isSystem && isSystemInDarkTheme()

    CouiLazyScreenTemplate(
        title = stringResource(R.string.settings_open_visual_theme),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        item {
            // 预览：不要再套 COUI Card。CouiThemePreview 自己就是一台描了边框的手机模型，
            // 外面再垫一层白卡片会出现「卡中卡」和对不齐的底色（官方 Demo 里同样没有外层卡）。
            CouiThemePreview()
        }

        item {
            // 取色横排与深色模式三档：裸行、不套卡片。
            // COUI 没有等价的色板预览组件，这里复用 Material 版那套 material-kolor 推导
            // （同一份进程级缓存），保证选出来的色板与实际主题一致。
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    ColorButtonMaterial(
                        color = Color.Unspecified,
                        isSelected = currentKeyColor == 0,
                        isDark = isDark,
                        paletteStyle = colorStyle,
                        colorSpec = colorSpec,
                        onClick = { actions.onSetKeyColor(0) },
                    )
                }
                items(keyColorOptions, key = { it }) { color ->
                    ColorButtonMaterial(
                        color = Color(color),
                        isSelected = currentKeyColor == color,
                        isDark = isDark,
                        paletteStyle = colorStyle,
                        colorSpec = colorSpec,
                        onClick = { actions.onSetKeyColor(color) },
                    )
                }
            }
        }

        item {
            // 深色模式三档：COUI 没有 Segmented / Tab，用三个等宽 CouiButton 模拟分段按钮，
            // 圆角与字阶都用 COUI 自己的默认值（Button 的 CornerRadius 来自 ButtonDefaults）。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 0.dp)
                    .padding(bottom = 16.dp),
            ) {
                val options = listOf(
                    ColorMode.SYSTEM to stringResource(R.string.settings_theme_mode_system),
                    ColorMode.LIGHT to stringResource(R.string.settings_theme_mode_light),
                    ColorMode.DARK to stringResource(R.string.settings_theme_mode_dark),
                )
                // Monet 开启时内部模式是 3/4/5，归一化后再比较，保证选中态正确。
                val baseColorMode = if (currentColorMode.isMonet) {
                    ColorMode.fromValue(currentColorMode.toNonMonetMode())
                } else {
                    currentColorMode
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    options.forEach { (mode, label) ->
                        val selected = baseColorMode == mode
                        CouiButton(
                            onClick = {
                                if (!selected) {
                                    AppHaptics.perform(context, HapticType.TAP)
                                    actions.onSetColorMode(mode)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = if (selected) {
                                ButtonDefaults.buttonColorsPrimary()
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                        ) {
                            CouiText(text = label, style = COUITheme.textStyles.buttonM)
                        }
                    }
                }
            }
        }

        item {
            AppCard(title = stringResource(R.string.settings_visual_theme_color)) {
                item {
                    AppDropdown(
                        icon = COUIIcons.GridView,
                        title = stringResource(R.string.settings_ui_mode),
                        items = listOf("Miuix", "Material", "COUI"),
                        selectedIndex = when (uiState.uiMode) {
                            "material" -> 1
                            UiMode.Coui.value -> 2
                            else -> 0
                        },
                        onItemSelected = actions.onSetUiModeIndex,
                    )
                }
                if (uiState.uiMode == UiMode.Coui.value) {
                    item {
                        AppDropdown(
                            icon = COUIIcons.Layers,
                            title = stringResource(R.string.settings_coui_library),
                            summary = stringResource(R.string.settings_coui_library_summary),
                            items = listOf(
                                stringResource(R.string.settings_coui_library_suqi8),
                                stringResource(R.string.settings_coui_library_kit),
                            ),
                            selectedIndex = if (uiState.couiLibrary == CouiLibrary.Itos.value) 1 else 0,
                            onItemSelected = { index ->
                                actions.onSetCouiLibrary(
                                    if (index == 1) CouiLibrary.Itos.value else CouiLibrary.Suqi8.value
                                )
                            },
                        )
                    }
                }
                item {
                    AppSettingItem(
                        icon = COUIIcons.Background,
                        title = stringResource(R.string.settings_amoled),
                        summary = stringResource(R.string.settings_amoled_summary),
                        checked = uiState.amoled,
                        onCheckedChange = actions.onSetAmoled,
                    )
                }
                item {
                    // COUI 深色模式档位（ColorOS 的增强 / 适中 / 柔和）：只影响深色配色，
                    // 自动 = 不传 darkStyle，由 COUI 跟随系统设置；与 AMOLED 开关互不联动。
                    val darkStyleValues = listOf(
                        null,
                        SettingsRepository.COUI_DARK_STYLE_ENHANCED,
                        SettingsRepository.COUI_DARK_STYLE_MEDIUM,
                        SettingsRepository.COUI_DARK_STYLE_GENTLE,
                    )
                    AppDropdown(
                        icon = COUIIcons.Background,
                        title = stringResource(R.string.settings_coui_dark_style),
                        summary = stringResource(R.string.settings_coui_dark_style_summary),
                        items = listOf(
                            stringResource(R.string.settings_coui_dark_style_auto),
                            stringResource(R.string.settings_coui_dark_style_enhanced),
                            stringResource(R.string.settings_coui_dark_style_medium),
                            stringResource(R.string.settings_coui_dark_style_gentle),
                        ),
                        selectedIndex = darkStyleValues.indexOf(uiState.couiDarkStyle).coerceAtLeast(0),
                        onItemSelected = { index -> actions.onSetCouiDarkStyle(darkStyleValues[index]) },
                    )
                }
                item {
                    AppSettingItem(
                        icon = COUIIcons.Photos,
                        title = stringResource(R.string.settings_monet),
                        checked = uiState.miuixMonet,
                        onCheckedChange = actions.onSetMiuixMonet,
                    )
                }
                item {
                    val styles = miuixCouiPaletteStyles
                    AppDropdown(
                        icon = COUIIcons.Theme,
                        title = stringResource(R.string.settings_color_style),
                        items = styles.map { it.toString() },
                        selectedIndex = styles.indexOf(colorStyle),
                        onItemSelected = { index ->
                            actions.onSetColorStyle(styles[index].toString())
                        },
                    )
                }
                item {
                    val specs = miuixCouiColorSpecs
                    AppDropdown(
                        icon = COUIIcons.Tune,
                        title = stringResource(R.string.settings_color_spec),
                        items = specs.map { it.name },
                        selectedIndex = specs.indexOf(colorSpec).coerceAtLeast(0),
                        onItemSelected = { index ->
                            actions.onSetColorSpec(specs[index].name)
                        },
                    )
                }
            }
        }

        item {
            AppCard(title = stringResource(R.string.settings_visual_theme_material)) {
                item {
                    // 页面缩放：COUI 的 AppSlider 分支没有数值输入弹窗（holdDownState / onClickValue 被忽略），
                    // 这里只保留拖动 + 当前百分比显示。
                    AppSlider(
                        icon = COUIIcons.ZoomOut,
                        title = stringResource(R.string.settings_page_scale),
                        value = uiState.pageScale,
                        valueRange = 0.8f..1.1f,
                        valueText = "${(uiState.pageScale * 100).roundToInt()}%",
                        keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                        magnetThreshold = 0.01f,
                        onValueChangeFinished = { actions.onSetPageScale(it) },
                    )
                }
                item {
                    AppSettingItem(
                        icon = COUIIcons.Layers,
                        title = stringResource(R.string.settings_enable_blur),
                        summary = stringResource(R.string.settings_enable_blur_summary),
                        checked = uiState.enableBlur,
                        onCheckedChange = actions.onSetEnableBlur,
                    )
                }
                item {
                    AnimatedVisibility(visible = uiState.enableBlur) {
                        AppDropdown(
                            icon = COUIIcons.HorizontalSplit,
                            title = stringResource(R.string.settings_blur_style),
                            items = listOf(
                                stringResource(R.string.settings_blur_style_gaussian),
                                stringResource(R.string.settings_blur_style_progressive),
                            ),
                            selectedIndex = if (uiState.blurStyle == SettingsRepository.BLUR_STYLE_PROGRESSIVE) 1 else 0,
                            onItemSelected = { index ->
                                actions.onSetBlurStyle(
                                    if (index == 1) {
                                        SettingsRepository.BLUR_STYLE_PROGRESSIVE
                                    } else {
                                        SettingsRepository.BLUR_STYLE_GAUSSIAN
                                    }
                                )
                            },
                        )
                    }
                }
                item {
                    AppSettingItem(
                        icon = COUIIcons.VerticalSplit,
                        title = stringResource(R.string.settings_floating_bottom_bar),
                        summary = stringResource(R.string.settings_floating_bottom_bar_summary),
                        checked = uiState.enableFloatingBottomBar,
                        onCheckedChange = actions.onSetEnableFloatingBottomBar,
                    )
                }
                item {
                    AnimatedVisibility(
                        visible = uiState.enableFloatingBottomBar &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ) {
                        AppSettingItem(
                            icon = COUIIcons.ScreenCapture,
                            title = stringResource(R.string.settings_enable_glass),
                            summary = stringResource(R.string.settings_enable_glass_summary),
                            checked = uiState.enableFloatingBottomBarBlur,
                            onCheckedChange = actions.onSetEnableFloatingBottomBarBlur,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/**
 * COUI 自己的主题预览：不再借 Material 的 ThemePreviewCard（那套画的是 M3 的色块与圆角）。
 * 三块卡片色直接取自 COUI 的 Colors，因此深色模式、强调色与卡片底色都会同步变化。
 */
@Composable
private fun CouiThemePreview() {
    val colors = COUITheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
        modifier = Modifier
            .width(150.dp)
            .aspectRatio(0.47f)
            .clip(shape)
            // 手机模型里摆着卡片：页面底色用「卡片页面的背景」backgroundWithCard
            // （官方 CouiScreenTemplate / CouiScaffold 的 containerColor，浅色 #F0F1F2），
            // 否则浅色下 background 与卡片同为白色，两张卡片会看不见。
            .background(colors.backgroundWithCard)
            .border(Dp.Hairline, colors.divider, shape)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
        CouiText(
            text = stringResource(R.string.app_name),
            style = COUITheme.textStyles.caption,
            color = colors.labelPrimary,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(10.dp))
                // 强调色块 = 官方「半透明主题容器」token（浅色 #260080FF / 深色 #401A8CFF），
                // 不再用 primary 自加 0.18f 透明度。
                .background(colors.containerThemeHalftone),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.cardBackground),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.cardBackground),
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf(CouiLineHome, COUIIcons.Lock, COUIIcons.Settings).forEach { icon ->
                CouiIcon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.labelSecondary,
                )
            }
        }
        }
    }
}
