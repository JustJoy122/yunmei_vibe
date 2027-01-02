package com.yunmei.vibe.ui.screen.softwareupdate

import com.yunmei.vibe.ui.navigation.safePop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.softwareupdate.SoftwareUpdateItos
import com.yunmei.vibe.ui.navigation.LocalNavigator

/**
 * 「软件更新」二级页。
 *
 * 入口在设置一级页的「通用」组；结构照 Oolong 的更新页分区：
 * 版本信息 → 更新状态 / 更新说明 → 下载源 → 底部一个主操作按钮。
 * 两套主题共用 [SoftwareUpdateUiState] 与 [SoftwareUpdateActions]，只换渲染构件。
 */
@Composable
fun SoftwareUpdateScreen() {
    val navigator = LocalNavigator.current
    val viewModel = viewModel<SoftwareUpdateViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.start() }

    val onBack = navigator.safePop()

    val actions = remember(viewModel, navigator) {
        SoftwareUpdateActions(
            onBack = onBack,
            onCheck = viewModel::check,
            onToggleAutoMirror = viewModel::toggleAutoMirror,
            onSelectManualMirror = viewModel::selectManualMirror,
            onRefreshMirrors = viewModel::refreshMirrors,
            onDownload = viewModel::download,
            onInstall = viewModel::install,
            onSkipVersion = viewModel::skipVersion,
            onToggleAutoCheck = viewModel::toggleAutoCheck,
            onSelectChannel = viewModel::selectChannel,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Material -> SoftwareUpdateMaterial(state, actions)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            SoftwareUpdateItos(state, actions)
        } else {
            SoftwareUpdateCoui(state, actions)
        }
        else -> SoftwareUpdateMiuix(state, actions)
    }
}
