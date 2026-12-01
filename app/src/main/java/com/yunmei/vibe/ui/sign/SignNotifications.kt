package com.yunmei.vibe.ui.sign

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.notify.LiveCard
import com.yunmei.vibe.ui.notify.VivoIslandExtras
import com.yunmei.vibe.ui.MainActivity
import com.yunmei.vibe.ui.theme.ThemeColors
import com.yunmei.vibe.ui.unlock.MiIslandNotification
import com.yunmei.vibe.ui.util.NotificationDowngrade
import com.yunmei.vibe.ui.util.requestPromotedOngoing

/**
 * 打卡通知（进行中 / 结果）。
 *
 * 对齐 InstallerX 的通知规范：
 *  - 通知 ID 全程固定（[SIGN_NOTIFICATION_ID]），进度与结果都是原地更新，不新建；
 *  - 实况路径固定使用 [LIVE_CHANNEL_ID]，**全程不切渠道**（InstallerX 的 MiIsland 实现里明确写了
 *    切渠道会让小米岛/实况渲染重建、出现闪烁或黑隙；实况路径同理）；
 *  - Android 16+ 用 [Notification.ProgressStyle]，分段长度之和即进度上限（50 + 50 = 100）：
 *    定位阶段 0-50、打卡请求阶段 50-100。失败时**保留实况与进度条**、进度停在失败发生处
 *    （每次询问模式按要求停在 50%），并把失败阶段对应的 Segment 改成 error 色，通知不消失；
 *  - 通知上最多 2 个动作：使用上次位置（前台服务动作）、选择定位方式（打开轻量弹窗）。
 */
object SignNotifications {

    /** 实况渠道（不切渠道，全程使用）。 */
    const val LIVE_CHANNEL_ID = "sign_live_channel"

    /** 低版本进度渠道。 */
    const val PROGRESS_CHANNEL_ID = "sign_progress_channel"

    /** 结果渠道。 */
    const val RESULT_CHANNEL_ID = "sign_result_channel"

    /** 固定通知 ID（与开门通知的 1001 区分开）。 */
    const val SIGN_NOTIFICATION_ID = 1002

    private const val PROGRESS_MAX = 100

    /** 分段：定位 50 + 打卡 50，和即进度上限。 */
    private const val SEGMENT_LOCATE = 50
    private const val SEGMENT_SIGN = 50

    /** 阶段编号：用于失败时决定哪个分段变红。 */
    const val STAGE_LOCATE = 0
    const val STAGE_SIGN = 1

    /** Android 16 起才有实况样式。 */
    private fun isModernEligible(): Boolean = Build.VERSION.SDK_INT >= 36

    fun ensureChannel(context: Context) {
        val channels = listOf(
            NotificationChannelCompat.Builder(
                LIVE_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_HIGH,
            )
                .setName(context.getString(R.string.sign_live_channel_name))
                .setDescription(context.getString(R.string.sign_live_channel_desc))
                // 与 InstallerX 的实况渠道一致：保持系统默认提示，进行中靠 setOnlyAlertOnce(true) 抑制，
                // 失败时才真正提醒一次——渠道一旦静音，失败就无法提醒。
                .build(),
            NotificationChannelCompat.Builder(
                PROGRESS_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_LOW,
            )
                .setName(context.getString(R.string.sign_progress_channel_name))
                .setDescription(context.getString(R.string.sign_progress_channel_desc))
                .build(),
            NotificationChannelCompat.Builder(
                RESULT_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_HIGH,
            )
                .setName(context.getString(R.string.sign_result_channel_name))
                .setDescription(context.getString(R.string.sign_result_channel_desc))
                .build(),
        )
        NotificationManagerCompat.from(context).createNotificationChannelsCompat(channels)
    }

