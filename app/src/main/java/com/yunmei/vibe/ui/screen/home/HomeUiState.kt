package com.yunmei.vibe.ui.screen.home

import androidx.compose.runtime.Immutable
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.data.model.SignStatus
import com.yunmei.vibe.data.preferences.AppSettings
import com.yunmei.vibe.ui.util.SystemInfo

/** 开门终态：驱动首页开门卡片从进度环切到 COUI CompleteState 的结果动画。 */
enum class UnlockResult { None, Success, Failed }

@Immutable
data class HomeUiState(
    val lock: Lock? = null,
    /** 仅在「门锁管理」中显式设置的默认门锁；未设置时为 null（状态 Banner 的绿色判定依据）。 */
    val defaultLock: Lock? = null,
    val lockCount: Int = 0,
    val showSignButton: Boolean = true,
    val showCodeButton: Boolean = true,
    val systemInfo: SystemInfo = SystemInfo(""),
    // 开门（原开门页内容并入首页）
    val progress: Int = 0,
    val statusText: String = "",
    val battery: Int? = null,
    val isOpening: Boolean = false,
    /** 最近一次开门的结果；None = 待机或进行中（显示进度环）。 */
    val lastResult: UnlockResult = UnlockResult.None,
    /** 需要先请求用户开启蓝牙（由 UI 层拉起系统对话框，同意后继续开门）。 */
    val pendingBluetoothEnable: Boolean = false,
    // 获取密码
    val code: String? = null,
    val codeLoading: Boolean = false,
    val codeError: String? = null,
    // 打卡
    val signMessage: String? = null,
    val signing: Boolean = false,
    val signAsk: SignAskState? = null,
    /** 学校打卡状态；null = 学校未开启打卡（界面不展示状态行）。 */
    val signStatus: SignStatus? = null,
    // 开门选项
    val quickConnect: Boolean = true,
    val settings: AppSettings = AppSettings(),
)

@Immutable
data class SignAskState(
    val lastLocation: String,
)

enum class SignAskChoice {
    USE_LAST,
    RELOCATE_SAVE,
    LOCATE_ONLY,
}

@Immutable
data class HomeActions(
    val onOpenDetail: (Lock) -> Unit,
    val onOpenLocks: () -> Unit,
    val onOpenDoor: () -> Unit,

    val onGetCode: () -> Unit,
    val onSign: () -> Unit,
    val onResolveSignAsk: (SignAskChoice) -> Unit,
    val onDismissSignAsk: () -> Unit,
)
