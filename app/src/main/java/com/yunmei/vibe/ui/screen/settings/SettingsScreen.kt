package com.yunmei.vibe.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.settings.SettingPagerItos
import com.yunmei.vibe.ui.navigation.Navigator
import com.yunmei.vibe.ui.navigation.Route
import com.yunmei.vibe.ui.viewmodel.SettingsViewModel

@Composable
fun SettingPager(
    navigator: Navigator,
    bottomInnerPadding: Dp,
) {
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val functionalState by viewModel.functionalState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val state = SettingsScreenState(
        secureStoreAvailable = uiState.secureStoreAvailable,
        uiMode = uiState.uiMode,

        settings = functionalState.settings,
        enableHaptics = uiState.enableHaptics,
        hapticIntensity = uiState.hapticIntensity,
    )

    val removeAccountTitle = stringResource(R.string.settings_remove_account)
    val confirmText = stringResource(R.string.confirm)
    val cancelText = stringResource(R.string.cancel)

    val actions = remember(viewModel, navigator, scope, removeAccountTitle, confirmText, cancelText) {
        SettingsScreenActions(
        onOpenSoftwareUpdate = { navigator.push(Route.SoftwareUpdate) },
        onSetUiModeIndex = { index ->
            viewModel.setUiMode(
                when (index) {
                    0 -> UiMode.Miuix.value
                    1 -> UiMode.Material.value
                    else -> UiMode.Coui.value
                }
            )
        },
        onOpenVisualAndTheme = { navigator.push(Route.VisualAndTheme) },
        onOpenInteractionAndGestures = { navigator.push(Route.InteractionAndGestures) },
        onOpenAbout = { navigator.push(Route.About) },
        onOpenUnlockSettings = { navigator.push(Route.UnlockSettings) },
        onOpenCodeAndSignSettings = { navigator.push(Route.CodeAndSignSettings) },
        onSetHideSign = viewModel::setHideSign,
        onSetHideCode = viewModel::setHideCode,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingPagerMiuix(state, actions, bottomInnerPadding)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            SettingPagerItos(state, actions, bottomInnerPadding)
        } else {
            SettingPagerCoui(state, actions, bottomInnerPadding)
        }
        else -> SettingPagerMaterial(state, actions, bottomInnerPadding)
    }
}