    /**
     * 进行中通知（每次询问模式）。
     *
     * [percent] 为 0..100；[failedStage] 不为 null 时表示失败，对应的分段用 error 色，
     * 并强制提醒一次（setOnlyAlertOnce(false) + setSilent(false)），通知保持不消失。
     */
    fun progress(
        context: Context,
        text: String,
        percent: Int,
        failedStage: Int? = null,
        locationUnavailable: Boolean = false,
        completed: Boolean = false,
        retrySubMode: String? = null,
        promptChooser: Boolean = false,
        ongoing: Boolean? = null,
    ): Notification {
        val accent = ThemeColors.accent(context)
        // 常驻标志：显式传入时以它为准（结束态延时降级传 false），否则按流程状态推导。
        val pinned = ongoing ?: (failedStage == null && !completed)
        // 需要选择定位方式时，通知整体点击也直接进弹窗（与按钮同一个 PendingIntent），
        // 避免个别 ROM 折叠/吞掉通知动作时用户完全无法选择。
        val contentIntent = if (promptChooser) chooserIntent(context) else openAppIntent(context)
        val actions = if (failedStage != null) {
            failureActions(context, locationUnavailable, retrySubMode)
        } else {
            normalActions(context)
        }

        if (isModernEligible()) {
            val style = Notification.ProgressStyle()
                .setProgressSegments(
                    listOf(
                        Notification.ProgressStyle.Segment(SEGMENT_LOCATE)
                            .setColor(if (failedStage == STAGE_LOCATE) accent.error else accent.tertiary),
                        Notification.ProgressStyle.Segment(SEGMENT_SIGN)
                            .setColor(if (failedStage == STAGE_SIGN) accent.error else accent.primary),
                    )
                )
                .setStyledByProgress(true)
                .apply {
                    setProgressIndeterminate(false)
                    setProgress(percent)
                }
            val builder = Notification.Builder(context, LIVE_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_unlock)
                .setContentTitle(context.getString(R.string.unlock_sign))
                .setContentText(text)
                .setContentIntent(contentIntent)
                .setColor(accent.primary)
                .setOngoing(pinned)
                .setAutoCancel(!pinned)
                .setProgress(PROGRESS_MAX, percent, false)
                .setStyle(style)
            if (failedStage != null) {
                // 失败：保留实况与进度条，并确保提醒一次。
                // 平台 Notification.Builder 没有 setSilent，提醒能力由渠道提供，这里只关掉 onlyAlertOnce。
                builder.setOnlyAlertOnce(false)
            } else {
                builder.setOnlyAlertOnce(true)
            }
            for (action in actions) builder.addAction(action)
            // 超级岛（小米）：与开门侧同一套 extras（设备判定在 MiIslandNotification 内部）；
            // 短文本槽位：等待用户选择定位方式时显示"待处理"，其余状态留空回落到标题。
            if (MiIslandNotification.isSupported(context)) {
                builder.addExtras(
                    MiIslandNotification.extras(
                        context = context,
                        title = context.getString(R.string.unlock_sign),
                        content = text,
                        percent = percent,
                        inProgress = failedStage == null && !completed,
                        shortText = if (promptChooser) {
                            context.getString(R.string.notification_short_text_pending)
                        } else {
                            ""
                        },
                    )
                )
            }
            // 等待用户操作（ASK 模式等待选择定位方式）时，轻量实况显示"待处理"
            // 与 InstallerX 的 setShortCriticalText(installer_live_channel_short_text_pending) 同机制。
            if (promptChooser) {
                builder.setShortCriticalText(context.getString(R.string.notification_short_text_pending))
            }
            val notification = builder.build()
            // vivo 原子岛：小米机型走上面的超级岛参数，这里只在非小米设备上加 superx。
            if (!MiIslandNotification.isSupported(context)) {
                attachVivoIsland(
                    notification = notification,
                    context = context,
                    text = text,
                    percent = percent,
                    ongoing = failedStage == null && !completed,
                    success = if (failedStage != null) false else null,
                )
            }
            notification.requestPromotedOngoing()
            return notification
        }

        // 低版本：经典进度条 + 主题色（无分段能力，失败靠文案与颜色区分）。
        // 低版本没有实况样式，失败时切到结果渠道（与 InstallerX 旧式实现一致：进行中用低优先级进度渠道，
        // 进入需要关注/结果状态时切到高优先级渠道）；实况路径则全程不切渠道。
        // 关键：**进行中全程使用 LIVE 渠道**。此前进度阶段用 PROGRESS_CHANNEL_ID、
        // 而 Android 16+ 实况路径用 LIVE_CHANNEL_ID，"同一通知 ID 中途换渠道"会被系统视为新通知，
        // 导致已提升的实况（流体云）掉回普通通知。仅在流程结束时才切到 RESULT 渠道。
        // 进行中与失败都留在 LIVE 渠道：失败时切 RESULT 会让系统把"同 ID 换渠道"当成新通知，
        // 已提升的实况随即丢失。只有真正结束的 result() 才切 RESULT 渠道。
        val channelId = LIVE_CHANNEL_ID
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_unlock)
            .setContentTitle(context.getString(R.string.unlock_sign))
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setColor(if (failedStage != null) accent.error else accent.primary)
            .setOngoing(pinned)
            .setAutoCancel(!pinned)
            .setProgress(PROGRESS_MAX, percent, false)
        if (failedStage != null) {
            builder.setOnlyAlertOnce(false).setSilent(false)
        } else {
            builder.setOnlyAlertOnce(true)
        }
        // NotificationCompat.Builder 只接受 NotificationCompat.Action，
        // 这里用三参重载转换（本项目的动作都没有图标，icon 传 0 即可）。
        for (action in actions) {
            builder.addAction(0, action.title, action.actionIntent)
        }
        val notification = builder.build()
        if (!MiIslandNotification.isSupported(context)) {
            attachVivoIsland(
                notification = notification,
                context = context,
                text = text,
                percent = percent,
                ongoing = failedStage == null && !completed,
                success = if (failedStage != null) false else null,
            )
        }
        return notification
    }

    /** vivo 原子岛内是否已经发出过「创建」，决定下一次是创建还是更新。 */
    private var vivoIslandCreated = false

    /**
     * vivo 原子岛：把实况卡片翻译成 `notification.superx.*` extras 挂到已构建的通知上。
     *
     * 只在 [VivoIslandExtras.isSupported] 确证是 vivo 设备时写入，其余机型零改动；
     * 写入异常静默忽略，普通通知照常展示（vivo 侧 `showNotify = true` 也会回退普通通知）。
     */
    private fun attachVivoIsland(
        notification: Notification,
        context: Context,
        text: String,
        percent: Int?,
        ongoing: Boolean,
        success: Boolean? = null,
    ) {
        if (!VivoIslandExtras.isSupported(context)) return
        val operation = when {
            !ongoing -> VivoIslandExtras.OP_END
            vivoIslandCreated -> VivoIslandExtras.OP_UPDATE
            else -> VivoIslandExtras.OP_CREATE
        }
        runCatching {
            notification.extras.putAll(
                VivoIslandExtras.extras(
                    context = context,
                    card = LiveCard(
                        title = context.getString(R.string.unlock_sign),
                        content = text,
                        percent = percent,
                        inProgress = ongoing,
                        success = success,
                    ),
                    operation = operation,
                )
            )
            vivoIslandCreated = ongoing
        }
    }
    /** 结果通知（使用上次位置 / 重新定位并保存两种静默模式，以及进行中模式的最终结果）。 */
    fun result(context: Context, success: Boolean, text: String): Notification {
        val accent = ThemeColors.accent(context)
        // 结束态也留在 LIVE 渠道：切渠道会让系统把"同 ID 换渠道"当成新通知，
        // 实况（流体云）随即消失。终态改为 setOngoing(false)+setAutoCancel(true) 由用户手动清除。
        val notification = NotificationCompat.Builder(context, LIVE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_unlock)
            .setContentTitle(
                context.getString(if (success) R.string.unlock_sign_success else R.string.unlock_sign_failed)
            )
            .setContentText(text)
            .setContentIntent(openAppIntent(context))
            .setColor(if (success) accent.primary else accent.error)
            .setAutoCancel(true)
            .setOngoing(false)
            .setOnlyAlertOnce(false)
            .setSilent(false)
            .build()
        // 结束态同样请求"保持实况提升"，否则系统会立刻把流体云降级为普通通知。
        // 对齐 InstallerX ModernNotificationBuilder: createBaseBuilder 里所有状态共用
        // `.setRequestPromotedOngoing(true)`（:59-60），结束分支 onInstallSuccess 也带着它（:103）。
        // androidx 的 NotificationCompat.Builder 在本项目解析不到 setRequestPromotedOngoing，
        // 因此沿用本项目既有等价写法：直接写 EXTRA_REQUEST_PROMOTED_ONGOING。
        // 仍保持 setOngoing(false) + setAutoCancel(true)，让用户可手动清除终态通知。
        // vivo 原子岛：结束态发 operation=结束；小米机型仍走超级岛自己的结束态。
        if (!MiIslandNotification.isSupported(context)) {
            attachVivoIsland(
                notification = notification,
                context = context,
                text = text,
                percent = null,
                ongoing = false,
                success = success,
            )
        }
        notification.requestPromotedOngoing()
        return notification
    }

    /** 用固定 ID 原地更新同一条通知。 */
    fun post(context: Context, notification: Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        // Lint MissingPermission：Android 13+ 未授予 POST_NOTIFICATIONS 时不允许 notify。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching { manager.notify(SIGN_NOTIFICATION_ID, notification) }
    }

    /**
     * 最多 2 个动作（与 InstallerX 一致，避免国产 ROM 折叠/裁剪）：
     *  - 使用上次位置：PendingIntent.getForegroundService，直接后台执行；
     *  - 选择定位方式：PendingIntent.getActivity 打开轻量弹窗（不打开主界面）。
     */
    /** 进行中（每次询问）：使用上次位置 + 选择定位方式，共 2 个动作。 */
    private fun normalActions(context: Context): List<Notification.Action> = listOf(
        Notification.Action.Builder(
            null,
            context.getString(R.string.unlock_sign_use_last),
            useLastIntent(context),
        ).build(),
        Notification.Action.Builder(
            null,
            context.getString(R.string.sign_choose_location),
            chooserIntent(context),
        ).build(),
    )

    /**
     * 失败：动作固定为 2 个——「重试」+（定位未开启时）「去开启定位」/（其他失败）「完成」。
     *
     * [retrySubMode] 为重试时沿用的定位方式；为空表示按设置里的模式重试（每次询问会重新回到选择状态）。
     */
    private fun failureActions(
        context: Context,
        locationUnavailable: Boolean,
        retrySubMode: String?,
    ): List<Notification.Action> {
        val second = if (locationUnavailable) {
            Notification.Action.Builder(
                null,
                context.getString(R.string.sign_open_location_settings),
                locationSettingsIntent(context),
            ).build()
        } else {
            Notification.Action.Builder(
                null,
                context.getString(R.string.sign_finish),
                finishIntent(context),
            ).build()
        }
        return listOf(
            Notification.Action.Builder(
                null,
                context.getString(R.string.sign_retry),
                retryIntent(context, retrySubMode),
            ).build(),
            second,
        )
    }

    /** 经前台跳板启动服务，绕开 Android 12+ 的后台启动前台服务限制。 */
    private fun trampolineIntent(context: Context, action: String, subMode: String?, requestCode: Int): PendingIntent {
        val intent = Intent(context, SignTrampolineActivity::class.java)
            .putExtra(SignTrampolineActivity.EXTRA_ACTION, action)
        if (subMode != null) {
            intent.putExtra(SignService.EXTRA_SUB_MODE, subMode)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun useLastIntent(context: Context): PendingIntent =
        trampolineIntent(context, SignService.ACTION_USE_LAST, null, 0)

    private fun retryIntent(context: Context, retrySubMode: String?): PendingIntent {
        val intent = Intent(context, SignService::class.java).setAction(SignService.ACTION_RETRY)
        if (retrySubMode != null) {
            intent.putExtra(SignService.EXTRA_SUB_MODE, retrySubMode)
        }
        return trampolineIntent(context, SignService.ACTION_RETRY, retrySubMode, 4)
    }

    private fun finishIntent(context: Context): PendingIntent =
        trampolineIntent(context, SignService.ACTION_FINISH, null, 5)

    private fun locationSettingsIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            3,
            Intent(context, SignSettingsTrampolineActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun chooserIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            1,
            Intent(context, SignLocationActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            // 标记「从通知点进来」：主界面据此取消结束态的延时降级。
            action = NotificationDowngrade.ACTION_FROM_NOTIFICATION
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
