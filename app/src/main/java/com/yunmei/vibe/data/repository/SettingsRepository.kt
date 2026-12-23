package com.yunmei.vibe.data.repository

interface SettingsRepository {
    var uiMode: String
    /** COUI 实现引擎：`suqi8`（默认）或 `itos`；旧的 `coui_kit` 读取时归一为 `suqi8`。仅 COUI 主题使用。 */
    var couiLibrary: String
    var themeMode: Int
    var miuixMonet: Boolean
    var amoled: Boolean

    /**
     * COUI 深色模式档位（仅深色生效）：[COUI_DARK_STYLE_ENHANCED] / [COUI_DARK_STYLE_MEDIUM] /
     * [COUI_DARK_STYLE_GENTLE]，与 COUI `DarkStyle` 枚举名一致。
     * `null` 表示自动（跟随系统）；未设置或非法值按自动处理。
     */
    var couiDarkStyle: String?
    var keyColor: Int
    var colorStyle: String
    var colorSpec: String
    var enablePredictiveBack: Boolean
    var enableSwipeDismiss: Boolean
    var pagerInterceptionMode: Int
    var predictiveBackAnimation: String
    var predictiveBackExitDirection: String
    var enableBlur: Boolean
    /** 顶栏模糊样式：gaussian / progressive。 */
    var blurStyle: String
    var enableFloatingBottomBar: Boolean
    var enableFloatingBottomBarBlur: Boolean
    var pageScale: Float

    /** 开门成功后是否上传开门记录（默认 true；关掉只影响上传，不影响开门本身）。 */
    var enableRecordUpload: Boolean

    /** 触感反馈总开关（默认 true）；关闭后所有 AppHaptics.play 直接返回。 */
    var enableHaptics: Boolean

    /** 触感反馈强度 0~100（默认 50），只影响振幅、不改时长。 */
    var hapticIntensity: Int

    /** 结束态通知降级后可滑动保留的秒数（默认 10；0 表示不自动清除）。 */
    var notificationClearDelaySec: Int

    /** 成功结束后是否自动清除通知（默认 true）；失败结果永远保留。 */
    var autoClearOnSuccess: Boolean

    /** 更新通道：`UpdateChannel.STABLE` 或 `UpdateChannel.BETA`。 */
    var updateChannel: String

    /** 启动时是否自动检查更新。 */
    var autoCheckUpdate: Boolean

    companion object {
        /** 顶栏模糊样式取值：均匀高斯。 */
        const val BLUR_STYLE_GAUSSIAN = "gaussian"

        /** 顶栏模糊样式取值：自顶向下的渐进模糊（内部依赖 RuntimeShader，仅 API 33+ 生效）。 */
        const val BLUR_STYLE_PROGRESSIVE = "progressive"

        /** COUI 深色模式档位取值：增强（纯黑页面）。 */
        const val COUI_DARK_STYLE_ENHANCED = "Enhanced"

        /** COUI 深色模式档位取值：适中。 */
        const val COUI_DARK_STYLE_MEDIUM = "Medium"

        /** COUI 深色模式档位取值：柔和（页面底色更亮）。 */
        const val COUI_DARK_STYLE_GENTLE = "Gentle"

        /** COUI 深色模式档位的全部合法取值；未设置或其它值一律按自动（跟随系统）处理。 */
        val COUI_DARK_STYLE_VALUES = setOf(
            COUI_DARK_STYLE_ENHANCED,
            COUI_DARK_STYLE_MEDIUM,
            COUI_DARK_STYLE_GENTLE,
        )
    }
}
