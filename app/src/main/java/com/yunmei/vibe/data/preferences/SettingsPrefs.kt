package com.yunmei.vibe.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.yunmei.vibe.BuildConfig

/**
 * 全局设置偏好（SharedPreferences 文件 `settings`）的**唯一访问入口**。
 *
 * 背景：此前有四处各自 `getSharedPreferences("settings", …)` 并各自手写键名字符串——
 * `data/repository/SettingsRepositoryImpl.kt`（读写主体）、`ui/theme/Theme.kt` 的 ThemeController、
 * `ui/viewmodel/MainActivityViewModel.kt` 的观察键列表、`YunMeiApp.kt` 的启动读取。
 * 任何一处键名写错都会表现为"改了没生效 / 读了旧值"，因此集中文件访问与键名常量。
 *
 * **不改任何键名、不做值迁移**：常量值与原字面量逐字一致，已保存的偏好不受影响。
 */
object SettingsPrefs {

    private const val FILE_NAME = "settings"

    const val UI_MODE = "ui_mode"
    /** COUI 实现引擎：`suqi8`（默认）或 `itos`；旧的 `coui_kit` 读取时归一为 `suqi8`。仅 COUI 主题使用。 */
    const val COUI_LIBRARY = "coui_library"
    const val CHECK_UPDATE = "check_update"
    const val COLOR_MODE = "color_mode"
    const val AMOLED = "amoled"
    /** COUI 深色模式档位：Enhanced / Medium / Gentle；未设置表示自动跟随系统。 */
    const val COUI_DARK_STYLE = "coui_dark_style"
    const val KEY_COLOR = "key_color"
    const val COLOR_STYLE = "color_style"
    const val COLOR_SPEC = "color_spec"
    const val ENABLE_PREDICTIVE_BACK = "enable_predictive_back"
    const val ENABLE_SWIPE_DISMISS = "enable_swipe_dismiss"
    const val PAGER_INTERCEPTION_MODE = "pager_interception_mode"
    const val PREDICTIVE_BACK_ANIMATION = "predictive_back_animation"
    const val PREDICTIVE_BACK_EXIT_DIRECTION = "predictive_back_exit_direction"
    const val ENABLE_BLUR = "enable_blur"
    /** 顶栏模糊样式：gaussian（高斯）/ progressive（渐进）。 */
    const val BLUR_STYLE = "blur_style"
    const val PAGE_SCALE = "page_scale"
    /** 开门成功后是否把开门记录上传到服务端（默认开启）。 */
    const val ENABLE_RECORD_UPLOAD = "enable_record_upload"

    /** 触感反馈总开关（默认开启）。 */
    const val ENABLE_HAPTICS = "enable_haptics"

    /** 触感反馈强度 0~100（默认 50），只缩放振幅。 */
    const val HAPTIC_INTENSITY = "haptic_intensity"

    /** 任务结束并降级为普通通知后的自动清除延时（秒，0 表示不自动清除）。 */
    const val NOTIFICATION_CLEAR_DELAY_SEC = "notification_clear_delay_sec"

    /** 成功结束后是否自动清除通知（默认开启；失败一律保留）。 */
    const val AUTO_CLEAR_ON_SUCCESS = "auto_clear_on_success"
    /** 「开门」快捷方式 Intent 的校验令牌（仅本应用可写，用于拒绝第三方直接启动入口）。 */
    const val SHORTCUT_TOKEN = "shortcut_token"

    /** Miuix 侧莫奈取色开关。注意与 DataStore 中的 `theme_mode`（AppPreferences）语义不同，勿混用。 */
    const val MIUIX_MONET = "miuix_monet"

    /** 用户点「跳过此版本」时记录的 versionCode（0 表示未跳过）。 */
    const val SKIPPED_UPDATE_CODE = "skipped_update_code"

    /** 跳过记录对应的 versionName，用于远端没有 versionCode 时的回落比较。 */
    const val SKIPPED_UPDATE_NAME = "skipped_update_name"

    /** 更新包下载镜像：auto（云析）/ direct（官方直连）/ other（其它镜像）。 */
    const val GITHUB_MIRROR = "github_mirror"

    /** 「软件更新」页是否自动选择最快下载源（true 时忽略手动选择的镜像）。 */
    const val AUTO_MIRROR = "auto_mirror"

    /** 更新通道：`stable` 正式版 / `beta` 测试版（含 CI 预发布）。 */
    const val UPDATE_CHANNEL = "update_channel"

    /** 启动应用时是否自动检查更新。 */
    const val AUTO_CHECK_UPDATE = "auto_check_update"

    /** 上次镜像测速的时间戳（毫秒），用于 30 分钟内的结果复用。 */
    const val UPDATE_PROBE_AT = "update_probe_at"

    /** 上次镜像测速的结果，格式 `url|毫秒`，多条以换行分隔。 */
    const val UPDATE_PROBE_CACHE = "update_probe_cache"

    /**
     * 演示模式（`-Pdemo=true` 的 debug 包）的进程内存偏好。
     *
     * 懒加载且全进程共用一份：不创建、不读取、不写入磁盘上的 `settings` 文件；
     * 普通 debug / release 包不会触碰它。主题、设置页、ViewModel 的监听都经由 [of]，
     * 因此自动落在同一份内存状态上。
     */
    private val demoPrefs: SharedPreferences by lazy { InMemorySharedPreferences() }

    fun of(context: Context): SharedPreferences =
        if (BuildConfig.DEMO_MODE) {
            demoPrefs
        } else {
            context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        }
}
