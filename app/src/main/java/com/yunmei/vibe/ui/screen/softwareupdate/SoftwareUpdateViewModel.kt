package com.yunmei.vibe.ui.screen.softwareupdate

import androidx.core.content.edit
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yunmei.vibe.R
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.ui.util.ApkDownloader
import com.yunmei.vibe.ui.util.GithubMirror
import com.yunmei.vibe.ui.util.checkNewVersion
import com.yunmei.vibe.ui.util.UpdateChannel
import com.yunmei.vibe.ui.util.UpdateDownloadState
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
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
private const val TAG = "YunMeiUpdate"

/** 测速结果缓存有效期：30 分钟。 */
private const val PROBE_CACHE_TTL_MS = 30L * 60L * 1_000L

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
            it.copy(
                isAutoMirror = prefs.getBoolean(SettingsPrefs.AUTO_MIRROR, true),
                autoCheckUpdate = prefs.getBoolean(SettingsPrefs.AUTO_CHECK_UPDATE, true),
                channel = UpdateChannel.of(prefs.getString(SettingsPrefs.UPDATE_CHANNEL, UpdateChannel.STABLE)),
                probeAt = cachedProbeAt(),
                mirrorList = loadCachedProbe(),
            )
        }
    }

    /** 缓存有效期：30 分钟内的测速结果直接复用，避免每次进页面都重新测。 */
    private fun cachedProbeAt(): Long {
        val at = prefs.getLong(SettingsPrefs.UPDATE_PROBE_AT, 0L)
        val fresh = System.currentTimeMillis() - at in 0..PROBE_CACHE_TTL_MS
        return if (fresh) at else 0L
    }

    private fun loadCachedProbe(): List<Pair<String, Long>> {
        if (cachedProbeAt() == 0L) return emptyList()
        val raw = prefs.getString(SettingsPrefs.UPDATE_PROBE_CACHE, null).orEmpty()
        return raw.lineSequence()
            .mapNotNull { line ->
                val url = line.substringBeforeLast('|', "")
                val ms = line.substringAfterLast('|', "").toLongOrNull()
                if (url.isBlank() || ms == null) null else url to ms
            }
            .toList()
    }

    private fun saveProbeCache(result: List<Pair<String, Long>>) {
        val raw = result.joinToString("\n") { (url, ms) -> "$url|$ms" }
        prefs.edit {
            putLong(SettingsPrefs.UPDATE_PROBE_AT, System.currentTimeMillis())
            putString(SettingsPrefs.UPDATE_PROBE_CACHE, raw)
        }
    }

    /** 进页面时调用；重复进入不会重复请求（`checkJob` 判忙）。 */
    fun start() {
        val state = _uiState.value
        if (state.latestVersionInfo == null && checkJob?.isActive != true) {
            check()
        }
        // 不论有没有新版本都补一次测速：没有下载地址时 probe 会回落到固定探测目标，
        // 这样「已是最新版」的页面上也能看到各镜像的真实延迟。
        if (state.mirrorList.isEmpty() && !state.isProbing && probeJob?.isActive != true) {
            probe(state.latestVersionInfo?.downloadUrl.orEmpty())
        }
    }

    fun check() {
        if (checkJob?.isActive == true) return
        checkJob = viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true, message = null) }
            val channel = _uiState.value.channel
            val info = withContext(Dispatchers.IO) {
                try {
                    checkNewVersion(channel)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "检查更新异常", e)
                    null
                }
            }
            _uiState.update {
                it.copy(
                    isChecking = false,
                    hasUpdate = info?.hasUpdate == true,
                    latestVersionInfo = info,
                )
            }
            // 测速与「有没有新版本」解耦：没有下载地址时 GithubMirror 用固定目标探测，
            // 这样「已是最新版」也能给出各镜像延迟；有缓存则 probe 内部会直接复用。
            probe(info?.downloadUrl.orEmpty())
        }
    }

    fun refreshMirrors() {
        probe(_uiState.value.latestVersionInfo?.downloadUrl.orEmpty())
    }

    private fun probe(url: String) {
        probeJob?.cancel()
        probeJob = viewModelScope.launch {
            _uiState.update { it.copy(isProbing = true) }
            val result = try {
                GithubMirror.probeMirrors(url)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "测速异常", e)
                emptyList()
            }
            // 被取消的旧测速可能阻塞到很晚才返回：只允许当前 job 写回，
            // 否则旧结果会把新测速的 isProbing / mirrorList 覆盖掉。
            ensureActive()
            if (probeJob !== coroutineContext[Job]) return@launch
            Log.e("UpdateProbe", "测速结果：$result")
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
            if (result.isNotEmpty()) saveProbeCache(result)
        }
    }

    fun toggleAutoMirror(enabled: Boolean) {
        prefs.edit { putBoolean(SettingsPrefs.AUTO_MIRROR, enabled) }
        _uiState.update { it.copy(isAutoMirror = enabled) }
    }

    /** 「自动检查更新」开关：只影响启动时的后台检查，不影响本页手动检查。 */
    fun toggleAutoCheck(enabled: Boolean) {
        prefs.edit { putBoolean(SettingsPrefs.AUTO_CHECK_UPDATE, enabled) }
        _uiState.update { it.copy(autoCheckUpdate = enabled) }
    }

    /** 「更新通道」下拉：切换后立刻按新通道重新检查，并清掉上一通道的结果。 */
    fun selectChannel(index: Int) {
        val channel = UpdateChannel.KEYS.getOrElse(index) { UpdateChannel.STABLE }
        prefs.edit { putString(SettingsPrefs.UPDATE_CHANNEL, channel) }
        readyFile = null
        // 旧通道的检查可能还在路上，先取消，避免它的结果回写到新通道。
        checkJob?.cancel()
        _uiState.update {
            it.copy(
                channel = channel,
                hasUpdate = false,
                latestVersionInfo = null,
                downloadState = UpdateDownloadState.Idle,
                mirrorList = emptyList(),
                selectedManualMirror = null,
            )
        }
        check()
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

    /** 跳过当前版本：写入偏好，后续检查不再提示该版本。 */
    fun skipVersion() {
        val info = _uiState.value.latestVersionInfo ?: return
        prefs.edit {
            putInt(SettingsPrefs.SKIPPED_UPDATE_CODE, info.versionCode)
            putString(SettingsPrefs.SKIPPED_UPDATE_NAME, info.versionName)
        }
        _uiState.update {
            it.copy(hasUpdate = false, message = null)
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
}
