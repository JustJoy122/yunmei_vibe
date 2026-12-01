package com.yunmei.vibe.ui.notify

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import com.yunmei.vibe.R

/**
 * vivo 原子岛（原子通知 superX）适配：把 [LiveCard] 翻译成本地通知 extras。
 *
 * 事实来源（逐字对齐，未凭记忆补键名）：
 * 阿里云 EMAS 文档《vivo原子岛推送指南》的本地快照
 * `platform-research/raw/vivo-live-message.txt`。本文件只用到其中两处：
 *  - 「客户端本地创建/更新/结束原子岛」一节的示例代码（本地写 extras 的键名与类型）；
 *  - 「参数设置」一节 `liveMessage` 结构表（operation / scene / templateType / showNotify /
 *    keepDuration / changeRecord / templateData / capsuleData / islandData 的语义与取值）。
 *
 * 只实现**本地**路线：应用进程活跃时用 Android 原生通知 API 把参数塞进 `Notification.extras`。
 * 文档另一条「通过移动推送接口远程创建」的路线走 `AndroidVivoLiveMessage` JSON 字符串，
 * 需要服务端下发，不在本文件职责内（缺哪些键见文件末尾注释）。
 *
 * 文档「原子岛限制」一节的硬约束，调用方要自己守：
 *  - 同一活动最多 10s 刷新一次，超出的更新会被丢弃；
 *  - 超过 2 小时不更新、或单活动总时长超过 8 小时，系统会清除这条原子岛；
 *  - 更新/结束必须复用创建时的 notificationId（「问题排查」一节：核对
 *    `AndroidNotificationNotifyId` 是否与客户端创建原子岛时的 notificationId 相同），见 [notificationId]。
 */
object VivoIslandExtras {

    // ---------------------------------------------------------------- operation

    /** 文档「客户端本地创建/更新/结束原子岛」正文：`notification.superx.operation` 设 0/1/2 对应创建/更新/结束。 */
    const val OP_CREATE = 0

    /** 更新，见 [OP_CREATE] 的出处。 */
    const val OP_UPDATE = 1

    /** 结束，见 [OP_CREATE] 的出处。 */
    const val OP_END = 2

    // ---------------------------------------------------------------- template

    /**
     * 文档「参数设置」表 `templateType` 行：1 = 强调信息模板。
     *
     * 注意本地示例用的键名是 `notification.superx.template`（不是远程 JSON 里的 `templateType`），
     * 取值一致。
     */
    const val TEMPLATE_EMPHASIS = 1

    /**
     * 文档「参数设置」表 `templateType` 行：2 = 进度可视化模板。
     *
     * 该模板在远程路线靠 `templateData.progressInfo.progress` 喂数据；本地 extras 的键名文档没给，
     * 所以本文件**不**把 [LiveCard.percent] 写进进度字段（不猜键名），默认也不选这个模板。
     */
    const val TEMPLATE_PROGRESS = 2

    /**
     * 文档「参数设置」表 `templateType` 行：4 = 基础模板，且辅助信息区 `subInfo` 为必填项。
     * `subInfo` 只有远程 `templateData` 才描述，本地 extras 没有对应键，故本文件不使用。
     */
    const val TEMPLATE_BASIC = 4

    // ---------------------------------------------------------------- scene

    // 文档「参数设置」表 scene 行列举的场景，照抄原文拼写（含原文的 DELIEVERY / METTING 两处拼写，
    // 不擅自改成 DELIVERY / MEETING，避免与厂商侧比对失败）。
    const val SCENE_MOVIE = "MOVIE"
    const val SCENE_HEALTH_REGISTER = "HEALTH_REGISTER"
    const val SCENE_TAXI = "TAXI"
    const val SCENE_TAKEOUT = "TAKEOUT"
    const val SCENE_DELIEVERY = "DELIEVERY"
    const val SCENE_NAVIGATION = "NAVIGATION"
    const val SCENE_CAR_STATE = "CAR_STATE"
    const val SCENE_METTING = "METTING"
    const val SCENE_TRAIN = "TRAIN"
    const val SCENE_FLIGHT = "FLIGHT"

