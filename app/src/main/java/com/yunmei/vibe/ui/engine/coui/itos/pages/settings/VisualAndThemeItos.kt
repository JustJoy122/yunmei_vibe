/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 「视觉与主题」二级页 —— COUI-ItosEO 实现。
 *
 * 与 *Coui / Material / Miuix 各版共用同一份状态与 Actions，差异只在渲染层：
 *  - 骨架走 ItosLazyScreenTemplate（Scaffold + topBar 插槽），分组走 AppCard；
 *  - 开关、下拉、滑块走 AppSettingItem / AppDropdown / AppSlider（common 门面按引擎分派）；
 *  - 预览卡与取色色板复用 VisualAndThemeMaterial 里已验证的推导逻辑（internal），
 *    避免多份 material-kolor 计算各写一遍、色板与实际主题对不上；
 *  - 深色模式三档：suqi8 VisualAndThemeCoui.kt:158-193 的可见文字标签（跟随系统 / 浅色 / 深色）
 *    落到 ItosEO ColorPaletteScreenCoui.kt:157-209 的连通 ToggleButton 形态上（EO 的
 *    ExpressiveToggleButton 即 Material3 ToggleButton 的薄包装），每档同时显示图标与文字；
 *    选项集合、标签与回调与 suqi8 一致。
 *  - 页面缩放滑块对齐 suqi8 VisualAndThemeCoui.kt:298-313，内嵌在「视觉与材质」分组卡首行，
 *    只保留拖动与当前百分比显示，没有数值输入弹窗。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosLineHome
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.subsettings.ColorButtonMaterial
import com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeActions
import com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeUiState
import com.yunmei.vibe.ui.theme.ColorMode
import com.yunmei.vibe.ui.theme.couiSharedColorSpecs
import com.yunmei.vibe.ui.theme.couiSharedPaletteStyles
import com.yunmei.vibe.ui.theme.keyColorOptions
import com.yunmei.vibe.ui.theme.toCouiSharedSupportedOrDefault
import kotlin.math.roundToInt

