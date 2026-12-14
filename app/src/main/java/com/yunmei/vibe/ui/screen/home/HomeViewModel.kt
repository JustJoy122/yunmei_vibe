package com.yunmei.vibe.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yunmei.vibe.R
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.data.ble.UnlockManager
import com.yunmei.vibe.data.repository.UnlockBlocker
import com.yunmei.vibe.data.repository.UnlockPreparation
import com.yunmei.vibe.data.local.StoredUser
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.ui.util.SystemInfo
import com.yunmei.vibe.ui.util.getAppVersion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface HomeEvent {
    /** 开门成功且开启「开门后自动退出」。 */
    data object AutoExitRequested : HomeEvent
}

class HomeViewModel : ViewModel() {

    private val container get() = YunMeiApp.app.container

    private fun str(resId: Int): String = YunMeiApp.app.getString(resId)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    /** 已消费的自动开门触发值（去重，避免切页重组后重复开门）。 */
    private var handledAutoOpenTrigger = 0L

    private var currentLock: Lock? = null

    /** 最近一次加载协程（自动开门等场景需等待加载完成）。 */
    private var loadJob: kotlinx.coroutines.Job? = null

    init {
        container.unlockManager.onMacDiscovered = { lock, mac ->
            container.lockStore.setMac(lock.label, mac)
        }
        // 门锁数据（列表 / 默认门锁）变更时响应式刷新首页 Banner：
        // 在门锁页添加门锁或设默认后切回首页立即生效，无需进入二级页面再返回。
        // 仅在数据真正变更时由 LockStore.revision 自增触发一次，无轮询/定时器。
        viewModelScope.launch {
            container.lockStore.revision.drop(1).collect {
                loadLockAndSettings()
            }
        }
        // 冷启动时向服务端同步一次门锁列表：电量与更新时间会被别人的开门记录刷新，
        // 只读本地快照会一直显示自己上次开门时的旧值。
        viewModelScope.launch {
            syncLocksFromServer()
        }
    }

    /** 后台同步一次门锁（失败静默）：仅在已保存账号或已有登录会话时发起。 */
    private suspend fun syncLocksFromServer() {
        val anyLock = withContext(Dispatchers.IO) { container.lockStore.getAll().firstOrNull() } ?: return
        if (anyLock.schoolNo.isBlank()) return
        val account = withContext(Dispatchers.IO) { container.accountStore.getAll().firstOrNull() } ?: return
        runCatching {
            container.repository.locksOf(anyLock.schoolNo, account)?.forEach { fresh ->
                container.lockStore.updateFromServer(fresh)
            }
        }
    }

    fun refresh() {
        loadJob = viewModelScope.launch {
            loadLockAndSettings()
        }
    }

    private suspend fun loadLockAndSettings() {
        // 存储读取移到 IO 线程：底栏切换时页面首帧组合不应被主线程解密/IO 阻塞。
        val data = withContext(Dispatchers.IO) {
            val locks = container.lockStore.getAll()
            val default = container.lockStore.getDefault()
            val settings = container.appPreferences.settings.first()
            Triple(locks, default, settings)
        }
        val (locks, default, settings) = data
        currentLock = default ?: locks.firstOrNull()
        _uiState.update {
            // 开门过程中（如权限弹窗触发 resume）不重置进度与状态文字。
            val opening = it.isOpening
            it.copy(
                lock = currentLock,
                // 状态 Banner 的绿色判定：仅当用户在「门锁管理」中显式设置了默认门锁。
                defaultLock = default,
                lockCount = locks.size,
                showSignButton = !settings.hideSign,
                showCodeButton = !settings.hideCode,
                systemInfo = getAppVersion(YunMeiApp.app).let { v ->
                    SystemInfo(appVersion = "${v.versionName} (${v.versionCode})")
                },
                quickConnect = settings.quickConnect,
                settings = settings,
                progress = if (opening) it.progress else 0,
                statusText = if (opening) it.statusText else str(R.string.unlock_ready),
            )
        }
        // 自动获取密码：进入首页即取码（仅取一次）。
        if (settings.autoCode && currentLock != null && _uiState.value.code == null) {
            getCode()
        }
        // 打卡状态随时段变化，每次进入首页都刷新一次；拿到 null（学校未开打卡）就隐藏状态行。
        refreshSignStatus()
    }

    fun onAutoOpenTrigger(trigger: Long) {
        if (trigger <= 0 || trigger <= handledAutoOpenTrigger) return
        handledAutoOpenTrigger = trigger
        openDoor()
    }

    fun openDoor() {
        if (_uiState.value.isOpening) return
        viewModelScope.launch {
            // 首次进入或数据尚未加载完成时先加载，避免自动开门与刷新竞态。
            loadJob?.join()
            if (currentLock == null) {
                loadLockAndSettings()
            }
            doOpenDoor()
        }
    }

