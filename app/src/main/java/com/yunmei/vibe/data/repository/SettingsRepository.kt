package com.yunmei.vibe.data.repository

interface SettingsRepository {
    var uiMode: String
    var checkUpdate: Boolean
    var themeMode: Int
    var miuixMonet: Boolean
    var amoled: Boolean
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

    /** 更新包下载镜像偏好，见 GithubMirror.PREF_*。 */
    var githubMirror: String

    /** 更新通道：`UpdateChannel.STABLE` 或 `UpdateChannel.BETA`。 */
    var updateChannel: String

    /** 启动时是否自动检查更新。 */
    var autoCheckUpdate: Boolean

    companion object {
        /** 顶栏模糊样式取值：均匀高斯。 */
        const val BLUR_STYLE_GAUSSIAN = "gaussian"

        /** 顶栏模糊样式取值：自顶向下的渐进模糊（内部依赖 RuntimeShader，仅 API 33+ 生效）。 */
        const val BLUR_STYLE_PROGRESSIVE = "progressive"
    }
}
