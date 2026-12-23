package com.yunmei.vibe.ui.screen.settings

import androidx.compose.runtime.Immutable
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec

import com.yunmei.vibe.data.preferences.AppSettings
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection

@Immutable
data class SettingsUiState(
    val uiMode: String = UiMode.DEFAULT_VALUE,
    /** COUI 实现引擎：`suqi8`（默认）或 `itos`；旧的 `coui_kit` 读取时归一为 `suqi8`。仅 COUI 主题使用。 */
    val couiLibrary: String = com.yunmei.vibe.ui.CouiLibrary.DEFAULT_VALUE,
    val themeMode: Int = 0,
    val miuixMonet: Boolean = false,
    val amoled: Boolean = false,
    /**
     * COUI 深色模式档位：`Enhanced` / `Medium` / `Gentle`；`null` 表示自动（跟随系统）。
     * 仅 COUI 主题使用，只影响深色模式。
     */
    val couiDarkStyle: String? = null,
    val keyColor: Int = 0,
    val colorStyle: String = PaletteStyle.TonalSpot.toString(),
    val colorSpec: String = ColorSpec.SpecVersion.Default.name,
    val enablePredictiveBack: Boolean = false,
    val enableSwipeDismiss: Boolean = true,
    val pagerInterceptionMode: Int = 1,
    val predictiveBackAnimation: String = PredictiveBackAnimation.DEFAULT.value,
    val predictiveBackExitDirection: String = PredictiveBackExitDirection.DEFAULT.value,
    val enableBlur: Boolean = true,
    /** 顶栏模糊样式：gaussian（高斯）/ progressive（渐进）。 */
    val blurStyle: String = "gaussian",
    val enableFloatingBottomBar: Boolean = true,
    val enableFloatingBottomBarBlur: Boolean = true,
    val pageScale: Float = 1.0f,
    /** 触感反馈总开关。 */
    val enableHaptics: Boolean = true,
    /** 触感反馈强度 0~100。 */
    val hapticIntensity: Int = 50,
    /** 结束态通知保留秒数（0 表示不自动清除）。 */
    val notificationClearDelaySec: Int = 10,
    /** 成功结束后是否自动清除通知。 */
    val autoClearOnSuccess: Boolean = true,
    /** 加密存储是否可用（设置页内联提示用，避免 Composable 直接读 AppContainer）。 */
    val secureStoreAvailable: Boolean = true,
)

/**
 * 主设置页渲染状态：模板精简布局（检查更新/账号/界面风格/主题设置/发送日志/关于）
 * + 业务功能开关（按「开门行为 / 界面显示 / 实验功能」分组）。
 */
@Immutable
data class SettingsScreenState(
    val uiMode: String = UiMode.DEFAULT_VALUE,

    val settings: AppSettings = AppSettings(),
    /** 触感反馈总开关。 */
    val enableHaptics: Boolean = true,
    /** 触感反馈强度 0~100。 */
    val hapticIntensity: Int = 50,
    /** 结束态通知保留秒数（0 表示不自动清除）。 */
    val notificationClearDelaySec: Int = 10,
    /** 成功结束后是否自动清除通知。 */
    val autoClearOnSuccess: Boolean = true,
    /** 加密存储是否可用：由 SettingsViewModel 提供，页面只消费该字段。 */
    val secureStoreAvailable: Boolean = true,
)

@Immutable
data class SettingsScreenActions(
    val onOpenSoftwareUpdate: () -> Unit,
    val onSetUiModeIndex: (Int) -> Unit,
    val onOpenVisualAndTheme: () -> Unit,
    val onOpenInteractionAndGestures: () -> Unit,
    val onOpenAbout: () -> Unit,
    // 二级页入口：开锁（快速连接/自动开门/开门后自动退出）、取码与打卡（自动获取密码/首个账号/打卡定位）
    val onOpenUnlockSettings: () -> Unit,
    val onOpenCodeAndSignSettings: () -> Unit,
    // 仍留在设置页一级页的「外观与个性化」开关
    val onSetHideSign: (Boolean) -> Unit,
    val onSetHideCode: (Boolean) -> Unit,
)
