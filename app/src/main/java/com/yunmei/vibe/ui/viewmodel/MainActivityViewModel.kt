package com.yunmei.vibe.ui.viewmodel
import androidx.core.content.edit
import com.yunmei.vibe.data.preferences.SettingsPrefs

import android.content.SharedPreferences
import androidx.lifecycle.SavedStateHandle


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.theme.ThemeController
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.util.ApkDownloader
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateDownloadState
import com.yunmei.vibe.ui.util.checkNewVersion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivityViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val prefs = SettingsPrefs.of(YunMeiApp.app)
    private val settingRepo: SettingsRepository = YunMeiApp.app.container.settingsRepository
    private val mainPageState = MainPageState(savedStateHandle)
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == null || key in observedKeys) {
            _uiState.value = readUiState()
        }
    }

    private val _uiState = MutableStateFlow(readUiState())
    val uiState: StateFlow<MainActivityUiState> = _uiState.asStateFlow()
    val selectedMainPage: StateFlow<Int> = mainPageState.selectedPage


    /** 自动开门请求（autoConnect）：主界面加载完成后触发一次，同一进程内只消费一次。 */
    private val _autoOpenTrigger = MutableStateFlow(0L)
    val autoOpenTrigger: StateFlow<Long> = _autoOpenTrigger.asStateFlow()
    private var autoOpenConsumed = false

    /** 应用启动自检发现的可用更新（仅 Release 版本会写入，Debug 恒为 null）。 */
    private val _latestVersion = MutableStateFlow<LatestVersionInfo?>(null)
    val latestVersion: StateFlow<LatestVersionInfo?> = _latestVersion.asStateFlow()
    private var updateCheckStarted = false

    /** 应用内更新：下载 / 校验 / 安装状态，弹窗直接消费。 */
    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState.asStateFlow()
    private var updateDownloadJob: Job? = null
    private var readyUpdateFile: File? = null
    private var pendingInstallFile: File? = null

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override fun onCleared() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        super.onCleared()
    }

    fun setSelectedMainPage(page: Int) {
        mainPageState.updateSelectedPage(page)
    }

    /**
     * 应用启动自检更新（对齐 KernelSU-Style-UI-Kit 的 `HomeViewModel.refresh()`）：
     * 读取「自动检查更新」偏好（`AUTO_CHECK_UPDATE`，默认开启）与「更新通道」
     * （`UPDATE_CHANNEL`，stable/beta）后执行一次 `checkNewVersion(channel)`；
     * 仅在存在更新且该版本未被用户跳过时才写入状态，交由壳层弹窗提示。
     */
    fun checkUpdateOnStartup() {
        if (updateCheckStarted) return
        updateCheckStarted = true
        viewModelScope.launch {
            if (!settingRepo.autoCheckUpdate) return@launch
            val channel = settingRepo.updateChannel
            val info = withContext(Dispatchers.IO) { checkNewVersion(channel) }
            if (info.hasUpdate && !isSkippedVersion(info)) {
                _latestVersion.value = info
            }
        }
    }

    fun dismissUpdate() {
        _latestVersion.value = null
    }

    /** 下载并安装；进度通过 [updateDownloadState] 回传，成功后自动拉起系统安装器。 */
    fun startUpdateDownload() {
        val info = _latestVersion.value ?: return
        if (updateDownloadJob?.isActive == true) return
        _updateDownloadState.value = UpdateDownloadState.Downloading(0L, info.size)
        updateDownloadJob = viewModelScope.launch {
            ApkDownloader.download(YunMeiApp.app, info).collect { state ->
                _updateDownloadState.value = state
                if (state is UpdateDownloadState.Ready) {
                    readyUpdateFile = state.file
                    installOrRequestPermission(state.file)
                }
            }
        }
    }

    /** 已下载完成时手动再装一次（例如从授权页返回后点「立即安装」）。 */
    fun installReadyUpdate() {
        val file = readyUpdateFile ?: return
        installOrRequestPermission(file)
    }

    /** 从「安装未知应用」授权页返回时调用；已授权则继续安装。 */
    fun retryPendingInstall() {
        val file = pendingInstallFile ?: return
        if (!ApkDownloader.canInstall(YunMeiApp.app)) return
        pendingInstallFile = null
        ApkDownloader.install(YunMeiApp.app, file)
    }

    /** 跳过当前远端版本：记住 code 与 name，下次启动不再提示同一版本。 */
    fun skipCurrentVersion() {
        val info = _latestVersion.value ?: return
        prefs.edit {
            putInt(SettingsPrefs.SKIPPED_UPDATE_CODE, info.versionCode)
            putString(SettingsPrefs.SKIPPED_UPDATE_NAME, info.versionName)
        }
        dismissUpdate()
    }

    private fun installOrRequestPermission(file: File) {
        val context = YunMeiApp.app
        if (!ApkDownloader.canInstall(context)) {
            pendingInstallFile = file
            _updateDownloadState.value = UpdateDownloadState.Failed(
                context.getString(R.string.update_install_blocked),
            )
            ApkDownloader.openUnknownSourcesSettings(context)
            return
        }
        if (ApkDownloader.install(context, file)) {
            readyUpdateFile = null
            _latestVersion.value = null
        } else {
            _updateDownloadState.value = UpdateDownloadState.Failed(
                context.getString(R.string.update_verify_failed, "无法启动系统安装器"),
            )
        }
    }

    private fun isSkippedVersion(info: LatestVersionInfo): Boolean {
        val skippedCode = prefs.getInt(SettingsPrefs.SKIPPED_UPDATE_CODE, 0)
        val skippedName = prefs.getString(SettingsPrefs.SKIPPED_UPDATE_NAME, "").orEmpty()
        return if (info.versionCode > 0) {
            info.versionCode == skippedCode
        } else {
            info.versionName.isNotBlank() && info.versionName == skippedName
        }
    }

    fun requestAutoOpen() {
        if (autoOpenConsumed) return
        viewModelScope.launch {
            if (autoOpenConsumed) return@launch
            autoOpenConsumed = true
            val settings = YunMeiApp.app.container.appPreferences.settings.first()
            val locks = YunMeiApp.app.container.lockStore.getAll()
            if (settings.autoConnect && locks.isNotEmpty()) {
                mainPageState.updateSelectedPage(MainPagerConfig.PAGE_HOME)
                _autoOpenTrigger.value += 1
            }
        }
    }

    private fun readUiState(): MainActivityUiState {
        return MainActivityUiState(
            appSettings = ThemeController.getAppSettings(YunMeiApp.app),
            pageScale = settingRepo.pageScale,
            enableBlur = settingRepo.enableBlur,
            blurStyle = settingRepo.blurStyle,
        enableSwipeDismiss = settingRepo.enableSwipeDismiss,
        pagerInterceptionMode = settingRepo.pagerInterceptionMode,
            enableFloatingBottomBar = settingRepo.enableFloatingBottomBar,
            enableFloatingBottomBarBlur = settingRepo.enableFloatingBottomBarBlur,
            uiMode = UiMode.fromValue(settingRepo.uiMode),
            couiLibrary = CouiLibrary.fromValue(settingRepo.couiLibrary),
            predictiveBackEnabled = settingRepo.enablePredictiveBack,
            predictiveBackAnimation = settingRepo.predictiveBackAnimation,
            predictiveBackExitDirection = settingRepo.predictiveBackExitDirection,
        )
    }

    private companion object {
        val observedKeys = setOf(
            SettingsPrefs.COLOR_MODE,
            SettingsPrefs.KEY_COLOR,
            SettingsPrefs.COLOR_STYLE,
            SettingsPrefs.COLOR_SPEC,
            "miuix_monet",
            SettingsPrefs.AMOLED,
            SettingsPrefs.CHECK_UPDATE,
            SettingsPrefs.ENABLE_BLUR,
            "enable_floating_bottom_bar",
            "enable_floating_bottom_bar_blur",
            SettingsPrefs.ENABLE_PREDICTIVE_BACK,
            SettingsPrefs.PREDICTIVE_BACK_ANIMATION,
            SettingsPrefs.PREDICTIVE_BACK_EXIT_DIRECTION,
            SettingsPrefs.PAGE_SCALE,
            SettingsPrefs.UI_MODE,
                SettingsPrefs.COUI_LIBRARY,
        )
    }
}

private const val SELECTED_MAIN_PAGE_KEY = "selected_main_page"

private class MainPageState(
    private val savedStateHandle: SavedStateHandle,
) {
    init {
        val savedPage = savedStateHandle.get<Int>(SELECTED_MAIN_PAGE_KEY) ?: 0
        savedStateHandle[SELECTED_MAIN_PAGE_KEY] = MainPagerConfig.coercePage(savedPage)
    }

    val selectedPage: StateFlow<Int> = savedStateHandle.getStateFlow(SELECTED_MAIN_PAGE_KEY, 0)

    fun updateSelectedPage(page: Int) {
        savedStateHandle[SELECTED_MAIN_PAGE_KEY] = MainPagerConfig.coercePage(page)
    }
}

object MainPagerConfig {
    const val PAGE_COUNT = 3
    const val PAGE_HOME = 0
    const val PAGE_LOCKS = 1
    const val PAGE_SETTINGS = 2
    const val LAST_PAGE_INDEX = PAGE_COUNT - 1

    fun coercePage(page: Int): Int = page.coerceIn(0, LAST_PAGE_INDEX)
}
