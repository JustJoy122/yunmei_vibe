package com.yunmei.vibe.ui.screen.softwareupdate

import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yunmei.vibe.R
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.ui.util.ApkDownloader
import com.yunmei.vibe.ui.util.GithubMirror
import com.yunmei.vibe.ui.util.checkNewVersion
import com.yunmei.vibe.ui.util.UpdateDownloadState
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 「软件更新」ViewModel。
 *
 * 三段职责：查版本（[check]）、测速挑源（[probe]）、下载并校验（[download]）。
 * 下载本身交给 [ApkDownloader] 的 Flow，这里只把状态搬到 UI 上，不重复算进度。
 */
class SoftwareUpdateViewModel : ViewModel() {

    private val context get() = YunMeiApp.app
    private val prefs get() = SettingsPrefs.of(context)

    private val _uiState = MutableStateFlow(SoftwareUpdateUiState())
    val uiState: StateFlow<SoftwareUpdateUiState> = _uiState.asStateFlow()

    private var checkJob: Job? = null
    private var probeJob: Job? = null
    private var downloadJob: Job? = null

    /** 已下载并校验通过的安装包；进程被杀后需要重新下载，所以不持久化。 */
    private var readyFile: File? = null

    init {
        _uiState.update {
            it.copy(isAutoMirror = prefs.getBoolean(SettingsPrefs.AUTO_MIRROR, true))
        }
    }

    /** 进页面时调用；重复进入不会重复请求（`checkJob` 判忙）。 */
    fun start() {
        if (_uiState.value.latestVersionInfo == null && checkJob?.isActive != true) check()
    }

    fun check() {
        if (checkJob?.isActive == true) return
        checkJob = viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true, message = null) }
            val info = withContext(Dispatchers.IO) {
                runCatching { checkNewVersion() }.getOrNull()
            }
            _uiState.update {
                it.copy(
                    isChecking = false,
                    hasUpdate = info?.hasUpdate == true,
                    latestVersionInfo = info,
                )
            }
            // 有新版本才测速：没有下载任务时测速纯属浪费流量。
            if (info?.hasUpdate == true && info.downloadUrl.isNotBlank()) probe(info.downloadUrl)
        }
    }

    fun refreshMirrors() {
        val url = _uiState.value.latestVersionInfo?.downloadUrl.orEmpty()
        if (url.isBlank()) return
        probe(url)
    }

    private fun probe(url: String) {
        probeJob?.cancel()
        probeJob = viewModelScope.launch {
            _uiState.update { it.copy(isProbing = true) }
            val result = runCatching { GithubMirror.probeMirrors(url) }.getOrDefault(emptyList())
            _uiState.update { state ->
                state.copy(
                    isProbing = false,
                    mirrorList = result,
                    // 之前手动选过的源如果不在新结果里（或从没选过），回落到最快的一条。
                    selectedManualMirror = state.selectedManualMirror
                        ?.takeIf { picked -> result.any { it.first == picked } }
                        ?: result.firstOrNull()?.first,
                )
            }
        }
    }

    fun toggleAutoMirror(enabled: Boolean) {
        prefs.edit { putBoolean(SettingsPrefs.AUTO_MIRROR, enabled) }
        _uiState.update { it.copy(isAutoMirror = enabled) }
    }

    fun selectManualMirror(url: String) {
        _uiState.update { it.copy(selectedManualMirror = url, isAutoMirror = false) }
        prefs.edit { putBoolean(SettingsPrefs.AUTO_MIRROR, false) }
    }

    fun download() {
        val info = _uiState.value.latestVersionInfo ?: return
        if (info.downloadUrl.isBlank() || downloadJob?.isActive == true) return
        val target = _uiState.value.currentMirror
        readyFile = null
        downloadJob = viewModelScope.launch {
            ApkDownloader.download(context, info, overrideUrl = target).collect { state ->
                if (state is UpdateDownloadState.Ready) readyFile = state.file
                _uiState.update { it.copy(downloadState = state, message = null) }
            }
        }
    }

    fun install() {
        val file = readyFile ?: (_uiState.value.downloadState as? UpdateDownloadState.Ready)?.file
        if (file == null || !file.exists()) {
            _uiState.update { it.copy(message = context.getString(R.string.software_update_install_blocked)) }
            return
        }
        if (!ApkDownloader.canInstall(context)) {
            // 未授权「安装未知应用」：跳系统开关页，回来后按钮仍停在「立即安装」。
            ApkDownloader.openUnknownSourcesSettings(context)
            _uiState.update { it.copy(message = context.getString(R.string.software_update_install_blocked)) }
            return
        }
        val ok = ApkDownloader.install(context, file)
        if (!ok) {
            _uiState.update { it.copy(message = context.getString(R.string.software_update_install_blocked)) }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(message = null) }
}
