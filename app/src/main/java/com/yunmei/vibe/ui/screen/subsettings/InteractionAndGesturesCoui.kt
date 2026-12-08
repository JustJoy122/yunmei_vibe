/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「交互与手势」页面。
 *
 * 与 Material/Miuix 两版共用同一份 UiState/Actions，差别只在骨架与行的外观：
 * 顶栏走 AppTopBar（COUI 内部是 COUIScrollBehavior + TopAppBar），
 * 分组走 AppCard（COUI 内部是 COUI Card），行一律用 AppSettingItem / AppSlider / AppDropdown。
 */

package com.yunmei.vibe.ui.screen.subsettings

import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.background
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.MenuOpen
import androidx.compose.material.icons.twotone.Description
import androidx.compose.material.icons.twotone.GraphicEq
import androidx.compose.material.icons.twotone.KeyOff
import androidx.compose.material.icons.twotone.LocationOff
import androidx.compose.material.icons.twotone.NotificationsActive
import androidx.compose.material.icons.twotone.NotificationsOff
import androidx.compose.material.icons.twotone.SwapHoriz
import androidx.compose.material.icons.twotone.Swipe
import androidx.compose.material.icons.twotone.Vibration
import androidx.compose.material.icons.twotone.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSlider
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import io.github.suqi8.coui.kmp.basic.Text as CouiText

/** 通知保留时长的档位，与 Material 版保持一致。 */
private val NOTIFICATION_CLEAR_DELAYS = listOf(0, 5, 10, 20, 30)

@Composable
fun InteractionAndGesturesCoui(
    state: InteractionAndGesturesUiState,
    actions: InteractionAndGesturesActions,
) {
    val uiState = state.uiState
    val topBar = rememberAppTopBarState()
    val navBars = WindowInsets.navigationBars.asPaddingValues()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.background)
            .appTopBarNestedScroll(topBar)
    ) {
        AppTopBar(
            title = stringResource(R.string.settings_open_interaction_gestures),
            state = topBar,
            onBack = actions.onBack,
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .animateContentSize()
        ) {
            CouiGroupHeader(stringResource(R.string.settings_interaction_haptics))

            AppCard(
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.Vibration,
                            title = stringResource(R.string.settings_enable_haptics),
                            summary = stringResource(R.string.settings_enable_haptics_summary),
                            checked = uiState.enableHaptics,
                            hapticScene = HapticType.TOGGLE,
                            onCheckedChange = actions.onSetEnableHaptics,
                        )
                    },
                )
            )

            AnimatedVisibility(visible = uiState.enableHaptics) {
                AppCard(
                    modifier = Modifier.padding(top = 8.dp),
                    items = listOf(
                        {
                            AppSlider(
                                icon = Icons.TwoTone.GraphicEq,
                                title = stringResource(R.string.settings_haptic_intensity),
                                summary = stringResource(R.string.settings_haptic_intensity_summary),
                                value = uiState.hapticIntensity.toFloat(),
                                valueRange = 0f..100f,
                                valueText = "${uiState.hapticIntensity}%",
                                onValueChangeFinished = {
                                    actions.onSetHapticIntensity(it.toInt())
                                },
                            )
                        },
                    )
                )
            }

            val clearDelayItems = listOf(
                stringResource(R.string.settings_notification_clear_never),
                stringResource(R.string.settings_notification_clear_5s),
                stringResource(R.string.settings_notification_clear_10s),
                stringResource(R.string.settings_notification_clear_20s),
                stringResource(R.string.settings_notification_clear_30s),
            )
            AppCard(
                modifier = Modifier.padding(top = 8.dp),
                items = listOf(
                    {
                        AppDropdown(
                            icon = Icons.TwoTone.NotificationsActive,
                            title = stringResource(R.string.settings_notification_clear_delay),
                            items = clearDelayItems,
                            selectedIndex = NOTIFICATION_CLEAR_DELAYS
                                .indexOf(uiState.notificationClearDelaySec)
                                .coerceAtLeast(0),
                            onItemSelected = { index ->
                                actions.onSetNotificationClearDelaySec(NOTIFICATION_CLEAR_DELAYS[index])
                            },
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.NotificationsOff,
                            title = stringResource(R.string.settings_auto_clear_on_success),
                            summary = stringResource(R.string.settings_auto_clear_on_success_summary),
                            checked = uiState.autoClearOnSuccess,
                            onCheckedChange = actions.onSetAutoClearOnSuccess,
                        )
                    },
                )
            )

            CouiGroupHeader(stringResource(R.string.settings_interaction_gestures))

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

            AppCard(
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.AutoMirrored.TwoTone.MenuOpen,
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
                    },
                )
            )

            AnimatedVisibility(visible = uiState.enablePredictiveBack) {
                AppCard(
                    modifier = Modifier.padding(top = 8.dp),
                    items = listOf(
                        {
                            AppDropdown(
                                icon = Icons.TwoTone.Description,
                                title = stringResource(R.string.settings_predictive_back_animation),
                                items = animationItems,
                                selectedIndex = animations.indexOf(currentAnimation).coerceAtLeast(0),
                                onItemSelected = { index ->
                                    actions.onSetPredictiveBackAnimation(animations[index].value)
                                },
                            )
                        },
                        {
                            AnimatedVisibility(visible = currentAnimation == PredictiveBackAnimation.SCALE) {
                                AppDropdown(
                                    icon = Icons.TwoTone.SwapHoriz,
                                    title = stringResource(R.string.settings_predictive_back_direction),
                                    items = directionItems,
                                    selectedIndex = directions.indexOf(currentDirection).coerceAtLeast(0),
                                    onItemSelected = { index ->
                                        actions.onSetPredictiveBackExitDirection(directions[index].value)
                                    },
                                )
                            }
                        },
                    )
                )
            }

            AppCard(
                modifier = Modifier.padding(top = 8.dp),
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.Swipe,
                            title = stringResource(R.string.settings_enable_swipe_dismiss),
                            summary = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                            checked = uiState.enableSwipeDismiss,
                            onCheckedChange = actions.onSetEnableSwipeDismiss,
                        )
                    },
                    {
                        AppDropdown(
                            icon = Icons.TwoTone.ViewCarousel,
                            title = stringResource(R.string.settings_pager_gesture_mode),
                            items = listOf(
                                stringResource(R.string.settings_pager_gesture_native),
                                stringResource(R.string.settings_pager_gesture_cross_axis),
                                stringResource(R.string.settings_pager_gesture_ios_like),
                            ),
                            selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                            onItemSelected = actions.onSetPagerInterceptionMode,
                        )
                    },
                )
            )

            CouiGroupHeader(stringResource(R.string.settings_interaction_home))

            AppCard(
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.LocationOff,
                            title = stringResource(R.string.settings_hide_sign),
                            checked = state.hideSign,
                            onCheckedChange = actions.onSetHideSign,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.KeyOff,
                            title = stringResource(R.string.settings_hide_code),
                            checked = state.hideCode,
                            onCheckedChange = actions.onSetHideCode,
                        )
                    },
                )
            )

            Spacer(modifier = Modifier.height(16.dp + navBars.calculateBottomPadding()))
        }
    }
}

/** 分组小标题：与 AppCard 的标题间距口径一致（上 20 / 下 8）。 */
@Composable
private fun CouiGroupHeader(text: String) {
    CouiText(
        text = text,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 8.dp),
    )
}