    /**
     * `scene` 是文档里的必填项，但列举的场景里**没有**门锁开门、打卡这两个业务场景
     * （表末只写了「等」）。这里取文档示例代码自己的取值 `HEALTH_REGISTER` 当占位，
     * 正式接入前必须与 vivo 线下对齐真实场景值 —— **未真机验证**，不要当成最终值。
     */
    const val DEFAULT_SCENE = SCENE_HEALTH_REGISTER

    // ---------------------------------------------------------------- keys

    // 以下键名全部逐字抄自文档「客户端本地创建/更新/结束原子岛」示例代码，未改写大小写。
    private const val KEY_OPERATION = "notification.superx.operation"
    private const val KEY_SHOW_NOTIFY = "notification.superx.showNotify"
    private const val KEY_TEMPLATE = "notification.superx.template"
    private const val KEY_CLICK_RESP = "notification.superx.clickResp"
    private const val KEY_SCENE = "notification.superx.scene"
    private const val KEY_BASE_INFOS = "notification.superx.baseInfos"
    private const val KEY_BASE_ICON = "notification.superx.baseInfos.icon"
    private const val KEY_BASE_TITLE = "notification.superx.baseInfos.title"
    private const val KEY_BASE_CONTENT = "notification.superx.baseInfos.content"

    /** 系统属性名，只用于给 [isSupported] 补一条 OriginOS / Funtouch 的旁证。 */
    private const val KEY_OS_NAME = "ro.vivo.os.name"

    @Volatile
    private var supportedCache: Boolean? = null

    // ---------------------------------------------------------------- support

    /**
     * 是否值得把通知写成原子岛。
     *
     * 判据（顺序即短路顺序）：
     *  1. 厂商必须是 vivo / iQOO（`Build.MANUFACTURER` 或 `Build.BRAND`，iQOO 机器两者可能只命中一个）；
     *  2. 系统属性 `ro.vivo.os.name` 能读到且明确是 Funtouch（非 OriginOS）时判否 —— 原子岛是 OriginOS 侧能力。
     *     该属性读不到时（反射可能被隐藏 API 策略拦掉）**不阻断**，避免真机误判为不支持；
     *  3. 通知总开关必须是开的（关掉后任何通知形态都不会显示）。
     *
     * 判定依据的局限，如实写在这里：
     *  - 文档「准备工作」要求先申请原子岛接入权限，「问题排查」给的官方查询手段是 vivo 推送 SDK 的
     *    `getSceneStatus`（对应场景开关是否打开）。本工程没有引入该 SDK，**没有**等价的可信查询接口，
     *    所以 [isSupported] 只能证明「是 vivo 机器 + 通知开着」，证明不了「这台机器上原子岛场景已开通」；
     *  - `ro.vivo.os.name` 的取值（OriginOS / Funtouch）来自公开资料的常识，文档快照里没写，
     *    属**未真机验证**的旁证，只用于排除明确不支持的机型；
     *  - 结果按进程缓存（与同目录的小米适配层一致），运行期改开关后需重启进程才会重新判定。
     */
    fun isSupported(context: Context): Boolean =
        supportedCache ?: computeSupported(context).also { supportedCache = it }

    private fun computeSupported(context: Context): Boolean {
        if (!isVivoDevice()) return false
        val osName = systemProperty(KEY_OS_NAME)
        if (osName != null && osName.contains("funtouch", ignoreCase = true)) return false
        return notificationsEnabled(context)
    }

