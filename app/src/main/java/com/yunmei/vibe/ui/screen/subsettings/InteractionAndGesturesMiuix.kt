package com.yunmei.vibe.ui.screen.subsettings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyOff
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.util.BlurredBar
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import androidx.compose.runtime.saveable.rememberSaveable
import com.yunmei.vibe.ui.component.miuix.ScaleDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import androidx.compose.runtime.mutableStateOf
import top.yukonga.miuix.kmp.basic.Text

/** 通知保留时长下拉的可选档位（秒），0 表示不自动清除。 */
private val NOTIFICATION_CLEAR_DELAYS = listOf(0, 5, 10, 20, 30)

/**
 * 「交互与手势」二级页（Miuix）。
 *
 * 三组：触感与通知 / 手势与返回 / 首页元素。
 * 条件项统一用 [AnimatedVisibility]，卡片本身加 `animateContentSize()`，
 * 避免开关切换时下方内容瞬移。
 */
@Composable
fun InteractionAndGesturesMiuix(
    state: InteractionAndGesturesUiState,
    actions: InteractionAndGesturesActions,
) {
    val topBar = rememberAppTopBarState()
    val uiState = state.uiState
    val context = LocalContext.current
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface

    Scaffold(
        topBar = {
            BlurredBar(backdrop) {
                AppTopBar(
                    title = stringResource(R.string.settings_open_interaction_gestures),
                    state = topBar,
                    barColor = barColor,
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(modifier = Modifier) {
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
                    Spacer(Modifier.height(12.dp))

                    // ── 触感与通知 ──────────────────────────────────────────────
                    AppCard(
                        title = stringResource(R.string.settings_interaction_haptics),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        item {
                            SwitchPreference(
                                title = stringResource(R.string.settings_enable_haptics),
                                summary = stringResource(R.string.settings_enable_haptics_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.Vibration,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(R.string.settings_enable_haptics),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enableHaptics,
                                onCheckedChange = {
                                    actions.onSetEnableHaptics(it)
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                },
                            )

                            // 强度只在总开关开启时出现；拖动期间只改本地值，松手才写偏好。
                            AnimatedVisibility(visible = uiState.enableHaptics) {
                                var sliderValue by remember(uiState.hapticIntensity) {
                                    mutableFloatStateOf(uiState.hapticIntensity.toFloat())
                                }
                                var showIntensityDialog by rememberSaveable { mutableStateOf(false) }
                                ArrowPreference(
                                    title = stringResource(R.string.settings_haptic_intensity),
                                    summary = stringResource(R.string.settings_haptic_intensity_summary),
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.GraphicEq,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(R.string.settings_haptic_intensity),
                                            tint = colorScheme.onBackground,
                                        )
                                    },
                                    endActions = {
                                        Text(
                                            text = "${sliderValue.roundToInt()}%",
                                            color = colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = { showIntensityDialog = !showIntensityDialog },
                                    holdDownState = showIntensityDialog,
                                    bottomAction = {
                                        Slider(
                                            value = sliderValue,
                                            onValueChange = { sliderValue = it },
                                            onValueChangeFinished = {
                                                AppHaptics.perform(context, HapticType.TAP)
                                                actions.onSetHapticIntensity(sliderValue.roundToInt())
                                            },
                                            valueRange = 0f..100f,
                                            hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                                        )
                                    },
                                )
                                ScaleDialog(
                                    show = showIntensityDialog,
                                    onDismissRequest = { showIntensityDialog = false },
                                    volumeState = { uiState.hapticIntensity / 100f },
                                    onVolumeChange = { actions.onSetHapticIntensity((it * 100).roundToInt()) },
                                    title = stringResource(R.string.settings_haptic_intensity),
                                    minPercent = 0,
                                    maxPercent = 100,
                                )
                            }

                            val clearDelayItems = listOf(
                                stringResource(R.string.settings_notification_clear_never),
                                stringResource(R.string.settings_notification_clear_5s),
                                stringResource(R.string.settings_notification_clear_10s),
                                stringResource(R.string.settings_notification_clear_20s),
                                stringResource(R.string.settings_notification_clear_30s),
                            )
                            OverlayDropdownPreference(
                                title = stringResource(R.string.settings_notification_clear_delay),
                                items = clearDelayItems,
                                startAction = {
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(R.string.settings_notification_clear_delay),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                selectedIndex = NOTIFICATION_CLEAR_DELAYS
                                    .indexOf(uiState.notificationClearDelaySec)
                                    .coerceAtLeast(0),
                                onSelectedIndexChange = { index ->
                                AppHaptics.perform(context, HapticType.TAP)
                                    actions.onSetNotificationClearDelaySec(NOTIFICATION_CLEAR_DELAYS[index])
                                },
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_auto_clear_on_success),
                                summary = stringResource(R.string.settings_auto_clear_on_success_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.NotificationsOff,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(R.string.settings_auto_clear_on_success),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.autoClearOnSuccess,
                                onCheckedChange = { value ->
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                    actions.onSetAutoClearOnSuccess(value)
                                },
                            )
                        }
                    }

                    // ── 手势与返回 ──────────────────────────────────────────────
                    AppCard(
                        title = stringResource(R.string.settings_interaction_gestures),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        item {
                                                    // 预测性返回：全版本显示。Android 14 以下没有系统跟手预览，summary 里说明差异。
                                                    SwitchPreference(
                                                        title = stringResource(id = R.string.settings_enable_predictive_back),
                                                        summary = stringResource(
                                                            id = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                                                R.string.settings_enable_predictive_back_summary
                                                            } else {
                                                                R.string.settings_enable_predictive_back_summary_legacy
                                                            }
                                                        ),
                                                        startAction = {
                                                            Icon(
                                                                Icons.AutoMirrored.Rounded.MenuOpen,
                                                                modifier = Modifier.padding(end = 6.dp),
                                                                contentDescription = stringResource(id = R.string.settings_enable_predictive_back),
                                                                tint = colorScheme.onBackground,
                                                            )
                                                        },
                                                        checked = uiState.enablePredictiveBack,
                                                        onCheckedChange = { value ->
                                                            AppHaptics.perform(context, HapticType.TOGGLE)
                                                            actions.onSetEnablePredictiveBack(value)
                                                        },
                                                    )
                                                    // 开关 + 菜单联动：开关关闭即不启用返回动画，两条菜单整组收起。
                                                    AnimatedVisibility(visible = uiState.enablePredictiveBack) {
                                                        Column {
                                                            val animations = PredictiveBackAnimation.entries
                                                            val directions = PredictiveBackExitDirection.entries
                                                            val currentAnimation =
                                                                PredictiveBackAnimation.fromValueOrDefault(uiState.predictiveBackAnimation)
                                                            val currentDirection =
                                                                PredictiveBackExitDirection.fromValueOrDefault(uiState.predictiveBackExitDirection)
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
                                                            OverlayDropdownPreference(
                                                                title = stringResource(R.string.settings_predictive_back_animation),
                                                                items = animationItems,
                                                                startAction = {
                                                                    Icon(
                                                                        Icons.Rounded.Description,
                                                                        modifier = Modifier.padding(end = 6.dp),
                                                                        contentDescription = stringResource(R.string.settings_predictive_back_animation),
                                                                        tint = colorScheme.onBackground,
                                                                    )
                                                                },
                                                                selectedIndex = animations.indexOf(currentAnimation).coerceAtLeast(0),
                                                                onSelectedIndexChange = { index ->
                                                                AppHaptics.perform(context, HapticType.TAP)
                                                                    actions.onSetPredictiveBackAnimation(animations[index].value)
                                                                },
                                                            )
                                                            AnimatedVisibility(visible = currentAnimation == PredictiveBackAnimation.SCALE) {
                                                                OverlayDropdownPreference(
                                                                    title = stringResource(R.string.settings_predictive_back_direction),
                                                                    items = directionItems,
                                                                    startAction = {
                                                                        Icon(
                                                                            Icons.Rounded.SwapHoriz,
                                                                            modifier = Modifier.padding(end = 6.dp),
                                                                            contentDescription = stringResource(R.string.settings_predictive_back_direction),
                                                                            tint = colorScheme.onBackground,
                                                                        )
                                                                    },
                                                                    selectedIndex = directions.indexOf(currentDirection).coerceAtLeast(0),
                                                                    onSelectedIndexChange = { index ->
                                                                    AppHaptics.perform(context, HapticType.TAP)
                                                                        actions.onSetPredictiveBackExitDirection(directions[index].value)
                                                                    },
                                                                )
                                                            }
                                                        }
                                                    }

                                                    SwitchPreference(
                                                        title = stringResource(id = R.string.settings_enable_swipe_dismiss),
                                                        summary = stringResource(id = R.string.settings_enable_swipe_dismiss_summary),
                                                        startAction = {
                                                            Icon(
                                                                Icons.Rounded.Swipe,
                                                                modifier = Modifier.padding(end = 6.dp),
                                                                contentDescription = stringResource(id = R.string.settings_enable_swipe_dismiss),
                                                                tint = colorScheme.onBackground,
                                                            )
                                                        },
                                                        checked = uiState.enableSwipeDismiss,
                                                        onCheckedChange = { value ->
                                                            AppHaptics.perform(context, HapticType.TOGGLE)
                                                            actions.onSetEnableSwipeDismiss(value)
                                                        },
                                                    )
                                                    OverlayDropdownPreference(
                                                        title = stringResource(id = R.string.settings_pager_gesture_mode),
                                                        items = listOf(
                                                            stringResource(id = R.string.settings_pager_gesture_native),
                                                            stringResource(id = R.string.settings_pager_gesture_cross_axis),
                                                            stringResource(id = R.string.settings_pager_gesture_ios_like),
                                                        ),
                                                        startAction = {
                                                            Icon(
                                                                Icons.Rounded.ViewCarousel,
                                                                modifier = Modifier.padding(end = 6.dp),
                                                                contentDescription = stringResource(id = R.string.settings_pager_gesture_mode),
                                                                tint = colorScheme.onBackground,
                                                            )
                                                        },
                                                        selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                                                        onSelectedIndexChange = { index ->
                            AppHaptics.perform(context, HapticType.TAP)
                             actions.onSetPagerInterceptionMode(index)
                            },
                                                    )
                        }
                    }

                    // ── 首页元素 ────────────────────────────────────────────────
                    AppCard(
                        title = stringResource(R.string.settings_interaction_home),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        item {
                            SwitchPreference(
                                title = stringResource(R.string.settings_hide_sign),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.LocationOff,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(R.string.settings_hide_sign),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = state.hideSign,
                                onCheckedChange = { value ->
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                    actions.onSetHideSign(value)
                                },
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_hide_code),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.KeyOff,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(R.string.settings_hide_code),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = state.hideCode,
                                onCheckedChange = { value ->
                                    AppHaptics.perform(context, HapticType.TOGGLE)
                                    actions.onSetHideCode(value)
                                },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
