package com.yunmei.vibe.ui.screen.subsettings

import com.yunmei.vibe.ui.UiMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.animation.animateContentSize
import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CallToAction
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Cottage
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings


import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.platform.LocalContext

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.rememberDynamicColorScheme
import com.yunmei.vibe.ui.theme.dynamicBaseColorScheme
import com.yunmei.vibe.ui.theme.effectiveFor
import com.yunmei.vibe.ui.theme.mappedFrom
import com.yunmei.vibe.R
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.component.miuix.ScaleDialog
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.theme.keyColorOptions
import com.yunmei.vibe.ui.theme.miuixCouiColorSpecs
import com.yunmei.vibe.ui.theme.miuixCouiPaletteStyles
import com.yunmei.vibe.ui.theme.toMiuixCouiSupportedOrDefault
import com.yunmei.vibe.ui.util.BlurredBar
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.core.AppHaptics

@Composable
fun VisualAndThemeMiuix(
    state: VisualAndThemeUiState,
    actions: VisualAndThemeActions,
) {
    val context = LocalContext.current

    val topBar = rememberAppTopBarState()
    val enableBlurState = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlurState)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val isDark = currentColorMode.isDark || currentColorMode.isSystem && isSystemInDarkTheme()

    Scaffold(
        topBar = {
            BlurredBar(backdrop) {
                AppTopBar(
                    title = stringResource(R.string.settings_open_visual_theme),
                    state = topBar,
                    barColor = barColor,
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        val showScaleDialog = rememberSaveable { mutableStateOf(false) }

        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .appTopBarNestedScroll(topBar)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                item {
                    // 预览图不加卡片容器，直接浮在页面底色上；标题放在它下面。
                    ThemePreviewCardMiuix(
                        keyColor = uiState.keyColor,
                        isDark = isDark,
                        miuixMonet = uiState.miuixMonet,
                        enableFloatingBottomBar = uiState.enableFloatingBottomBar,
                        enableFloatingBottomBarBlur = uiState.enableFloatingBottomBarBlur,
                        paletteStyle = state.currentPaletteStyle,
                        colorSpec = state.currentColorSpec,
                    )
                    // 深色模式：裸行，不套卡片背景，排在卡组之前。
                    val themeItems = listOf(
                        stringResource(id = R.string.settings_theme_mode_system),
                        stringResource(id = R.string.settings_theme_mode_light),
                        stringResource(id = R.string.settings_theme_mode_dark),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 4.dp),
                    ) {
                        TabRow(
                            tabs = themeItems,
                            selectedTabIndex = (if (uiState.themeMode >= 3) uiState.themeMode - 3 else uiState.themeMode).coerceIn(0, 2),
                            onTabSelected = { index ->
                                actions.onSetThemeMode(index)
                            },
                            height = 48.dp,
                        )
                    }


                    AppCard(
                        modifier = Modifier.animateContentSize(),
                        title = stringResource(R.string.settings_visual_theme_color),
                    ) {
                        item {
                            AppDropdown(
                                icon = Icons.Rounded.DisplaySettings,
                                title = stringResource(R.string.settings_ui_mode),
                                items = listOf("Miuix", "Material", "COUI"),
                                selectedIndex = when (uiState.uiMode) {
                                    "material" -> 1
                                    UiMode.Coui.value -> 2
                                    else -> 0
                                },
                                onItemSelected = actions.onSetUiModeIndex,
                            )

                            // AMOLED 纯黑：与 Material 侧的开关同一个偏好，深色下把页面底色、卡片、
                            // 设置项容器压成纯黑（见 MiuixTemplateTheme 的 amoledMode）。
                            SwitchPreference(
                                title = stringResource(id = R.string.settings_amoled),
                                summary = stringResource(id = R.string.settings_amoled_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.DarkMode,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_amoled),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                checked = uiState.amoled,
                                onCheckedChange = {
                                AppHaptics.perform(context, HapticType.TOGGLE)
                                    actions.onSetAmoled(it)
                                }
                            )

                            // 莫奈取色：系统动态取色只有 Android 12+ 才有，低版本直接隐藏这一项。
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                SwitchPreference(
                                    title = stringResource(id = R.string.settings_monet),
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.Wallpaper,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(id = R.string.settings_monet),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    checked = uiState.miuixMonet,
                                    onCheckedChange = {
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                        actions.onSetMiuixMonet(it)
                                    }
                                )
                            }

                            // 强调色：独立设置项，不再挂在「莫奈取色」之下——低版本没有莫奈也必须能选，
                            // 选中后作为种子色覆盖默认配色（见 MiuixTemplateTheme 的 keyColor 优先级）。
                            val colorItems = listOf(
                                stringResource(id = R.string.settings_key_color_default),
                                stringResource(id = R.string.color_red),
                                stringResource(id = R.string.color_pink),
                                stringResource(id = R.string.color_purple),
                                stringResource(id = R.string.color_deep_purple),
                                stringResource(id = R.string.color_indigo),
                                stringResource(id = R.string.color_blue),
                                stringResource(id = R.string.color_cyan),
                                stringResource(id = R.string.color_teal),
                                stringResource(id = R.string.color_green),
                                stringResource(id = R.string.color_yellow),
                                stringResource(id = R.string.color_amber),
                                stringResource(id = R.string.color_orange),
                                stringResource(id = R.string.color_brown),
                                stringResource(id = R.string.color_blue_grey),
                                stringResource(id = R.string.color_sakura),
                            )
                            val colorValues = listOf(0) + keyColorOptions
                            AppDropdown(
                                icon = Icons.Rounded.Colorize,
                                title = stringResource(id = R.string.settings_key_color),
                                items = colorItems,
                                selectedIndex = colorValues.indexOf(uiState.keyColor).takeIf { it >= 0 } ?: 0,
                                onItemSelected = { index -> actions.onSetKeyColor(colorValues[index]) },
                            )

                            AnimatedVisibility(
                                visible = uiState.keyColor != 0
                            ) {
                                Column {
                                    val styles = miuixCouiPaletteStyles
                                    AppDropdown(
                                        icon = Icons.Rounded.Style,
                                        title = stringResource(R.string.settings_color_style),
                                        items = styles.map { it.toString() },
                                        selectedIndex = styles.indexOfFirst { it.toString() == uiState.colorStyle }.coerceAtLeast(0),
                                        onItemSelected = { index -> actions.onSetColorStyle(styles[index].toString()) },
                                    )

                                    val specs = miuixCouiColorSpecs
                                    AppDropdown(
                                        icon = Icons.Rounded.DesignServices,
                                        title = stringResource(R.string.settings_color_spec),
                                        items = specs.map { it.name },
                                        selectedIndex = specs.indexOfFirst { it.name == uiState.colorSpec }.coerceAtLeast(0),
                                        onItemSelected = { index -> actions.onSetColorSpec(specs[index].name) },
                                    )
                                }
                            }
                        }
                    }

                    // 按模板逻辑：仅在当前主题下可用的选项才显示。
                    // 模糊/悬浮底栏/液态玻璃为 Miuix 主题独占（Material 版不显示）；
                    // AMOLED 开关两套主题都有入口（Miuix 在「颜色」卡片顶部），共同读取 settings_amoled 偏好。

                    AppCard(
                        modifier = Modifier.animateContentSize(),
                        title = stringResource(R.string.settings_visual_theme_material),
                    ) {
                        item {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                SwitchPreference(
                                    title = stringResource(id = R.string.settings_enable_blur),
                                    summary = stringResource(id = R.string.settings_enable_blur_summary),
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.BlurOn,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(id = R.string.settings_enable_blur),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    checked = uiState.enableBlur,
                                    onCheckedChange = {
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                        actions.onSetEnableBlur(it)
                                    }
                                )
                            }
                            // 「顶栏模糊样式」仅在模糊开启时出现；渐进档在 API 33 以下由 BlurExt 自动回退高斯，
                            // 因此这里不按版本隐藏，避免用户在受支持的机器上找不到入口。
                            AnimatedVisibility(visible = uiState.enableBlur) {
                                AppDropdown(
                                    icon = Icons.Rounded.Tune,
                                    title = stringResource(R.string.settings_blur_style),
                                    items = listOf(
                                        stringResource(R.string.settings_blur_style_gaussian),
                                        stringResource(R.string.settings_blur_style_progressive),
                                    ),
                                    selectedIndex = if (uiState.blurStyle == SettingsRepository.BLUR_STYLE_PROGRESSIVE) 1 else 0,
                                    onItemSelected = { index ->
                                        actions.onSetBlurStyle(
                                            if (index == 1) SettingsRepository.BLUR_STYLE_PROGRESSIVE
                                            else SettingsRepository.BLUR_STYLE_GAUSSIAN
                                        )
                                    },
                                )
                            }
                            SwitchPreference(
                                title = stringResource(id = R.string.settings_floating_bottom_bar),
                                summary = stringResource(id = R.string.settings_floating_bottom_bar_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.CallToAction,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_floating_bottom_bar),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                checked = uiState.enableFloatingBottomBar,
                                onCheckedChange = {
                                AppHaptics.perform(context, HapticType.TOGGLE)
                                    actions.onSetEnableFloatingBottomBar(it)
                                }
                            )
                            AnimatedVisibility(visible = uiState.enableFloatingBottomBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                SwitchPreference(
                                    title = stringResource(id = R.string.settings_enable_glass),
                                    summary = stringResource(id = R.string.settings_enable_glass_summary),
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.WaterDrop,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(id = R.string.settings_enable_glass),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    checked = uiState.enableFloatingBottomBarBlur,
                                    onCheckedChange = {
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                        actions.onSetEnableFloatingBottomBarBlur(it)
                                    }
                                )
                            }
                        }
                    }

                    // 返回动画选项（顺序必须与枚举 entries 一致，避免 selectedIndex 错位）
                    AppCard(
                        modifier = Modifier.animateContentSize(),
                        title = "",
                    ) {
                        item {
                            AppSlider(
                                icon = Icons.Rounded.AspectRatio,
                                title = stringResource(id = R.string.settings_page_scale),
                                value = uiState.pageScale,
                                valueRange = 0.8f..1.1f,
                                valueText = "${(uiState.pageScale * 100).toInt()}%",
                                onClickValue = { showScaleDialog.value = !showScaleDialog.value },
                                holdDownState = showScaleDialog.value,
                                keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                                magnetThreshold = 0.01f,
                                onValueChangeFinished = { actions.onSetPageScale(it) },
                            )
                            ScaleDialog(
                                show = showScaleDialog.value,
                                onDismissRequest = { showScaleDialog.value = false },
                                volumeState = { uiState.pageScale },
                                onVolumeChange = {
                                    actions.onSetPageScale(it)
                                }
                            )
                        }
                    }

                    // 云莓功能开关（从主设置页迁入）。
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                    12.dp
                        )
                    )
                }
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun ThemePreviewCardMiuix(
    keyColor: Int,
    isDark: Boolean,
    miuixMonet: Boolean,
    enableFloatingBottomBar: Boolean = false,
    enableFloatingBottomBarBlur: Boolean = false,
    paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    colorSpec: ColorSpec.SpecVersion = ColorSpec.SpecVersion.SPEC_2021,
) {
    val effectivePaletteStyle = paletteStyle.toMiuixCouiSupportedOrDefault()
    val effectiveColorSpec = colorSpec.toMiuixCouiSupportedOrDefault()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.toFloat()
    val screenHeight = configuration.screenHeightDp.toFloat()
    val screenRatio = screenWidth / screenHeight
    val context = LocalContext.current
    // 与 MiuixTemplateTheme 保持同一套兼容策略：Miuix 0.9.4 的 colorsFromSeed 与
    // material-color-utilities 6.1.0 不兼容，因此预览也不走 ThemeController 的 Monet 分支。
    // 手选强调色或开启莫奈时，由 material-kolor-material3 生成当前明暗的色板并映射覆盖。
    val previewSeed = when {
        keyColor != 0 -> Color(keyColor)
        miuixMonet -> dynamicBaseColorScheme(context, isDark).primary
        else -> null
    }
    val customScheme = previewSeed?.let { seed ->
        rememberDynamicColorScheme(
            seedColor = seed,
            isDark = isDark,
            isAmoled = false,
            style = effectivePaletteStyle,
            specVersion = effectiveColorSpec.effectiveFor(effectivePaletteStyle),
        )
    }
    val customColors = customScheme?.let { scheme ->
        if (isDark) darkColorScheme().mappedFrom(scheme) else lightColorScheme().mappedFrom(scheme)
    }
    val previewController = remember(keyColor, isDark, miuixMonet, effectivePaletteStyle, effectiveColorSpec, customColors) {
        ThemeController(
            when {
                customColors != null -> if (isDark) ColorSchemeMode.Dark else ColorSchemeMode.Light
                isDark -> ColorSchemeMode.Dark
                else -> ColorSchemeMode.Light
            },
            lightColors = customColors ?: lightColorScheme(),
            darkColors = customColors ?: darkColorScheme(),
            keyColor = null,
            isDark = isDark,
            paletteStyle = ThemePaletteStyle.valueOf(effectivePaletteStyle.toString()),
            colorSpec = if (effectiveColorSpec.effectiveFor(effectivePaletteStyle) == ColorSpec.SpecVersion.SPEC_2025) {
                ThemeColorSpec.Spec2025
            } else {
                ThemeColorSpec.Spec2021
            },
        )
    }

    MiuixTheme(
        controller = previewController,
        content = {
            // 取色 token 与真实 Miuix 组件保持一致：页面底色 surface、顶栏文字 onBackground、
            // 状态 Banner secondaryContainer、普通卡片 surfaceContainerHighest、
            // 底栏 surface / onSurfaceContainer，全部来自这份预览配色。
            val bgColor = MiuixTheme.colorScheme.surface
            val textColor = MiuixTheme.colorScheme.onBackground
            val accentCardColor = MiuixTheme.colorScheme.secondaryContainer
            val cardColor = MiuixTheme.colorScheme.surfaceContainerHighest
            val navBarColor = MiuixTheme.colorScheme.surface
            val iconColor = MiuixTheme.colorScheme.primary
            val navSelectedColor = MiuixTheme.colorScheme.onSurfaceContainer
            val navUnselectedColor = MiuixTheme.colorScheme.onSurfaceContainer.copy(alpha = 0.5f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .aspectRatio(screenRatio)
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .border(1.dp, colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            fontSize = 12.sp,
                            color = textColor
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PreviewBlockMiuix(
                            color = accentCardColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(78.dp)
                        )
                        PreviewBlockMiuix(
                            color = cardColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        )
                        PreviewBlockMiuix(
                            color = cardColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        )
                    }

                }

                if (enableFloatingBottomBar) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (enableFloatingBottomBarBlur) navBarColor.copy(alpha = 0.5f)
                                    else navBarColor
                                )
                                .border(0.5.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 三个底部标签：首页 / 门锁 / 设置。
                            Icon(
                                imageVector = Icons.Rounded.Cottage,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(textColor.copy(alpha = 0.1f))
                        )
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .fillMaxWidth()
                                .background(navBarColor),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cottage,
                                contentDescription = null,
                                tint = navSelectedColor,
                                modifier = Modifier.size(15.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = navUnselectedColor,
                                modifier = Modifier.size(15.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = navUnselectedColor,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
        },
    )
}

@Composable
private fun PreviewBlockMiuix(
    color: Color,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
    )
}
