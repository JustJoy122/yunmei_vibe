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
 *  - 深色模式三档用 Kit 官方 SegmentedControl（参考 ModuleRepoCoui.kt:528-546），
 *    不再自拼按钮；页面缩放滑块走 AppSlider 的 Kit Slider 分支，点数值可输入百分比。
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.segmentbutton.SegmentedControl
import com.yunmei.vibe.R
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosInputPreference
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosLineHome
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.subsettings.ColorButtonMaterial
import com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeActions
import com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeUiState
import com.yunmei.vibe.ui.theme.ColorMode
import com.yunmei.vibe.ui.theme.keyColorOptions
import com.yunmei.vibe.ui.theme.miuixCouiColorSpecs
import com.yunmei.vibe.ui.theme.miuixCouiPaletteStyles
import com.yunmei.vibe.ui.theme.toMiuixCouiSupportedOrDefault
import kotlin.math.roundToInt

@Composable
internal fun VisualAndThemeItos(
    state: VisualAndThemeUiState,
    actions: VisualAndThemeActions,
) {
    val topBar = rememberAppTopBarState()
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle.toMiuixCouiSupportedOrDefault()
    val colorSpec = state.currentColorSpec.toMiuixCouiSupportedOrDefault()

    val isDark = currentColorMode.isDark ||
        currentColorMode.isSystem && isSystemInDarkTheme()

    ItosLazyScreenTemplate(
        title = stringResource(R.string.settings_open_visual_theme),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        item {
            // 预览：不要再套 Card。CouiThemePreview 自己就是一台描了边框的手机模型，
            // 外面再垫一层卡片会出现「卡中卡」和对不齐的底色（官方 Demo 里同样没有外层卡）。
            CouiThemePreview()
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
            // 深色模式三档：Kit 官方 SegmentedControl（胶囊指示器、拖动选择、自带触感）。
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
            SegmentedControl(
                labels = options.map { it.second },
                selectedIndex = options.indexOfFirst { it.first == baseColorMode }.coerceAtLeast(0),
                onSelected = { index ->
                    val mode = options[index].first
                    if (mode != baseColorMode) actions.onSetColorMode(mode)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        item {
            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_visual_theme_color),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    AppDropdown(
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
                    val styles = miuixCouiPaletteStyles
                    AppDropdown(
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
                    val specs = miuixCouiColorSpecs
                    AppDropdown(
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
                    // 页面缩放：Kit Slider 拖动 + 关键点吸附；点右侧百分比打开数值输入。
                    var showScaleDialog by rememberSaveable { mutableStateOf(false) }
                    AppSlider(
                        // 页面缩放：ItosEO 实证语义 AspectRatio（与 ZoomOut 兼容别名同值）。
                        icon = ItosIcons.AspectRatio,
                        title = stringResource(R.string.settings_page_scale),
                        value = uiState.pageScale,
                        valueRange = 0.8f..1.1f,
                        valueText = "${(uiState.pageScale * 100).roundToInt()}%",
                        onClickValue = { showScaleDialog = true },
                        holdDownState = showScaleDialog,
                        keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                        magnetThreshold = 0.01f,
                        onValueChangeFinished = { actions.onSetPageScale(it) },
                    )
                    PercentDialogItos(
                        show = showScaleDialog,
                        onDismissRequest = { showScaleDialog = false },
                        volumeState = { uiState.pageScale },
                        onVolumeChange = { actions.onSetPageScale(it) },
                    )
                }
                item {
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

/**
 * 百分比数值输入弹窗（Itos 版）：Kit Dialog + Kit UnderlinedTextField。
 * 交互逻辑与 Material / Miuix 版的缩放弹窗一致：只接受数字、空串暂存，
 * 确定时 `coerceIn(minPercent, maxPercent)` 回写，取消不写，每次打开按当前值重置。
 * 同包设置页共用：页面缩放（80–110）与触感强度（0–100）。
 */
@Composable
internal fun PercentDialogItos(
    show: Boolean,
    onDismissRequest: () -> Unit,
    volumeState: () -> Float,
    onVolumeChange: (Float) -> Unit,
    title: String = stringResource(R.string.settings_page_scale),
    minPercent: Int = 80,
    maxPercent: Int = 110,
) {
    if (!show) return
    var text by remember(show) { mutableStateOf((volumeState() * 100).roundToInt().toString()) }
    ItosAlertDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        actions = listOf(
            CouiDialogAction(
                text = stringResource(android.R.string.cancel),
                onClick = onDismissRequest,
                enabled = show,
            ),
            CouiDialogAction(
                text = stringResource(android.R.string.ok),
                style = CouiButtonStyle.Primary,
                enabled = show,
                onClick = {
                    val parsed = text.toIntOrNull()
                    val clamped = parsed?.coerceIn(minPercent, maxPercent)
                        ?: (volumeState() * 100).roundToInt()
                    onVolumeChange(clamped / 100f)
                    onDismissRequest()
                },
            ),
        ),
        customContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ItosDialogDefaults.insideMargin.width),
            ) {
                ItosText(
                    text = "$minPercent% - $maxPercent%",
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                ItosInputPreference(
                    value = text,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty()) {
                            text = ""
                        } else if (newValue.all { it.isDigit() }) {
                            text = newValue
                        }
                    },
                    title = title,
                    showClearButton = false,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
    )
}
