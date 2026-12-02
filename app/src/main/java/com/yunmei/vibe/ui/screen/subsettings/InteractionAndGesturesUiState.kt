package com.yunmei.vibe.ui.screen.subsettings

import androidx.compose.runtime.Immutable
import com.yunmei.vibe.ui.screen.settings.SettingsUiState

/**
 * 「交互与手势」二级页状态。
 *
 * 只承载交互类偏好：触感反馈、通知保留时长、返回手势与首页元素可见性。
 * 视觉与主题相关（配色、模糊、玻璃）在 [com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeScreen]。
 */
@Immutable
data class InteractionAndGesturesUiState(
    val uiState: SettingsUiState,
    /** 首页隐藏打卡按钮 / 隐藏密码按钮（来自 AppSettings）。 */
    val hideSign: Boolean = false,
    val hideCode: Boolean = false,
)

@Immutable
data class InteractionAndGesturesActions(
    val onBack: () -> Unit,
    // 触感与通知
    val onSetEnableHaptics: (Boolean) -> Unit,
    val onSetHapticIntensity: (Int) -> Unit,
    val onSetNotificationClearDelaySec: (Int) -> Unit,
    val onSetAutoClearOnSuccess: (Boolean) -> Unit,
    // 手势与返回
    val onSetEnablePredictiveBack: (Boolean) -> Unit,
    val onSetPredictiveBackAnimation: (String) -> Unit,
    val onSetPredictiveBackExitDirection: (String) -> Unit,
    val onSetEnableSwipeDismiss: (Boolean) -> Unit,
    val onSetPagerInterceptionMode: (Int) -> Unit,
    // 首页元素
    val onSetHideSign: (Boolean) -> Unit,
    val onSetHideCode: (Boolean) -> Unit,
)
