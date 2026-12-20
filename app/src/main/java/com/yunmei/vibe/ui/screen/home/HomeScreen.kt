package com.yunmei.vibe.ui.screen.home

import android.os.Handler
import android.os.Looper
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.UiMessage
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone
import com.yunmei.vibe.ui.LocalSelectMainPage
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.SignLocationMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.pages.home.HomePagerItos
import com.yunmei.vibe.ui.navigation.Navigator
import com.yunmei.vibe.ui.navigation.Route
import com.yunmei.vibe.ui.util.BLE_PERMISSIONS
import com.yunmei.vibe.ui.util.LOCATION_PERMISSIONS
import com.yunmei.vibe.ui.util.PermissionNotice
import com.yunmei.vibe.ui.util.rememberPermissionRequester
import com.yunmei.vibe.ui.viewmodel.MainPagerConfig
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HomePager(
    navigator: Navigator,
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
    autoOpenTrigger: StateFlow<Long> = kotlinx.coroutines.flow.MutableStateFlow(0L),
) {
    val viewModel = viewModel<HomeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val autoExitMessage = stringResource(R.string.unlock_auto_exit)
    val bluetoothDisabledMessage = stringResource(R.string.unlock_bluetooth_disabled)
    // CompositionLocal 只能在 Composable 上下文读取：这里先取值，再交给下面的 lambda 使用。
    // 切页只走这一条链路（ViewModel 状态 → MainScreen 的 LaunchedEffect），
    // 不再额外调 MainPagerState：两处同时驱动会重复动画，也让「点一次跳两下」难以排查。
    val selectMainPage = LocalSelectMainPage.current

    var hasActivated by remember { mutableStateOf(false) }
    if (isCurrentPage) hasActivated = true

    if (hasActivated) {
        LaunchedEffect(Unit) {
            viewModel.refresh()
        }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    // 自动开门触发（首页「自动开门」开关）：去重后执行一次开门。
    val autoTrigger by autoOpenTrigger.collectAsStateWithLifecycle()
    LaunchedEffect(autoTrigger) {
        viewModel.onAutoOpenTrigger(autoTrigger)
    }

    // 开门成功 + 自动退出：提示后退出应用（原项目 autoExit 行为）。
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.AutoExitRequested -> {
                    UiMessageBus.send(UiMessage(text = autoExitMessage))
                    val activity = context as? android.app.Activity ?: return@collect
                    Handler(Looper.getMainLooper()).postDelayed({
                        activity.finish()
                    }, 3000)
                }
            }
        }
    }

    val hasAllPermissions: (Array<String>) -> Boolean = { permissions ->
        permissions.all {
            ContextCompat.checkSelfPermission(context, it) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }
    val bleRequester = rememberPermissionRequester(
        permissions = BLE_PERMISSIONS,
        onGranted = { viewModel.openDoor() },
        onDenied = { viewModel.openDoorDenied() },
    )
    val locationRequester = rememberPermissionRequester(
        permissions = LOCATION_PERMISSIONS,
        onGranted = { viewModel.sign() },
        onDenied = { viewModel.signLocationDenied() },
    )
    // 开门前若蓝牙未开启，用系统对话框请求开启（同意后继续开门，拒绝则提示失败）。
    val bluetoothEnableLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onBluetoothEnableResult(result.resultCode == Activity.RESULT_OK)
    }
    LaunchedEffect(uiState.pendingBluetoothEnable) {
        if (uiState.pendingBluetoothEnable) {
            viewModel.onBluetoothEnableRequested()
            val launched = runCatching {
                PermissionNotice.show(context, R.string.permission_request_bluetooth, "bluetooth_enable")
                bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            }.isSuccess
            if (!launched) {
                // 拉不起系统对话框时按失败处理，避免一直卡在"准备中"。
                UiMessageBus.send(UiMessage(text = bluetoothDisabledMessage, tone = UiMessageTone.Error))
                viewModel.onBluetoothEnableResult(false)
            }
        }
    }

    val actions = remember(viewModel, uiState, navigator, selectMainPage, bleRequester, locationRequester) {
        HomeActions(
        onOpenDetail = { lock -> navigator.push(Route.LockDetail(lock.label)) },
        // 未设置默认门锁时点「状态卡」跳到门锁页：只改主状态，由 MainScreen 驱动 Pager。
        onOpenLocks = { selectMainPage(MainPagerConfig.PAGE_LOCKS) },
        onOpenDoor = {
            if (hasAllPermissions(BLE_PERMISSIONS)) {
                viewModel.openDoor()
            } else {
                bleRequester()
            }
        },

        onGetCode = viewModel::getCode,
        onSign = {
            // 使用上次位置不需要定位权限；其他模式需要。
            if (SignLocationMode.fromValue(uiState.settings.signLocationMode) == SignLocationMode.LAST) {
                viewModel.sign()
            } else if (hasAllPermissions(LOCATION_PERMISSIONS)) {
                viewModel.sign()
            } else {
                locationRequester()
            }
        },
        onResolveSignAsk = viewModel::resolveSignAsk,
        onDismissSignAsk = viewModel::dismissSignAsk,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> HomePagerMiuix(
            state = uiState,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )

        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            HomePagerItos(
                state = uiState,
                actions = actions,
                bottomInnerPadding = bottomInnerPadding,
            )
        } else {
            HomePagerCoui(
                state = uiState,
                actions = actions,
                bottomInnerPadding = bottomInnerPadding,
            )
        }

        else -> HomePagerMaterial(
            state = uiState,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )
    }
}

/**
 * 打卡卡片的默认副标题：把内部定位模式映射成中文文案（取值、顺序、文案统一见 [SignLocationMode]）。
 * 此前直接把模式原始值拼在标题后面，界面上会出现「打卡位置询问 · lst」这类无意义文本。
 */
@Composable
internal fun signLocationLabel(mode: String): String =
    stringResource(SignLocationMode.fromValue(mode).labelRes)
