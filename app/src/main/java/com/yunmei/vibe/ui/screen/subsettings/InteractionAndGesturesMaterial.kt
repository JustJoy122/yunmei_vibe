package com.yunmei.vibe.ui.screen.subsettings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import com.yunmei.vibe.R
import com.yunmei.vibe.core.HapticScene
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import com.yunmei.vibe.ui.component.material.ScaleDialogMaterial
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.yunmei.vibe.ui.component.material.SegmentedSliderItem
import com.yunmei.vibe.ui.component.material.SegmentedSwitchItem
import kotlin.math.roundToInt
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** 通知保留时长下拉的可选档位（秒），0 表示不自动清除。 */
private val NOTIFICATION_CLEAR_DELAYS = listOf(0, 5, 10, 20, 30)

@Composable
fun InteractionAndGesturesMaterial(
    state: InteractionAndGesturesUiState,
    actions: InteractionAndGesturesActions,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val uiState = state.uiState

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            LargeFlexibleTopAppBar(
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                title = { Text(stringResource(R.string.settings_open_interaction_gestures)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { paddingValues ->
        val navBars = WindowInsets.navigationBars.asPaddingValues()
        val captionBar = WindowInsets.captionBar.asPaddingValues()

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GroupHeader(stringResource(R.string.settings_interaction_haptics))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SegmentedColumn(
                    content = listOf(
                        {
                            SegmentedSwitchItem(
                                icon = Icons.TwoTone.Vibration,
                                title = stringResource(R.string.settings_enable_haptics),
                                summary = stringResource(R.string.settings_enable_haptics_summary),
                                checked = uiState.enableHaptics,
                                hapticScene = HapticScene.TOGGLE,
                                onCheckedChange = actions.onSetEnableHaptics,
                            )
                        },
                    )
                )

                // 强度只在总开关开启时出现；用 AnimatedVisibility 保证展开/收起有过渡，
                // 而不是瞬间插入一行导致下方内容跳变。
                AnimatedVisibility(visible = uiState.enableHaptics) {
                    var showIntensityDialog by rememberSaveable { mutableStateOf(false) }
                    SegmentedColumn(
                        modifier = Modifier.padding(top = 8.dp),
                        content = listOf(
                            {
                                SegmentedSliderItem(
                                    icon = Icons.TwoTone.GraphicEq,
                                    title = stringResource(R.string.settings_haptic_intensity),
                                    summary = stringResource(R.string.settings_haptic_intensity_summary),
                                    value = uiState.hapticIntensity.toFloat(),
                                    valueRange = 0f..100f,
                                    steps = 0,
                                    valueText = "${uiState.hapticIntensity}%",
                                    onClickValue = { showIntensityDialog = true },
                                    onValueChangeFinished = {
                                        actions.onSetHapticIntensity(it.roundToInt())
                                    },
                                )
                                ScaleDialogMaterial(
                                    show = showIntensityDialog,
                                    onDismissRequest = { showIntensityDialog = false },
                                    volumeState = { uiState.hapticIntensity / 100f },
                                    onVolumeChange = {
                                        actions.onSetHapticIntensity((it * 100).roundToInt())
                                    },
                                    title = stringResource(R.string.settings_haptic_intensity),
                                    minPercent = 0,
                                    maxPercent = 100,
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
                SegmentedColumn(
                    modifier = Modifier.padding(top = 8.dp),
                    content = listOf(
                        {
                            SegmentedDropdownItem(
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
                            SegmentedSwitchItem(
                                icon = Icons.TwoTone.NotificationsOff,
                                title = stringResource(R.string.settings_auto_clear_on_success),
                                summary = stringResource(R.string.settings_auto_clear_on_success_summary),
                                checked = uiState.autoClearOnSuccess,
                                onCheckedChange = actions.onSetAutoClearOnSuccess,
                            )
                        },
                    )
                )
            }

            GroupHeader(stringResource(R.string.settings_interaction_gestures))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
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

                // 预测性返回：全版本显示。Android 14 以下没有系统跟手预览，summary 里说明差异。
                SegmentedColumn(
                    content = listOf(
                        {
                            SegmentedSwitchItem(
                                icon = Icons.AutoMirrored.TwoTone.MenuOpen,
                                title = stringResource(id = R.string.settings_enable_predictive_back),
                                summary = stringResource(
                                    id = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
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
                    SegmentedColumn(
                        modifier = Modifier.padding(top = 8.dp),
                        visibleLen = if (currentAnimation == PredictiveBackAnimation.SCALE) 2 else 1,
                        content = listOf(
                            {
                                SegmentedDropdownItem(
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
                                // 返回方向仅对「缩放」档生效。
                                AnimatedVisibility(visible = currentAnimation == PredictiveBackAnimation.SCALE) {
                                    SegmentedDropdownItem(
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

                SegmentedColumn(
                    modifier = Modifier.padding(top = 8.dp),
                    content = listOf(
                        {
                            SegmentedSwitchItem(
                                icon = Icons.TwoTone.Swipe,
                                title = stringResource(id = R.string.settings_enable_swipe_dismiss),
                                summary = stringResource(id = R.string.settings_enable_swipe_dismiss_summary),
                                checked = uiState.enableSwipeDismiss,
                                onCheckedChange = actions.onSetEnableSwipeDismiss,
                            )
                        },
                        {
                            SegmentedDropdownItem(
                                icon = Icons.TwoTone.ViewCarousel,
                                title = stringResource(id = R.string.settings_pager_gesture_mode),
                                items = listOf(
                                    stringResource(id = R.string.settings_pager_gesture_native),
                                    stringResource(id = R.string.settings_pager_gesture_cross_axis),
                                    stringResource(id = R.string.settings_pager_gesture_ios_like),
                                ),
                                selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                                onItemSelected = actions.onSetPagerInterceptionMode,
                            )
                        },
                    )
                )
            }

            GroupHeader(stringResource(R.string.settings_interaction_home))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SegmentedColumn(
                    content = listOf(
                        {
                            SegmentedSwitchItem(
                                icon = Icons.TwoTone.LocationOff,
                                title = stringResource(R.string.settings_hide_sign),
                                checked = state.hideSign,
                                onCheckedChange = actions.onSetHideSign,
                            )
                        },
                        {
                            SegmentedSwitchItem(
                                icon = Icons.TwoTone.KeyOff,
                                title = stringResource(R.string.settings_hide_code),
                                checked = state.hideCode,
                                onCheckedChange = actions.onSetHideCode,
                            )
                        },
                    )
                )
            }

            Spacer(
                modifier = Modifier.height(
                    16.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()
                )
            )
        }
    }
}

/** 分组小标题：与一级设置页的小标题同一视觉语言。 */
@Composable
private fun GroupHeader(text: String) {
    // 统一间距（全 App 唯一口径）：上方 12 + 外层 spacedBy(8) = 20，下方 0 + spacedBy(8) = 8，总距 28 保持不变。
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 0.dp),
    )
}