    /** vivo 与 iQOO 都算：iQOO 的 manufacturer 常报 `vivo`，brand 报 `iqoo`，两边都看。 */
    private fun isVivoDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        return manufacturer.equals("vivo", ignoreCase = true) ||
            manufacturer.equals("iqoo", ignoreCase = true) ||
            brand.equals("vivo", ignoreCase = true) ||
            brand.equals("iqoo", ignoreCase = true)
    }

    private fun notificationsEnabled(context: Context): Boolean = runCatching {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.areNotificationsEnabled() ?: true
    }.getOrDefault(true)

    /** 读系统属性；隐藏 API 策略可能让反射失败，统一吞掉返回 null（与小米适配层同做法）。 */
    @SuppressLint("PrivateApi")
    private fun systemProperty(key: String): String? = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        val get = clazz.getMethod("get", String::class.java)
        (get.invoke(null, key) as? String)?.takeIf { it.isNotEmpty() }
    }.getOrNull()

    // ---------------------------------------------------------------- extras

    /**
     * 生成原子岛通知参数，交给 `Notification.Builder.setExtras` 使用。
     *
     * 写入的键（全部来自文档示例代码，「参数设置」表补语义）：
     *  - `notification.superx.operation`（int）创建/更新/结束 = [OP_CREATE]/[OP_UPDATE]/[OP_END]；
     *  - `notification.superx.showNotify`（boolean）原子岛展示失败时是否降级成普通通知，固定 true；
     *  - `notification.superx.template`（int）大卡模板，默认 [TEMPLATE_EMPHASIS]；
     *  - `notification.superx.scene`（string）必填场景，默认 [DEFAULT_SCENE]（见其 KDoc 的占位说明）；
     *  - `notification.superx.clickResp`（Parcelable/PendingIntent）点击响应，只有传入 [clickIntent] 时才写；
     *  - `notification.superx.baseInfos`（Bundle）基础信息容器，里面三个键仍然带完整前缀；
     *    - `notification.superx.baseInfos.icon`（Parcelable）图标，用工程已有
     *      `R.drawable.ic_notification_unlock` 转成 [Icon]；
     *    - `notification.superx.baseInfos.title`（CharSequence）[LiveCard.title]；
     *    - `notification.superx.baseInfos.content`（CharSequence）[LiveCard.content]；
     *      进行中且有进度时在末尾补一个 "45%" 文本（本地没有进度字段，只能退化成文字）。
     *
     * @param scene 场景值，默认 [DEFAULT_SCENE]；门锁/打卡没有官方场景，需线下确认。
     * @param clickIntent 点击跳转，文档示例名 `mPendingIntent`；为 null 时不写这个键。
     * @param template 大卡模板，默认 [TEMPLATE_EMPHASIS]。
     * @throws IllegalArgumentException [operation] 不是 [OP_CREATE]/[OP_UPDATE]/[OP_END] 之一时。
     */
    fun extras(
        context: Context,
        card: LiveCard,
        operation: Int,
        scene: String = DEFAULT_SCENE,
        clickIntent: PendingIntent? = null,
        template: Int = TEMPLATE_EMPHASIS,
    ): Bundle {
        require(operation in OP_CREATE..OP_END) {
            "notification.superx.operation 只接受 0/1/2（创建/更新/结束），收到 $operation"
        }

        val extras = Bundle()
        extras.putInt(KEY_OPERATION, operation)
        // 文档「参数设置」表 showNotify 行：原子通知展示失败时是否展示普通通知。本地示例也写了 true。
        extras.putBoolean(KEY_SHOW_NOTIFY, true)
        extras.putInt(KEY_TEMPLATE, template)
        extras.putString(KEY_SCENE, scene)
        if (clickIntent != null) {
            // 文档示例：b.putParcelable("notification.superx.clickResp", mPendingIntent)
            extras.putParcelable(KEY_CLICK_RESP, clickIntent)
        }

        // 文档示例：baseInfos 用独立 Bundle 装，但内部键仍带 "notification.superx.baseInfos." 前缀。
        val baseInfos = Bundle()
        // 文档示例：baseInfo.putParcelable("notification.superx.baseInfos.icon", icon)
        // 示例里 icon 的静态类型没写；这里用 android.graphics.drawable.Icon（Parcelable，createWithResource），
        // 未真机验证 vivo 端是否只接受 Bitmap 形态。
        baseInfos.putParcelable(
            KEY_BASE_ICON,
            Icon.createWithResource(context, R.drawable.ic_notification_unlock),
        )
        // 文档示例：baseInfo.putCharSequence("notification.superx.baseInfos.title", title)
        baseInfos.putCharSequence(KEY_BASE_TITLE, card.title)
        // 文档示例：baseInfo.putCharSequence("notification.superx.baseInfos.content", content)
        baseInfos.putCharSequence(KEY_BASE_CONTENT, contentText(card))
        extras.putBundle(KEY_BASE_INFOS, baseInfos)

        return extras
    }

    /**
     * 便捷方法：把 [extras] 挂到通知 builder 上，并顺手写一份普通通知的标题/正文当兜底。
     *
     * 注意 [Notification.Builder.setExtras] 是**整体替换**而不是合并，所以要保证在调用其它
     * `setExtras` / `addExtras` 之前用它；如果调用方自己还有 extras，请在拿到 [extras] 后自行合并。
     */
    fun apply(
        builder: Notification.Builder,
        context: Context,
        card: LiveCard,
        operation: Int,
        scene: String = DEFAULT_SCENE,
        clickIntent: PendingIntent? = null,
        template: Int = TEMPLATE_EMPHASIS,
    ): Notification.Builder {
        builder.setExtras(extras(context, card, operation, scene, clickIntent, template))
        // 文档示例另外设置了普通通知的标题/正文（traditional_notification_title 等），
        // 这里对齐成卡片文本，作为原子岛不可用时的降级展示。
        builder.setContentTitle(card.title)
        builder.setContentText(card.content.ifEmpty { " " })
        return builder
    }

    /**
     * 同一条活动要用的 notificationId：创建/更新/结束必须是同一个值
     * （文档「问题排查」一节：核对 AndroidNotificationNotifyId 与客户端创建时的 notificationId 相同）。
     *
     * [LiveCard.identifier] 已经是按标题+正文算的稳定串，这里再取哈希成 int。
     * 只在同一进程生命周期内稳定，跨进程重启后同一张卡片重启出来的 id 也会一致（字符串哈希是确定的）。
     */
    fun notificationId(card: LiveCard, key: String): Int = card.identifier(key).hashCode()

    // ---------------------------------------------------------------- internals

    /**
     * 卡片正文。本地 extras 没有进度字段（文档示例只给了 icon / title / content 三个 baseInfos 键），
     * 进行中且有进度时把百分比并进正文，至少让人看见数字。
     */
    private fun contentText(card: LiveCard): String = buildString {
        append(card.content)
        if (card.inProgress && card.percent != null) {
            if (isNotEmpty()) append(' ')
            append(card.normalizedPercent).append('%')
        }
    }.ifEmpty { " " }

    // 文档里有、但本地 extras 没有对应键，因此**没有**实现（不猜键名）：
    //  - keepDuration（结束后的存档时长，秒，最长 1h）：只在远程 liveMessage 里出现，本地示例没写；
    //  - changeRecord（更新序号的丢弃策略）：只在远程 liveMessage 里出现；
    //  - templateData / capsuleData / islandData（大卡、胶囊、原子岛胶囊的 JSON 结构）：
    //    远程是 JSON Object，本地 extras 文档没给字符串键；
    //  - customSuperx（特殊场景扩展信息，需与 vivo 线下对齐协议）；
    //  - displays（触点位掩码 0x001/0x010/0x100/…）；
    //  - 进度可视化模板真正需要的进度数值（templateData.progressInfo.progress 等）；
    //  - 失败/成功态：[LiveCard.success] 在文档的本地与远程两套参数里都没有独立字段，
    //    结果态只能靠 title / content 文案表达，由调用方决定措辞。
}