    private fun doOpenDoor() {
        // 未设置默认门锁时不执行开门：按钮已禁用，这里兜底自动开门等入口；
        // 未就绪的原因由顶部 Banner 说明，不再写重复提示。
        if (_uiState.value.defaultLock == null) return
        val lock = currentLock ?: return
        if (_uiState.value.isOpening) return
        viewModelScope.launch {
            // 前置检查（蓝牙开关 / 权限 / 可用性 / 8 秒冷却 / secret 刷新）统一由 UnlockFlow 完成，
            // 与通知动作、桌面快捷方式、控制中心磁贴共用同一份实现，避免各处校验分叉。
            when (val preparation = container.unlockFlow.prepare(lock, findUser(lock))) {
                is UnlockPreparation.Blocked -> onUnlockBlocked(preparation.blocker)
                is UnlockPreparation.Ready -> {
                    _uiState.update {
                        it.copy(
                            isOpening = true,
                            progress = 0,
                            battery = null,
                            lastResult = UnlockResult.None,
                            statusText = str(R.string.unlock_preparing),
                        )
                    }
                    startUnlock(preparation.lock, preparation.quickConnect)
                }
            }
        }
    }

    /** 把统一的阻塞原因翻译成首页文案；蓝牙关闭时交给 UI 拉起系统对话框。 */
    private fun onUnlockBlocked(blocker: UnlockBlocker) {
        when (blocker) {
            // 没有默认门锁：静默返回，原因由顶部 Banner 说明。
            UnlockBlocker.NoDefaultLock -> Unit

            UnlockBlocker.BluetoothOff -> _uiState.update {
                it.copy(
                    isOpening = false,
                    progress = 0,
                    statusText = str(R.string.unlock_bluetooth_off),
                    pendingBluetoothEnable = true,
                )
            }

            UnlockBlocker.MissingPermissions -> _uiState.update {
                it.copy(isOpening = false, progress = 0, statusText = str(R.string.unlock_permission_denied))
            }

            UnlockBlocker.LockUnusable -> _uiState.update {
                it.copy(isOpening = false, progress = 0, statusText = str(R.string.unlock_lock_unusable))
            }

            is UnlockBlocker.CoolingDown -> _uiState.update {
                it.copy(
                    isOpening = false,
                    progress = 0,
                    // str() 只接受单个资源 id，带参格式化需要显式 getString。
                    statusText = YunMeiApp.app.getString(R.string.unlock_cooldown_wait, blocker.seconds),
                )
            }
        }
    }

    private fun startUnlock(lock: Lock, quickConnect: Boolean) {
        container.unlockManager.openDoor(lock, quickConnect, object : UnlockManager.Listener {
            override fun onProgress(percent: Int, message: String) {
                _uiState.update { it.copy(progress = percent, statusText = message) }
            }

            override fun onBattery(percent: Int) {
                _uiState.update { it.copy(battery = percent) }
            }

            override fun onSuccess() {
                AppHaptics.perform(YunMeiApp.app, HapticType.SUCCESS)
                _uiState.update {
                    it.copy(
                        isOpening = false,
                        progress = 100,
                        lastResult = UnlockResult.Success,
                        statusText = str(R.string.unlock_success),
                    )
                }
                if (_uiState.value.settings.autoExit) {
                    _events.tryEmit(HomeEvent.AutoExitRequested)
                }
            }

            override fun onFailure(message: String) {
                AppHaptics.perform(YunMeiApp.app, HapticType.ERROR)
                // 失败时一并把进度归零，避免进度条停留在中途百分比。
                _uiState.update {
                    it.copy(
                        isOpening = false,
                        progress = 0,
                        lastResult = UnlockResult.Failed,
                        statusText = message,
                    )
                }
            }
        })
    }

    /** UI 层已拉起系统蓝牙对话框，清掉一次性标志，避免重组时重复弹出。 */
    fun onBluetoothEnableRequested() {
        _uiState.update { it.copy(pendingBluetoothEnable = false) }
    }

    /** 系统蓝牙对话框结果：同意则继续开门，拒绝则提示失败（与权限拒绝一致，不打扰通知栏）。 */
    fun onBluetoothEnableResult(enabled: Boolean) {
        if (enabled) {
            doOpenDoor()
        } else {
            _uiState.update {
                it.copy(
                    isOpening = false,
                    progress = 0,
                    statusText = str(R.string.unlock_bluetooth_disabled),
                )
            }
        }
    }

    fun openDoorDenied() {
        _uiState.update { it.copy(isOpening = false, progress = 0, statusText = str(R.string.unlock_permission_denied)) }
    }


