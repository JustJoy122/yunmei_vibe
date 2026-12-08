/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 「视觉与主题」二级页 —— COUI 实现。
 *
 * 与 Material / Miuix 两版共用同一份状态与 Actions，差异只在渲染层：
 *  - 顶栏、卡片组走 AppTopBar / AppCard 中间件；
 *  - 开关、下拉、滑块走 AppSettingItem / AppDropdown / AppSlider；
 *  - 预览卡与取色色板复用 VisualAndThemeMaterial 里已验证的推导逻辑（internal），
 *    避免三份 material-kolor 计算各写一遍、色板与实际主题对不上；
 *  - COUI 没有 Segmented / Tab 组件，深色模式三档用三个 CouiButton 自绘分段。
 */

package com.yunmei.vibe.ui.screen.subsettings

import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.AspectRatio
import androidx.compose.material.icons.twotone.BlurOn
import androidx.compose.material.icons.twotone.CallToAction
import androidx.compose.material.icons.twotone.DarkMode
import androidx.compose.material.icons.twotone.DesignServices
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Style
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.theme.ColorMode
import com.yunmei.vibe.ui.theme.keyColorOptions
import com.materialkolor.PaletteStyle
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card as CouiCard
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme
import com.materialkolor.dynamiccolor.ColorSpec
import kotlin.math.roundToInt

/** 分组小标题：与 Material / Miuix 两版同一套间距口径（上方 12，下方由 AppCard 的 8 补齐）。 */
@Composable
private fun CouiGroupHeader(text: String) {
    CouiText(
        text = text,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 0.dp),
        color = COUITheme.colorScheme.primary,
        fontSize = 14.sp,
    )
}

@Composable
internal fun VisualAndThemeCoui(
    state: VisualAndThemeUiState,
    actions: VisualAndThemeActions,
) {
    val topBar = rememberAppTopBarState()
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle
    val colorSpec = state.currentColorSpec
    val context = LocalContext.current
    val navBars = WindowInsets.navigationBars.asPaddingValues()
    val captionBar = WindowInsets.captionBar.asPaddingValues()

    val isDark = currentColorMode.isDark ||
        currentColorMode.isSystem && isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.background)
            .appTopBarNestedScroll(topBar)
    ) {
        AppTopBar(
            title = stringResource(R.string.settings_open_visual_theme),
            state = topBar,
            onBack = actions.onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 预览卡：COUI 里用 Card 兜一层底色，避免浅色背景下白卡片贴在页面上看不见边界。
            CouiCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                insideMargin = PaddingValues(0.dp),
            ) {
                Column {
                    CouiThemePreview()
                }
            }

            // 取色横排与深色模式三档：裸行、不套卡片，排在所有卡组之前。
            // COUI 没有等价的色板预览组件，这里直接复用 Material 版那套
            // material-kolor 推导（同一份进程级缓存），保证选出来的色板与实际主题一致。
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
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

            // 深色模式三档：COUI 没有 Segmented / Tab，用三个等宽 CouiButton 模拟分段按钮，
            // 选中态用主色按钮，未选中用默认按钮。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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
                            CouiText(text = label)
                        }
                    }
                }
            }

            CouiGroupHeader(text = stringResource(R.string.settings_visual_theme_color))

            // 界面风格、AMOLED、色彩风格、色彩标准、莫奈取色共用一张卡。
            AppCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                items = listOf(
                    {
                        AppDropdown(
                            icon = Icons.TwoTone.Style,
                            title = stringResource(R.string.settings_ui_mode),
                            items = listOf("Miuix", "Material", "COUI"),
                            selectedIndex = when (uiState.uiMode) {
                                "material" -> 1
                                UiMode.Coui.value -> 2
                                else -> 0
                            },
                            onItemSelected = actions.onSetUiModeIndex,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.DarkMode,
                            title = stringResource(R.string.settings_amoled),
                            summary = stringResource(R.string.settings_amoled_summary),
                            checked = uiState.amoled,
                            onCheckedChange = actions.onSetAmoled,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.Palette,
                            title = stringResource(R.string.settings_monet),
                            checked = uiState.miuixMonet,
                            onCheckedChange = actions.onSetMiuixMonet,
                        )
                    },
                    {
                        val styles = PaletteStyle.entries
                        AppDropdown(
                            icon = Icons.TwoTone.Style,
                            title = stringResource(R.string.settings_color_style),
                            items = styles.map { it.name },
                            selectedIndex = styles.indexOf(colorStyle),
                            onItemSelected = { index ->
                                actions.onSetColorStyle(styles[index].name)
                            },
                        )
                    },
                    {
                        val specs = ColorSpec.SpecVersion.entries
                        AppDropdown(
                            icon = Icons.TwoTone.DesignServices,
                            title = stringResource(R.string.settings_color_spec),
                            items = specs.map { it.name },
                            selectedIndex = specs.indexOf(colorSpec).coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetColorSpec(specs[index].name)
                            },
                        )
                    },
                ),
            )

            CouiGroupHeader(text = stringResource(R.string.settings_visual_theme_material))

            // 页面缩放：COUI 的 AppSlider 分支没有数值输入弹窗（holdDownState / onClickValue 被忽略），
            // 这里只保留拖动 + 当前百分比显示。
            AppCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                items = listOf(
                    {
                        AppSlider(
                            icon = Icons.TwoTone.AspectRatio,
                            title = stringResource(R.string.settings_page_scale),
                            value = uiState.pageScale,
                            valueRange = 0.8f..1.1f,
                            valueText = "${(uiState.pageScale * 100).roundToInt()}%",
                            keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                            magnetThreshold = 0.01f,
                            onValueChangeFinished = { actions.onSetPageScale(it) },
                        )
                    },
                ),
            )

            // 模糊 / 模糊样式 / 悬浮底栏 / 液态玻璃：与 Miuix 版同一组开关，条件显示保持一致。
            AppCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.BlurOn,
                            title = stringResource(R.string.settings_enable_blur),
                            summary = stringResource(R.string.settings_enable_blur_summary),
                            checked = uiState.enableBlur,
                            onCheckedChange = actions.onSetEnableBlur,
                        )
                    },
                    {
                        AnimatedVisibility(visible = uiState.enableBlur) {
                            AppDropdown(
                                icon = Icons.TwoTone.Tune,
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
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.CallToAction,
                            title = stringResource(R.string.settings_floating_bottom_bar),
                            summary = stringResource(R.string.settings_floating_bottom_bar_summary),
                            checked = uiState.enableFloatingBottomBar,
                            onCheckedChange = actions.onSetEnableFloatingBottomBar,
                        )
                    },
                    {
                        AnimatedVisibility(
                            visible = uiState.enableFloatingBottomBar &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            AppSettingItem(
                                icon = Icons.TwoTone.WaterDrop,
                                title = stringResource(R.string.settings_enable_glass),
                                summary = stringResource(R.string.settings_enable_glass_summary),
                                checked = uiState.enableFloatingBottomBarBlur,
                                onCheckedChange = actions.onSetEnableFloatingBottomBarBlur,
                            )
                        }
                    },
                ),
            )

            Spacer(
                modifier = Modifier.height(
                    16.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()
                )
            )
        }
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
                .background(colors.background)
                .border(Dp.Hairline, colors.divider, shape)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CouiText(
                text = stringResource(R.string.app_name),
                fontSize = 11.sp,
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
                listOf(Icons.Rounded.Home, Icons.Rounded.Lock, Icons.Rounded.Settings).forEach { icon ->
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
