package com.yunmei.vibe.ui.notify

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

/**
 * OPPO 流体云（意图共享 / 智能意图）适配：把 [LiveCard] 序列化成 OPPO 要求的
 * `IntelligentIntent` JSON 字符串。
 *
 * 字段名与层级逐字对照《OPPO 流体云推送指南》（移动推送 Android SDK 手册 → 安卓灵动岛
 * 推送指南 → OPPO 流体云推送指南）里「AndroidOppoIntelligentIntent 的结构」参数表，
 * 以及「快速开始」的示例 JSON：
 *  - 顶层：`intentName` / `identifier` / `timestamp` / `serviceId` /
 *    `intentAction` / `intentEntity`；
 *  - `intentAction` 内：`actionStatus`；
 *  - `intentEntity` 内：`entityName` / `entityId` / `milestone` / `capsule` /
 *    `primary` / `secondaryData`。
 *
 * 文档给出的两条硬限制（同篇「流体云限制」一节）：
 *  - 流体云仅支持 ColorOS 15 及以上的 OPPO 手机；
 *  - 胶囊受系统限制，OS15 上最长只显示 5 分钟，不受销卡延时控制；不同 `entityName`
 *    的销卡延时（场景退出时间）不同，超时未收到新推送就销卡。
 *
 * 本对象只负责「翻译」，不负责发送：端侧在应用进程活跃时通过 ContentProviderClient
 * 调用意图共享服务，服务端则把这里生成的字符串塞进移动推送的
 * `AndroidOppoIntelligentIntent` 参数。
 */
object OppoFluidCloudSpec {

    /** actionStatus = 0：创建流体云。来源：参数表 actionStatus 取值说明。 */
    const val STATUS_CREATE = 0

    /** actionStatus = 1：更新流体云。来源：参数表 actionStatus 取值说明。 */
    const val STATUS_UPDATE = 1

    /** actionStatus = 2：结束流体云。来源：参数表 actionStatus 取值说明。 */
    const val STATUS_END = 2

    /**
     * 意图名称。来源：参数表 `intentName`（String，必选，「意图名称」）。
     *
     * 文档示例为 `Example.Progress`，命名形如「业务.场景」，具体取值需与 OPPO 侧约定；
     * 这里固定成云莓自己的意图名。当前 API 不开放该参数（[buildJson] 签名由调用约定
     * 固定），若 OPPO 要求改名，只改这一处即可。
     */
    private const val INTENT_NAME = "Yunmei.LiveCard"

    /** 与 OPPO 同源的厂商名（`Build.MANUFACTURER` / `Build.BRAND` 的常见取值）。 */
    private val OPPO_FAMILY = setOf("oppo", "realme", "oneplus")

    /**
     * OPPO / 一加 / realme 机型的**粗筛**，返回 true 不代表流体云真的可用。
     *
     * 只做厂商名判断：取 [Build.MANUFACTURER] 与 [Build.BRAND]，忽略大小写后与
     * oppo / realme / oneplus 比对。文档要求 ColorOS 15 及以上，但 ColorOS 版本号、
     * 系统意图共享特性开关、ContentProvider 是否可用都无法从这两个字段静态判定。
     *
     * 真正的可用性**必须真机 + OPPO 下发的 serviceId 才能验证**：应用要先向 OPPO 登记
     * 并拿到 client_id / client_secret（推送通道配置用），卡片 ID 由 OPPO 按入口下发；
     * 端侧还依赖系统意图共享服务的 ContentProvider 实际可解析。因此本方法只能回答
     * 「值不值得尝试」，不能作为功能开关的唯一依据；调用方仍需对发送/渲染失败做降级
     * （例如回退普通通知）。
     */
    @Suppress("UNUSED_PARAMETER")
    fun isSupported(context: Context): Boolean =
        isOppoFamily(Build.MANUFACTURER) || isOppoFamily(Build.BRAND)