    fun getCode() {
        val lock = currentLock ?: return
        if (_uiState.value.codeLoading) return
        _uiState.update { it.copy(codeLoading = true, codeError = null) }
        viewModelScope.launch {
            val user = findUser(lock)
            if (user == null) {
                _uiState.update { it.copy(codeLoading = false, codeError = str(R.string.unlock_no_account)) }
                return@launch
            }
            runCatching { container.repository.getLockPassword(user, lock) }
                .onSuccess { code ->
                    _uiState.update { it.copy(codeLoading = false, code = code, codeError = null) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(codeLoading = false, codeError = error.message ?: str(R.string.unlock_code_failed))
                    }
                }
        }
    }

    /** 打卡入口：按 signLocationMode 分派（与原项目 sigLoc 的 ask/lst/rel 一致）。 */
    fun sign() {
        // 同开门：没有默认门锁时静默返回，原因由顶部 Banner 说明。
        if (_uiState.value.defaultLock == null) return
        val lock = currentLock ?: return
        viewModelScope.launch {
            // findUser 会读加密存储，必须放在协程里（内部已切到 IO）。
            if (findUser(lock) == null) {
                _uiState.update { it.copy(signMessage = str(R.string.unlock_no_account)) }
                return@launch
            }
            val mode = _uiState.value.settings.signLocationMode
            when (mode) {
                "lst" -> useLastLocation()
                "rel" -> locateAndSign(save = true)
                else -> {
                    val last = container.appPreferences.getLastLocation()
                    _uiState.update { it.copy(signAsk = SignAskState(lastLocation = last)) }
                }
            }
        }
    }

    fun signLocationDenied() {
        _uiState.update { it.copy(signMessage = str(R.string.unlock_sign_location_denied)) }
    }

    fun resolveSignAsk(choice: SignAskChoice) {
        _uiState.update { it.copy(signAsk = null) }
        when (choice) {
            SignAskChoice.USE_LAST -> viewModelScope.launch { useLastLocation() }
            SignAskChoice.RELOCATE_SAVE -> viewModelScope.launch { locateAndSign(save = true) }
            SignAskChoice.LOCATE_ONLY -> viewModelScope.launch { locateAndSign(save = false) }
        }
    }

    fun dismissSignAsk() {
        _uiState.update { it.copy(signAsk = null) }
    }

    /** 读取加密存储（Tink AEAD + JSON 解码），统一切到 IO 线程。 */
    private suspend fun findUser(lock: Lock): StoredUser? = withContext(Dispatchers.IO) {
        container.accountStore.getByUsernameMd5(lock.usernameMd5)
            ?: if (_uiState.value.settings.alwaysCode) {
                container.accountStore.getAll().firstOrNull()
            } else {
                null
            }
    }

    private suspend fun useLastLocation() {
        val last = container.appPreferences.getLastLocation()
        if (last.isBlank()) {
            _uiState.update { it.copy(signMessage = str(R.string.unlock_sign_last_missing)) }
        } else {
            doSign(last)
        }
    }

    private suspend fun locateAndSign(save: Boolean) {
        _uiState.update { it.copy(signing = true) }
        runCatching { container.locationProvider.getLocation() }
            .onSuccess { location ->
                if (save) {
                    container.appPreferences.setLastLocation(location)
                }
                doSign(location)
            }
            .onFailure { error ->
                _uiState.update { it.copy(signing = false, signMessage = error.message ?: str(R.string.unlock_sign_location_failed)) }
            }
    }

    private suspend fun doSign(location: String) {
        val lock = currentLock ?: return
        val user = findUser(lock) ?: return
        _uiState.update { it.copy(signing = true, signMessage = null) }
        runCatching { container.repository.sign(user, lock, location) }
            .onSuccess { message ->
                AppHaptics.perform(YunMeiApp.app, HapticType.SUCCESS)
                _uiState.update { it.copy(signing = false, signMessage = message) }
                // 打卡成功后官方会重新拉一次状态来刷新「已打卡 HH:mm」。
                refreshSignStatus()
            }
            .onFailure { error ->
                AppHaptics.perform(YunMeiApp.app, HapticType.ERROR)
                _uiState.update { it.copy(signing = false, signMessage = error.message ?: str(R.string.unlock_sign_failed)) }
            }
    }

    /** 拉取当前门锁所在学校的打卡状态；失败或学校未开启时置空（界面隐藏状态行）。 */
    private suspend fun refreshSignStatus() {
        val lock = currentLock ?: return
        val status = runCatching { container.repository.getSignStatus(lock) }.getOrNull()
        _uiState.update { it.copy(signStatus = status) }
    }

    private fun setSetting(block: suspend () -> Unit) {
        viewModelScope.launch {
            block()
            loadLockAndSettings()
        }
    }
}
