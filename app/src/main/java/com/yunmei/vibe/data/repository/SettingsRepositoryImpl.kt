package com.yunmei.vibe.data.repository
import android.os.Build
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.ui.util.UpdateChannel

import androidx.core.content.edit
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection

class SettingsRepositoryImpl : SettingsRepository {

    private val prefs by lazy {
        SettingsPrefs.of(YunMeiApp.app)
    }

    override var uiMode: String
        get() = prefs.getString(SettingsPrefs.UI_MODE, UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
        set(value) = prefs.edit { putString(SettingsPrefs.UI_MODE, value) }

    override var couiLibrary: String
        get() = CouiLibrary.fromValue(
            prefs.getString(SettingsPrefs.COUI_LIBRARY, null) ?: CouiLibrary.DEFAULT_VALUE
        ).value
        set(value) = prefs.edit { putString(SettingsPrefs.COUI_LIBRARY, CouiLibrary.fromValue(value).value) }

    override var themeMode: Int
        get() = prefs.getInt(SettingsPrefs.COLOR_MODE, 0)
        set(value) = prefs.edit { putInt(SettingsPrefs.COLOR_MODE, value) }

    override var miuixMonet: Boolean
        get() = prefs.getBoolean("miuix_monet", false)
        set(value) = prefs.edit { putBoolean("miuix_monet", value) }

    override var amoled: Boolean
        get() = prefs.getBoolean(SettingsPrefs.AMOLED, false)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.AMOLED, value) }

    /** COUI 深色档位：只接受 Enhanced / Medium / Gentle；自动（null）时移除该键，非法历史值读作自动。 */
    override var couiDarkStyle: String?
        get() = prefs.getString(SettingsPrefs.COUI_DARK_STYLE, null)
            ?.takeIf { it in SettingsRepository.COUI_DARK_STYLE_VALUES }
        set(value) {
            val valid = value?.takeIf { it in SettingsRepository.COUI_DARK_STYLE_VALUES }
            prefs.edit {
                if (valid == null) remove(SettingsPrefs.COUI_DARK_STYLE)
                else putString(SettingsPrefs.COUI_DARK_STYLE, valid)
            }
        }

    override var keyColor: Int
        get() = prefs.getInt(SettingsPrefs.KEY_COLOR, 0)
        set(value) = prefs.edit { putInt(SettingsPrefs.KEY_COLOR, value) }

    override var colorStyle: String
        get() = prefs.getString(SettingsPrefs.COLOR_STYLE, PaletteStyle.TonalSpot.toString()) ?: PaletteStyle.TonalSpot.toString()
        set(value) = prefs.edit { putString(SettingsPrefs.COLOR_STYLE, value) }

    override var colorSpec: String
        get() = prefs.getString(SettingsPrefs.COLOR_SPEC, ColorSpec.SpecVersion.Default.name) ?: ColorSpec.SpecVersion.Default.name
        set(value) = prefs.edit { putString(SettingsPrefs.COLOR_SPEC, value) }

    override var enablePredictiveBack: Boolean
        get() = prefs.getBoolean(SettingsPrefs.ENABLE_PREDICTIVE_BACK, false)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.ENABLE_PREDICTIVE_BACK, value) }

    override var enableSwipeDismiss: Boolean
        get() = prefs.getBoolean(SettingsPrefs.ENABLE_SWIPE_DISMISS, true)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.ENABLE_SWIPE_DISMISS, value) }

    override var pagerInterceptionMode: Int
        get() = prefs.getInt(SettingsPrefs.PAGER_INTERCEPTION_MODE, 1)
        set(value) = prefs.edit { putInt(SettingsPrefs.PAGER_INTERCEPTION_MODE, value.coerceIn(0, 2)) }

    /** 返回动画档位；取值与 InstallerX Revived 一致（aosp / miuix / scale / ksu_classic），默认 aosp。 */
    override var predictiveBackAnimation: String
        get() = prefs.getString(SettingsPrefs.PREDICTIVE_BACK_ANIMATION, PredictiveBackAnimation.DEFAULT.value)
            ?: PredictiveBackAnimation.DEFAULT.value
        set(value) = prefs.edit { putString(SettingsPrefs.PREDICTIVE_BACK_ANIMATION, value) }

    /** 返回方向；取值与 InstallerX Revived 一致（follow_gesture / always_right / always_left）。 */
    override var predictiveBackExitDirection: String
        get() = prefs.getString(SettingsPrefs.PREDICTIVE_BACK_EXIT_DIRECTION, PredictiveBackExitDirection.DEFAULT.value)
            ?: PredictiveBackExitDirection.DEFAULT.value
        set(value) = prefs.edit { putString(SettingsPrefs.PREDICTIVE_BACK_EXIT_DIRECTION, value) }

    override var enableBlur: Boolean
        // 与 InstallerX 一致（AppSettingsRepositoryImpl: `useBlur = if (SDK_INT >= TIRAMISU) … else false`）：
        // 低版本（< API 33）无论历史偏好如何一律返回 false，避免进入 miuix-blur / RenderEffect 路径。
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            prefs.getBoolean(SettingsPrefs.ENABLE_BLUR, true)
        } else {
            false
        }
        set(value) = prefs.edit { putBoolean(SettingsPrefs.ENABLE_BLUR, value) }

    /** 顶栏模糊样式；默认高斯。渐进档需要 RuntimeShader（API 33+），由 BlurExt 在渲染时兜底回退。 */
    override var blurStyle: String
        get() = prefs.getString(SettingsPrefs.BLUR_STYLE, SettingsRepository.BLUR_STYLE_GAUSSIAN)
            ?: SettingsRepository.BLUR_STYLE_GAUSSIAN
        set(value) = prefs.edit { putString(SettingsPrefs.BLUR_STYLE, value) }

    override var enableFloatingBottomBar: Boolean
        get() = prefs.getBoolean("enable_floating_bottom_bar", true)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar", value) }

    override var enableFloatingBottomBarBlur: Boolean
        // 同上：玻璃（悬浮底栏模糊）依赖 API 33+，低版本强制关闭。
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            prefs.getBoolean("enable_floating_bottom_bar_blur", true)
        } else {
            false
        }
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar_blur", value) }

    /** 页面缩放：读取侧与写入侧都夹到 0.8~1.1，历史越界值不会让整页密度失真。 */
    override var pageScale: Float
        get() = prefs.getFloat(SettingsPrefs.PAGE_SCALE, 1.0f).coerceIn(0.8f, 1.1f)
        set(value) = prefs.edit { putFloat(SettingsPrefs.PAGE_SCALE, value.coerceIn(0.8f, 1.1f)) }

    /** 开门记录上报：官方客户端开门成功即上报，这里默认开启，失败只打日志不补传。 */
    override var enableRecordUpload: Boolean
        get() = prefs.getBoolean(SettingsPrefs.ENABLE_RECORD_UPLOAD, true)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.ENABLE_RECORD_UPLOAD, value) }

    /** 触感反馈总开关；默认开启，与官方客户端的默认行为一致。 */
    override var enableHaptics: Boolean
        get() = prefs.getBoolean(SettingsPrefs.ENABLE_HAPTICS, true)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.ENABLE_HAPTICS, value) }

    /** 触感反馈强度 0~100；读取侧再做一次夹取，越界写入不会让振幅算成负数。 */
    override var hapticIntensity: Int
        get() = prefs.getInt(SettingsPrefs.HAPTIC_INTENSITY, 50).coerceIn(0, 100)
        set(value) = prefs.edit { putInt(SettingsPrefs.HAPTIC_INTENSITY, value.coerceIn(0, 100)) }

    /** 结束态通知保留时长（秒）；读取侧夹到 0~60，0 视为「不自动清除」。 */
    override var notificationClearDelaySec: Int
        get() = prefs.getInt(SettingsPrefs.NOTIFICATION_CLEAR_DELAY_SEC, 10).coerceIn(0, 60)
        set(value) = prefs.edit { putInt(SettingsPrefs.NOTIFICATION_CLEAR_DELAY_SEC, value.coerceIn(0, 60)) }

    /** 成功后是否自动清除通知；默认开启，失败路径不读这个值。 */
    override var autoClearOnSuccess: Boolean
        get() = prefs.getBoolean(SettingsPrefs.AUTO_CLEAR_ON_SUCCESS, true)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.AUTO_CLEAR_ON_SUCCESS, value) }

    /** 更新通道；未知值一律回退正式版。 */
    override var updateChannel: String
        get() = prefs.getString(SettingsPrefs.UPDATE_CHANNEL, UpdateChannel.STABLE)
            ?.takeIf { it in UpdateChannel.KEYS }
            ?: UpdateChannel.STABLE
        set(value) = prefs.edit {
            putString(SettingsPrefs.UPDATE_CHANNEL, value.takeIf { it in UpdateChannel.KEYS } ?: UpdateChannel.STABLE)
        }

    /** 启动时是否自动检查更新，默认开启。 */
    override var autoCheckUpdate: Boolean
        get() = prefs.getBoolean(SettingsPrefs.AUTO_CHECK_UPDATE, true)
        set(value) = prefs.edit { putBoolean(SettingsPrefs.AUTO_CHECK_UPDATE, value) }
}
