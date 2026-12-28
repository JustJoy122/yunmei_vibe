package com.yunmei.vibe.ui.screen.subsettings

import com.yunmei.vibe.ui.navigation.safePop
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.settings.InteractionAndGesturesItos
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.PendingRouteHolder
import com.yunmei.vibe.ui.navigation.Route
import com.yunmei.vibe.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 开关动画播完后再应用 `setEnableOnBackInvokedCallback`：
 * 该隐藏 API 需要新的 Activity 窗口才生效，但同步 `recreate()` 会把模板 Switch 的切换动画直接打断。
 * 与主题设置页保持同一套处理（时长对齐 M3 / Miuix Switch 的标准过渡）。
 */
private const val PREDICTIVE_BACK_APPLY_DELAY_MS = 320L

@Composable
fun InteractionAndGesturesScreen() {
    val navigator = LocalNavigator.current
    val activity = LocalActivity.current
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val functionalState by viewModel.functionalState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val state = InteractionAndGesturesUiState(
        uiState = uiState,
        hideSign = functionalState.settings.hideSign,
        hideCode = functionalState.settings.hideCode,
    )

    // dropUnlessResumed 本身是 @Composable，不能放进 remember 块内：先取出再作为 key 传入。
    val onBack = navigator.safePop()
    val actions = remember(viewModel, navigator, activity, onBack) {
        InteractionAndGesturesActions(
            onBack = onBack,
            onSetEnableHaptics = viewModel::setEnableHaptics,
            onSetHapticIntensity = viewModel::setHapticIntensity,
            onSetNotificationClearDelaySec = viewModel::setNotificationClearDelaySec,
            onSetAutoClearOnSuccess = viewModel::setAutoClearOnSuccess,
            onSetEnablePredictiveBack = { enabled ->
                viewModel.setEnablePredictiveBack(enabled)
                // lifecycleScope 挂在 LifecycleOwner 上，这里显式收窄到 ComponentActivity。
                val host = activity as? ComponentActivity
                if (host == null) {
                    YunMeiApp.app.enableOnBackInvokedCallback(enabled)
                } else {
                    host.lifecycleScope.launch {
                        delay(PREDICTIVE_BACK_APPLY_DELAY_MS)
                        YunMeiApp.app.enableOnBackInvokedCallback(enabled)
                        if (!host.isFinishing && !host.isDestroyed) {
                            // 重建前记录当前路由，重建后由 MainActivity 恢复。
                            PendingRouteHolder.route = navigator.current() as? Route
                            host.recreate()
                        }
                    }
                }
            },
            onSetPredictiveBackAnimation = viewModel::setPredictiveBackAnimation,
            onSetPredictiveBackExitDirection = viewModel::setPredictiveBackExitDirection,
            onSetEnableSwipeDismiss = viewModel::setEnableSwipeDismiss,
            onSetPagerInterceptionMode = viewModel::setPagerInterceptionMode,
            onSetHideSign = viewModel::setHideSign,
            onSetHideCode = viewModel::setHideCode,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> InteractionAndGesturesMiuix(state, actions)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            InteractionAndGesturesItos(state, actions)
        } else {
            InteractionAndGesturesCoui(state, actions)
        }
        else -> InteractionAndGesturesMaterial(state, actions)
    }
}
