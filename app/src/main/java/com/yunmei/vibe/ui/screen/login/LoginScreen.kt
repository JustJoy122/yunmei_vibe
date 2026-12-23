package com.yunmei.vibe.ui.screen.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.login.LoginScreenItos
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.Route

@Composable
fun LoginScreen() {
    val viewModel = viewModel<LoginViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val context = LocalContext.current

    // 登录成功 → 进入主界面。
    LaunchedEffect(Unit) {
        viewModel.finished.collect {
            navigator.replaceAll(listOf(Route.Main))
        }
    }

    val actions = LoginActions(
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSaveCurrentChange = viewModel::onSaveCurrentChange,
        onLogin = viewModel::login,
        onPickSchool = viewModel::pickSchool,
        onPickLock = viewModel::pickLock,
        onToggleShowPassword = viewModel::onToggleShowPassword,
        onSkipSelection = viewModel::skipSelection,
        onMessageShown = viewModel::onMessageShown,
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> LoginScreenMiuix(uiState, actions)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            LoginScreenItos(uiState, actions)
        } else {
            LoginScreenCoui(uiState, actions)
        }
        else -> LoginScreenMaterial(uiState, actions)
    }
}
