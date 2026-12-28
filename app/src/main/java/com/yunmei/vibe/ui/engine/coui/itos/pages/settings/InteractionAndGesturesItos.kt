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
 * 条件显隐（震动强度、返回动画样式/方向）在页面侧按条件注册 item，
 * 使 AppCard 的 Kit Group 分隔线只画在真正可见的行之间。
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yunmei.vibe.R
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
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
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = stringResource(R.string.settings_open_interaction_gestures),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            val clearDelayItems = listOf(
                stringResource(R.string.settings_notification_clear_never),
                stringResource(R.string.settings_notification_clear_5s),
                stringResource(R.string.settings_notification_clear_10s),
                stringResource(R.string.settings_notification_clear_20s),
                stringResource(R.string.settings_notification_clear_30s),
            )

            AppCard(title = stringResource(R.string.settings_interaction_haptics)) {
                item {
                    AppSettingItem(
                        icon = ItosIcons.Haptics,
                        title = stringResource(R.string.settings_enable_haptics),
                        summary = stringResource(R.string.settings_enable_haptics_summary),
                        checked = uiState.enableHaptics,
                        hapticScene = HapticType.TOGGLE,
                        onCheckedChange = actions.onSetEnableHaptics,
                    )
                }
                if (uiState.enableHaptics) {
                    item {
                        var showIntensityDialog by rememberSaveable { mutableStateOf(false) }
                        AppSlider(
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
                    AppSettingItem(
                        icon = ItosIcons.VolumeOff,
                        title = stringResource(R.string.settings_auto_clear_on_success),
                        summary = stringResource(R.string.settings_auto_clear_on_success_summary),
                        checked = uiState.autoClearOnSuccess,
                        onCheckedChange = actions.onSetAutoClearOnSuccess,
                    )
                }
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

            AppCard(title = stringResource(R.string.settings_interaction_gestures)) {
                item {
                    AppSettingItem(
                        icon = ItosIcons.ListView,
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
                if (uiState.enablePredictiveBack) {
                    item {
                        AppDropdown(
                            icon = ItosIcons.File,
                            title = stringResource(R.string.settings_predictive_back_animation),
                            items = animationItems,
                            selectedIndex = animations.indexOf(currentAnimation).coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetPredictiveBackAnimation(animations[index].value)
                            },
                        )
                    }
                }
                if (uiState.enablePredictiveBack &&
                    currentAnimation == PredictiveBackAnimation.SCALE
                ) {
                    item {
                        AppDropdown(
                            icon = ItosIcons.ConvertFile,
                            title = stringResource(R.string.settings_predictive_back_direction),
                            items = directionItems,
                            selectedIndex = directions.indexOf(currentDirection).coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetPredictiveBackExitDirection(directions[index].value)
                            },
                        )
                    }
                }
                item {
                    AppSettingItem(
                        icon = ItosIcons.Tune,
                        title = stringResource(R.string.settings_enable_swipe_dismiss),
                        summary = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                        checked = uiState.enableSwipeDismiss,
                        onCheckedChange = actions.onSetEnableSwipeDismiss,
                    )
                }
                item {
                    AppDropdown(
                        icon = ItosIcons.GridView,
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

            AppCard(title = stringResource(R.string.settings_interaction_home)) {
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