    /**
     * 生成一帧流体云 `IntelligentIntent` 的紧凑 JSON（[JSONObject.toString] 输出，
     * 无缩进、无多余空白），用于端侧意图共享或推送接口的
     * `AndroidOppoIntelligentIntent` 参数。
     *
     * 文档说 `intentEntity` 下的 `milestone` / `capsule` / `primary` 在参数表里都是必选
     * JSON，但**只给出了示例值**，各子字段的完整定义在「垂域里程碑」和五个样式模板
     * 文档里（本地未抓取）。因此这里只写文档示例中出现过、且与 [LiveCard] 有对应关系
     * 的子字段；没有数据来源的字段一律不写，具体缺口见各段注释。
     *
     * @param card 统一的实况卡片模型，提供标题、副文本、胶囊短文本与进度。
     * @param identifier 本次意图共享的唯一 id（参数表 `identifier`）。同一张卡片的
     *   创建 / 更新 / 结束必须复用同一个值；本实现同时把它写进 `intentEntity.entityId`，
     *   因为文档「问题排查」要求更新/结束时 `entityId` 与创建时一致，复用可保证三者对齐。
     * @param serviceId OPPO 下发的流体云卡片 ID（示例 `999900001`）。文档的 `serviceId`
     *   是 `{"launcher": "...", "fluidCloud": "..."}`，每个入口一个 ID；本方法签名只
     *   接收一个，故只写入 `fluidCloud` 入口，`launcher` 入口需另取 ID（当前未暴露）。
     * @param entityName 垂域名，必须是文档枚举值之一，否则系统不会按对应垂域渲染：
     *  - `TAXI` 打车服务；
     *  - `DELIVERY` 外卖配送；
     *  - `PICKUP` 到店取餐；
     *  - `MATCH` 赛事比分；
     *  - `NAVIGATION` 驾车导航；
     *  - `TASK` 任务。
     * @param actionStatus 流体云操作类型，取 [STATUS_CREATE] / [STATUS_UPDATE] /
     *   [STATUS_END]。
     * @param timestampMs 意图共享发生的系统时间戳，单位毫秒（参数表 `timestamp`，Long）。
     * @return 紧凑 JSON 字符串，形如
     *   `{"intentName":"...","identifier":"...","timestamp":...,"serviceId":{...},...}`。
     */
    fun buildJson(
        card: LiveCard,
        identifier: String,
        serviceId: String,
        entityName: String,
        actionStatus: Int,
        timestampMs: Long,
    ): String {
        // [LiveCard.inProgress] / [LiveCard.success] 暂不参与序列化：文档的参数表里没有
        // 「结果态 / 成功失败」这种字段，结果只能靠 milestone 的 code/text 与文案表达，
        // 而 milestone 的枚举值未取证（见下）。故这里只翻译 title / content / shortText /
        // percent 四个有明确落点的业务事实。
        val root = JSONObject()

        // 来源：参数表 intentName（String，必选，意图名称）。
        root.put("intentName", INTENT_NAME)

        // 来源：参数表 identifier（String，必选，本次意图共享的唯一 id）。
        root.put("identifier", identifier)

        // 来源：参数表 timestamp（Long，必选，毫秒时间戳）。
        root.put("timestamp", timestampMs)

        // 来源：参数表 serviceId（JSON，必选，「卡片 ID，每个入口对应一个 serviceId」）
        // 与示例 `{"launcher": "...", "fluidCloud": "..."}`。launcher 入口的 ID 未提供，
        // 不写该键（见方法 KDoc 的 @param serviceId）。
        val serviceIdJson = JSONObject()
        serviceIdJson.put("fluidCloud", serviceId)
        root.put("serviceId", serviceIdJson)

        // 来源：参数表 intentAction（JSON，必选，描述意图的动作）与 actionStatus
        // （Int，必选：0 创建 / 1 更新 / 2 结束）。
        val intentAction = JSONObject()
        intentAction.put("actionStatus", actionStatus)
        root.put("intentAction", intentAction)

        // 来源：参数表 intentEntity（JSON，必选，垂域实体内容）。
        val intentEntity = JSONObject()

        // 来源：参数表 entityName（String，必选，垂域名称）。
        intentEntity.put("entityName", entityName)

        // 来源：参数表 entityId（String，必选，「业务可传订单号之类的标识」）。
        // 复用 identifier 是为了满足文档「更新/结束时的 entityId 必须与创建时相同」。
        intentEntity.put("entityId", identifier)

        // 来源：参数表 milestone（JSON，必选，「详见垂域里程碑」）。
        // 本地没有抓取「垂域里程碑」文档，code / text 的枚举值无从抄录，故整个
        // milestone 留空不写 —— 这是当前实现最主要的缺口，真机联调前需按 entityName
        // 补齐（示例：{"code": 30, "text": "vehicle_coming"}）。

        // 来源：参数表示例 capsule（JSON，必选，胶囊信息）。
        // 文档只给出 leftImg / rightText / legacyImg / legacyText；图片是网络 URL，
        // 端侧没有可用素材（且不引用 R 资源），故只写两个文本字段。
        val capsule = JSONObject()
        capsule.put("rightText", card.islandTitle)
        capsule.put("legacyText", card.islandTitle)
        intentEntity.put("capsule", capsule)

        // 来源：参数表示例 primary（JSON，必选，卡片主要信息）。
        val primary = JSONObject()

        // title 是数组，元素示例为 { "text", "color", "darkColor" }；
        // 云莓的卡片没有配色要求，故只写 text，不带 color / darkColor。
        val titleArray = JSONArray()
        val titleItem = JSONObject()
        titleItem.put("text", card.title)
        titleArray.put(titleItem)
        primary.put("title", titleArray)

        // content 来源：参数表示例（String）。card.content 为空时不写，避免空字符串
        // 被系统当成一行空白渲染。
        if (card.content.isNotEmpty()) {
            primary.put("content", card.content)
        }

        // rightImg / clickAction / miniImg 来源：参数表示例。三者都需要图片地址或
        // 跳转链接，端侧暂无（且不引用 R 资源），留空不写。
        intentEntity.put("primary", primary)

        // 来源：参数表 secondaryData（JSON，可选，卡片扩展信息）与示例
        // { "type": "PROGRESS", "progress": 20, "indicatorImg": "...",
        //   "style": "inside", "nodeLabels": [...] }。
        // 只有带进度的卡片才写（没有 percent 时写 PROGRESS 没有意义）。
        if (card.percent != null) {
            val secondaryData = JSONObject()
            // type / style 的取值域文档只给了示例，没有枚举表，照抄示例值。
            secondaryData.put("type", "PROGRESS")
            secondaryData.put("progress", card.normalizedPercent)
            secondaryData.put("style", "inside")
            // indicatorImg 需要图片 URL；nodeLabels 需要业务阶段名列表，
            // LiveCard 都没有对应字段，留空不写。
            intentEntity.put("secondaryData", secondaryData)
        }

        // extra（可选，业务扩展数据）与 isSensitive（可选，Boolean，默认不含敏感数据）
        // 都不写：云莓卡片没有额外业务字段，也不涉及金额 / 地理位置等敏感数据。

        root.put("intentEntity", intentEntity)

        return root.toString()
    }

    /** 厂商名比对，忽略大小写与首尾空白。 */
    private fun isOppoFamily(value: String?): Boolean =
        value != null && value.trim().lowercase() in OPPO_FAMILY
}
