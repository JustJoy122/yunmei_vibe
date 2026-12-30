/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「交互与手势」页面。
 *
 * 与 *Coui / Material / Miuix 各版共用同一份 UiState/Actions，差别只在骨架与图标：
 * 顶栏走 ItosScreenTemplate（Kit LargeTopAppBar 大标题），分组走 AppCard（Kit Group），
 * 行一律用 AppSettingItem / AppSlider / AppDropdown（common 门面按 LocalCouiEngine 分派）。
 *
 * 条件显隐（震动强度、返回动画样式/方向）通过 AppCard 的 item(visible = ...) 交给中间件，
 * 隐藏行保留退场动画，分隔线只画在真正可见的行之间。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.scroll.couiVerticalScroll
import com.yunmei.vibe.R
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.screen.subsettings.InteractionAndGesturesActions
import com.yunmei.vibe.ui.screen.subsettings.InteractionAndGesturesUiState

/** 通知保留时长的档位，与 Material 版保持一致。 */
private val NOTIFICATION_CLEAR_DELAYS = listOf(0, 5, 10, 20, 30)

@Composable
fun InteractionAndGesturesItos(
    state: InteractionAndGesturesUiState,
    actions: InteractionAndGesturesActions,
) {
    val uiState = state.uiState

    ItosScreenTemplate(
        title = stringResource(R.string.settings_open_interaction_gestures),
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .couiVerticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            val clearDelayItems = listOf(
                stringResource(R.string.settings_notification_clear_never),
                stringResource(R.string.settings_notification_clear_5s),
                stringResource(R.string.settings_notification_clear_10s),
                stringResource(R.string.settings_notification_clear_20s),
                stringResource(R.string.settings_notification_clear_30s),
            )

            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_interaction_haptics),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    AppSettingItem(
                        // 触感反馈（云莓产品项，EO无对应；图标待裁决）：ItosEO 没有触感/振动图标。
                        // 这里借用的 Icons.Rounded.Swipe 在 EO 是「上滑关闭」（ColorPaletteScreenCoui.kt:298），
                        // 不是触感语义；本轮保留原图标不改，等设计裁决。
                        icon = ItosIcons.Swipe,
                        title = stringResource(R.string.settings_enable_haptics),
                        summary = stringResource(R.string.settings_enable_haptics_summary),
                        checked = uiState.enableHaptics,
                        hapticScene = HapticType.TOGGLE,
                        onCheckedChange = actions.onSetEnableHaptics,
                    )
                }
                item {
                    AppDropdown(
                        icon = ItosIcons.Messages,
                        title = stringResource(R.string.settings_notification_clear_delay),
                        items = clearDelayItems,
                        selectedIndex = NOTIFICATION_CLEAR_DELAYS
                            .indexOf(uiState.notificationClearDelaySec)
                            .coerceAtLeast(0),
                        onItemSelected = { index ->
                            actions.onSetNotificationClearDelaySec(NOTIFICATION_CLEAR_DELAYS[index])
                        },
                    )
                }
                item {
                    // 云莓产品项，EO无对应：ItosEO 无「成功后自动清除」设置。
                    // 图标保留 Material 的 VolumeOff（静音≠自动清除，Kit 无静音图标），待裁决。
                    AppSettingItem(
                        icon = ItosIcons.VolumeOff,
                        title = stringResource(R.string.settings_auto_clear_on_success),
                        summary = stringResource(R.string.settings_auto_clear_on_success_summary),
                        checked = uiState.autoClearOnSuccess,
                        onCheckedChange = actions.onSetAutoClearOnSuccess,
                    )
                }
            }

            // 触感强度滑块：Itos 的 AppSlider 是独立 TonalCard（自带外层 horizontal 16dp，见 AppSlider.kt
            // 的 AppSliderItos），不能放在 AppCard 内，与 ItosEO 的 AppearanceSliderCard 一样作为顶层项。
            // 仍受上方「触感反馈」开关控制，沿用原名/值域/百分比输入；放在「触感与通知」卡之后（EO 的
            // 滑块卡都在分组之后）。底部 13dp 补出与下一张 AppCard 的 EO 顶层间距（AppCard 只自带自身底部）。
            if (uiState.enableHaptics) {
                var showIntensityDialog by rememberSaveable { mutableStateOf(false) }
                AppSlider(
                    modifier = Modifier.padding(bottom = 13.dp),
                    icon = ItosIcons.Tune,
                    title = stringResource(R.string.settings_haptic_intensity),
                    summary = stringResource(R.string.settings_haptic_intensity_summary),
                    value = uiState.hapticIntensity.toFloat(),
                    valueRange = 0f..100f,
                    valueText = "${uiState.hapticIntensity}%",
                    onClickValue = { showIntensityDialog = true },
                    holdDownState = showIntensityDialog,
                    onValueChangeFinished = {
                        actions.onSetHapticIntensity(it.toInt())
                    },
                )
                PercentDialogItos(
                    show = showIntensityDialog,
                    onDismissRequest = { showIntensityDialog = false },
                    volumeState = { uiState.hapticIntensity / 100f },
                    onVolumeChange = { actions.onSetHapticIntensity((it * 100).toInt()) },
                    title = stringResource(R.string.settings_haptic_intensity),
                    minPercent = 0,
                    maxPercent = 100,
                )
            }

            val animations = PredictiveBackAnimation.entries
            val directions = PredictiveBackExitDirection.entries
            val currentAnimation = PredictiveBackAnimation.fromValueOrDefault(uiState.predictiveBackAnimation)
            val currentDirection = PredictiveBackExitDirection.fromValueOrDefault(uiState.predictiveBackExitDirection)
            val animationItems = listOf(
                stringResource(R.string.settings_predictive_back_animation_aosp),
                stringResource(R.string.settings_predictive_back_animation_miuix),
                stringResource(R.string.settings_predictive_back_animation_scale),
                stringResource(R.string.settings_predictive_back_animation_classic),
            )
            val directionItems = listOf(
                stringResource(R.string.settings_predictive_back_direction_follow_gesture),
                stringResource(R.string.settings_predictive_back_direction_always_right),
                stringResource(R.string.settings_predictive_back_direction_always_left),
            )

            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_interaction_gestures),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    AppSettingItem(
                        // 预测性返回：ItosEO ColorPaletteScreenCoui.kt:267 用 Icons.AutoMirrored.Rounded.MenuOpen。
                        icon = ItosIcons.MenuOpen,
                        title = stringResource(R.string.settings_enable_predictive_back),
                        summary = stringResource(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                R.string.settings_enable_predictive_back_summary
                            } else {
                                R.string.settings_enable_predictive_back_summary_legacy
                            }
                        ),
                        checked = uiState.enablePredictiveBack,
                        onCheckedChange = actions.onSetEnablePredictiveBack,
                    )
                }
                // 条件行：visible 驱动显隐（保留退场动画，分隔线随行收）。
                item(
                    key = "predictive_back_animation",
                    visible = uiState.enablePredictiveBack,
                ) {
                        AppDropdown(
                            // 云莓产品项，EO无对应（图标待裁决）：ItosEO 无「返回动画样式」设置；
                            // File(Description) 是文档图标，不代表动画语义，本轮保留不改。
                            icon = ItosIcons.File,
                            title = stringResource(R.string.settings_predictive_back_animation),
                            items = animationItems,
                            selectedIndex = animations.indexOf(currentAnimation).coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetPredictiveBackAnimation(animations[index].value)
                            },
                        )
                    }
                // 条件行：visible 驱动显隐（保留退场动画，分隔线随行收）。
                item(
                    key = "predictive_back_direction",
                    visible = uiState.enablePredictiveBack &&
                        currentAnimation == PredictiveBackAnimation.SCALE,
                ) {
                        AppDropdown(
                            // 云莓产品项，EO无对应：ItosEO 无「返回方向」设置；图标保留 ConvertFile。
                            icon = ItosIcons.ConvertFile,
                            title = stringResource(R.string.settings_predictive_back_direction),
                            items = directionItems,
                            selectedIndex = directions.indexOf(currentDirection).coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetPredictiveBackExitDirection(directions[index].value)
                            },
                        )
                    }
                item {
                    AppSettingItem(
                        // 上滑关闭：ItosEO ColorPaletteScreenCoui.kt:298 用 Icons.Rounded.Swipe。
                        icon = ItosIcons.Swipe,
                        title = stringResource(R.string.settings_enable_swipe_dismiss),
                        summary = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                        checked = uiState.enableSwipeDismiss,
                        onCheckedChange = actions.onSetEnableSwipeDismiss,
                    )
                }
                item {
                    AppDropdown(
                        // 页面切换手势：ItosEO ColorPaletteScreenCoui.kt:307 用 Icons.Rounded.ViewCarousel。
                        // items 里的 ios_like 是云莓扩展档（EO 仅 native / cross_axis 两档），保留。
                        icon = ItosIcons.ViewCarousel,
                        title = stringResource(R.string.settings_pager_gesture_mode),
                        items = listOf(
                            stringResource(R.string.settings_pager_gesture_native),
                            stringResource(R.string.settings_pager_gesture_cross_axis),
                            stringResource(R.string.settings_pager_gesture_ios_like),
                        ),
                        selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                        onItemSelected = actions.onSetPagerInterceptionMode,
                    )
                }
            }

            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.settings_interaction_home),
                dividerStartIndent = 56.dp,
            ) {
                item {
                    AppSettingItem(
                        icon = ItosIcons.Location,
                        title = stringResource(R.string.settings_hide_sign),
                        checked = state.hideSign,
                        onCheckedChange = actions.onSetHideSign,
                    )
                }
                item {
                    AppSettingItem(
                        icon = ItosIcons.Lock,
                        title = stringResource(R.string.settings_hide_code),
                        checked = state.hideCode,
                        onCheckedChange = actions.onSetHideCode,
                    )
                }
            }
        }
    }
}