@Composable
internal fun VisualAndThemeItos(
    state: VisualAndThemeUiState,
    actions: VisualAndThemeActions,
) {
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle.toCouiSharedSupportedOrDefault()
    val colorSpec = state.currentColorSpec.toCouiSharedSupportedOrDefault()

    val isDark = currentColorMode.isDark ||
        currentColorMode.isSystem && isSystemInDarkTheme()

    ItosLazyScreenTemplate(
        title = stringResource(R.string.settings_open_visual_theme),
        onBack = actions.onBack,
    ) {
        item {
            // 预览：不要再套 Card。CouiThemePreview 自己就是一台描了边框的手机模型，
            // 外面再垫一层卡片会出现「卡中卡」和对不齐的底色（官方 Demo 里同样没有外层卡）。
            // 下方 13dp：ItosEO ColorPaletteScreenCoui.kt:142 的 LazyColumn 用 spacedBy(13.dp) 分隔顶层项；
            // 模板 LazyColumn 没有 arrangement，明确留白的只有 AppCard 自带的 bottom 13dp，
            // 非卡项（预览 / 取色横排 / 深色模式按钮组）要自己补出这段间距（overlays 2026-12-30 约定）。
            Box(modifier = Modifier.padding(bottom = 13.dp)) {
                CouiThemePreview()
            }
        }

        item {
            // 取色横排与深色模式三档：裸行、不套卡片。
            // Itos 没有等价的色板预览组件，这里复用 Material 版那套 material-kolor 推导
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
            // 深色模式三档：形态对齐 ItosEO ColorPaletteScreenCoui.kt:157-209 的连通 ToggleButton
            // 按钮组（本项目 material3 1.5.0-alpha26 已提供该 API），每档同时显示图标与
            // suqi8 VisualAndThemeCoui.kt:158-193 的可见文字标签，不再只靠图标表意。
            // 选项集合、标签、回调与 suqi8 版保持一致，不新增 AMOLED 档。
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
            val haptic = LocalHapticFeedback.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // bottom 13dp：下一项是 AppCard，它不再自带顶部间距（EO 顶层项间距 13dp）。
                    .padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    options.forEachIndexed { index, (mode, label) ->
                        ItosExpressiveToggleButton(
                            checked = baseColorMode == mode,
                            onCheckedChange = { checked ->
                                if (checked && mode != baseColorMode) {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    actions.onSetColorMode(mode)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    ColorMode.SYSTEM -> ItosIcons.ThemeSystem
                                    ColorMode.LIGHT -> ItosIcons.ThemeLight
                                    else -> ItosIcons.Background
                                },
                                // 标签已作为可见文字渲染，图标只作装饰，避免读屏重复播报。
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            ItosText(
                                text = label,
                                style = ItosTheme.textStyles.buttonS,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        item {
            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_visual_theme_color),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    AppDropdown(
                        // 界面风格：对齐 suqi8 VisualAndThemeCoui.kt 的 GridView（EO 此处为 DisplaySettings）。
                        icon = ItosIcons.GridView,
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
                // 条件行由 AppCard 的 visible 驱动：隐藏时保留退场动画，分隔线随行一起收。
                item(
                    key = "coui_library",
                    visible = uiState.uiMode == UiMode.Coui.value,
                ) {
                        AppDropdown(
                            // COUI 库：对齐 suqi8 VisualAndThemeCoui.kt 的 Layers（库/层叠）。
                            icon = ItosIcons.Layers,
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
                item {
                    AppSettingItem(
                        icon = ItosIcons.Background,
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
                        icon = ItosIcons.Background,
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
                        icon = ItosIcons.Photos,
                        title = stringResource(R.string.settings_monet),
                        checked = uiState.miuixMonet,
                        onCheckedChange = actions.onSetMiuixMonet,
                    )
                }
                item {
                    val styles = couiSharedPaletteStyles
                    AppDropdown(
                        // 色彩风格：对齐 suqi8 VisualAndThemeCoui.kt 的 Theme（EO 此处为 Style）。
                        icon = ItosIcons.Theme,
                        title = stringResource(R.string.settings_color_style),
                        items = styles.map { it.toString() },
                        selectedIndex = styles.indexOf(colorStyle),
                        onItemSelected = { index ->
                            actions.onSetColorStyle(styles[index].toString())
                        },
                    )
                }
                item {
                    val specs = couiSharedColorSpecs
                    AppDropdown(
                        // 颜色规格：对齐 suqi8 VisualAndThemeCoui.kt 的 Tune（EO 此处为 DesignServices）。
                        icon = ItosIcons.Tune,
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
            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_visual_theme_material),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    // 页面缩放（可访问性）：对齐 suqi8 VisualAndThemeCoui.kt:298-313，内嵌在本分组卡首行。
                    // EO ColorPaletteScreenCoui.kt 的 AppearanceSliderCard 是独立 TonalCard；这里按用户
                    // 裁决保留 suqi8 的分组归属，AppSlider(embedded = true) 不再自带外卡与外边距。
                    // 仅保留 Kit Slider 拖动 + 关键点吸附与当前百分比显示，数值只读、无输入弹窗。
                    AppSlider(
                        embedded = true,
                        icon = ItosIcons.ZoomOut,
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
                    // 云莓产品项，EO无对应：ItosEO 主题页没有模糊开关，Layers 仅为占位图标，待设计裁决。
                    AppSettingItem(
                        icon = ItosIcons.Layers,
                        title = stringResource(R.string.settings_enable_blur),
                        summary = stringResource(R.string.settings_enable_blur_summary),
                        checked = uiState.enableBlur,
                        onCheckedChange = actions.onSetEnableBlur,
                    )
                }
                // 条件行由 AppCard 的 visible 驱动：隐藏时保留退场动画，分隔线随行一起收。
                item(key = "blur_style", visible = uiState.enableBlur) {
                        // 云莓产品项，EO无对应：ItosEO 无「顶栏模糊样式」；HorizontalSplit 与悬浮底栏
                        // 共用同一 LayoutSpliced 值，仅为占位图标，待设计裁决。
                        AppDropdown(
                            icon = ItosIcons.HorizontalSplit,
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
                item {
                    // 云莓产品项，EO无对应：ItosEO 无「悬浮底栏」；VerticalSplit 仅为占位图标，待设计裁决。
                    AppSettingItem(
                        icon = ItosIcons.VerticalSplit,
                        title = stringResource(R.string.settings_floating_bottom_bar),
                        summary = stringResource(R.string.settings_floating_bottom_bar_summary),
                        checked = uiState.enableFloatingBottomBar,
                        onCheckedChange = actions.onSetEnableFloatingBottomBar,
                    )
                }
                // 条件行由 AppCard 的 visible 驱动：隐藏时保留退场动画，分隔线随行一起收。
                item(
                    key = "glass",
                    visible = uiState.enableFloatingBottomBar &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                ) {
                        // 云莓产品项，EO无对应：ItosEO 无「液态玻璃」；ScreenCapture 仅为占位图标，待设计裁决。
                        AppSettingItem(
                            icon = ItosIcons.ScreenCapture,
                            title = stringResource(R.string.settings_enable_glass),
                            summary = stringResource(R.string.settings_enable_glass_summary),
                            checked = uiState.enableFloatingBottomBarBlur,
                            onCheckedChange = actions.onSetEnableFloatingBottomBarBlur,
                        )
                }
            }
        }
    }
}

/**
 * 对齐 ItosEO `ui/component/material/ExpressiveToggleButton.kt`：Material3 [ToggleButton] 的薄包装。
 * 颜色沿用 EO `expressiveToggleButtonColors` 的同名角色，但全部取 ItosColorScheme 语义 token
 * （surface / onSurface / primary / onPrimary），不再绕 MaterialTheme.colorScheme。
 * 注：本项目 material3 1.5.0-alpha26 里叫 `toggleButtonColors`（不是 EO 版 material3 的 `colors`），
 * 参数名与 EO 命名参数一致（已用 javap 核对 1.5.0-alpha26 AAR：参数顺序为
 * containerColor, contentColor, disabled…, checkedContainerColor, checkedContentColor，因此这里用命名参数）。
 * 三档都带可见文字，而 ToggleButtonDefaults.ContentPadding 左右各 16dp 会把「图标 + 跟随系统」
 * 挤出按钮，所以这里把水平内边距收窄到 8dp；连通 shape 仍由调用方按 EO 传入。
 */
@Composable
private fun ItosExpressiveToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shapes: ToggleButtonShapes,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = ItosTheme.colorScheme
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = ToggleButtonDefaults.toggleButtonColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface,
            checkedContainerColor = colors.primary,
            checkedContentColor = colors.onPrimary,
        ),
        shapes = shapes,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        content = content,
    )
}

/**
 * Itos 自己的主题预览：不再借 Material 的 ThemePreviewCard（那套画的是 M3 的色块与圆角）。
 * 三块卡片色直接取自 Itos 的 Colors，因此深色模式、强调色与卡片底色都会同步变化。
 */
@Composable
private fun CouiThemePreview() {
    val colors = ItosTheme.colorScheme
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
                .background(colors.background)
                .border(Dp.Hairline, colors.divider, shape)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ItosText(
                text = stringResource(R.string.app_name),
                style = ItosTheme.textStyles.caption,
                color = colors.labelPrimary,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primary.copy(alpha = 0.18f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.card),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.card),
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                listOf(ItosLineHome, ItosIcons.Lock, ItosIcons.Settings).forEach { icon ->
                    ItosIcon(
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
