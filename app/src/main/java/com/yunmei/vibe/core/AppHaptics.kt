package com.yunmei.vibe.core

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.yunmei.vibe.data.preferences.SettingsPrefs

/**
 * 触感场景：只表达“用户做了什么”，具体时长与波形由 [AppHaptics] 内部决定。
 */
enum class HapticType {
    /** 列表项、按钮的普通点击。 */
    TAP,

    /** 开关翻转、档位切换这类“状态改变”。 */
    TOGGLE,

    /** 开门成功、打卡成功。 */
    SUCCESS,

    /** 开锁失败、打卡失败。 */
    ERROR,

    /** 长按（列表项长按菜单、按住态确认）。 */
    LONG_PRESS,
}

/**
 * 轻量触感反馈：把场景翻译成一次振动，振幅由偏好 `haptic_intensity`（0~100）统一缩放。
 *
 * 为什么不用第三方振动 SDK：`gsai.sdk:hestub` 走系统隐藏 API（DynamicEffect / HapticPlayer），
 * 只在它的白名单机型上可用，且仓库是 HTTP、带明文凭据；这里用平台公开 API，全设备一致。
 *
 * 约定：
 * - 时长固定，强度只影响振幅；强度为 0 或总开关关闭时完全不震。
 * - `hasAmplitudeControl()` 为 false 的转子马达退回无振幅波形（按比例会低到察觉不到）。
 * - 全部调用 runCatching 包裹：触感是修饰，任何异常都不允许影响主流程。
 */
object AppHaptics {

    private const val TAG = "AppHaptics"

    /** 强度默认值，与 `SettingsRepository.hapticIntensity` 保持同一口径。 */
    private const val DEFAULT_INTENSITY = 50

    /** 播放一次触感反馈；内部同步读偏好，主线程与后台线程均可调用。 */
    fun perform(context: Context, type: HapticType) {
        val prefs = SettingsPrefs.of(context)
        if (!prefs.getBoolean(SettingsPrefs.ENABLE_HAPTICS, true)) return
        val intensity = prefs.getInt(SettingsPrefs.HAPTIC_INTENSITY, DEFAULT_INTENSITY).coerceIn(0, 100)
        if (intensity == 0) return
        val vibrator = vibratorOf(context) ?: return
        if (!vibrator.hasVibrator()) return
        val effect = runCatching { buildEffect(vibrator, type, intensity) }.getOrNull() ?: return
        runCatching { vibrator.vibrate(effect) }
            .onFailure { Log.w(TAG, "振动失败: " + it.message) }
    }

    private fun vibratorOf(context: Context): Vibrator? {
        val app = context.applicationContext
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun buildEffect(vibrator: Vibrator, type: HapticType, intensity: Int): VibrationEffect {
        val timings = timingsOf(type)
        val ratios = ratiosOf(type)
        if (!vibrator.hasAmplitudeControl()) {
            // 转子马达：不给振幅，保留“有反馈”的手感。
            return if (timings.size == 1) {
                VibrationEffect.createOneShot(timings[0], VibrationEffect.DEFAULT_AMPLITUDE)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
        }
        val amplitudes = IntArray(timings.size) { index -> amplitude(intensity, ratios[index]) }
        return if (timings.size == 1) {
            VibrationEffect.createOneShot(timings[0], amplitudes[0])
        } else {
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        }
    }

    /** 各场景的时长（毫秒）；长度大于 1 时按波形处理。 */
    private fun timingsOf(type: HapticType): LongArray = when (type) {
        HapticType.TAP -> longArrayOf(12L)
        HapticType.TOGGLE -> longArrayOf(14L)
        HapticType.SUCCESS -> longArrayOf(0L, 18L, 40L, 26L)
        HapticType.ERROR -> longArrayOf(0L, 30L, 50L, 30L)
        HapticType.LONG_PRESS -> longArrayOf(22L)
    }

    /** 与 timingsOf 一一对应的相对振幅，0 表示静默段。 */
    private fun ratiosOf(type: HapticType): FloatArray = when (type) {
        HapticType.TAP -> floatArrayOf(0.55f)
        HapticType.TOGGLE -> floatArrayOf(0.75f)
        HapticType.SUCCESS -> floatArrayOf(0f, 0.65f, 0f, 1f)
        HapticType.ERROR -> floatArrayOf(0f, 1f, 0f, 1f)
        HapticType.LONG_PRESS -> floatArrayOf(0.9f)
    }

    /** 强度百分比 × 场景相对振幅 → 1~255 的振幅值。 */
    private fun amplitude(intensity: Int, ratio: Float): Int =
        (255f * (intensity / 100f) * ratio).toInt().coerceIn(1, 255)
}