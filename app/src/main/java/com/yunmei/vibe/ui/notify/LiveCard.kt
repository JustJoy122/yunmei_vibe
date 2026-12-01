package com.yunmei.vibe.ui.notify

import androidx.compose.runtime.Immutable

/**
 * 实况通知（焦点通知 / 原子岛 / 流体云 / 超级岛）的统一数据模型。
 *
 * 设计约束：
 *  - 这里只放「业务事实」，不出现任何厂商字段名（`param_v2`、`notification.superx`、`intentEntity` …）；
 *  - 各厂商适配层（[MiIslandNotification]、[VivoIslandExtras]、[OppoFluidCloudSpec]）负责把本模型翻译成自己的 JSON；
 *  - 渠道 ID、通知 ID、进度分段、结束态降级这些行为敏感的东西**不在本模型里**，仍由
 *    `UnlockNotifications` / `SignNotifications` 持有。
 */
@Immutable
data class LiveCard(
    /** 主标题，如「开门中」「打卡中」。 */
    val title: String,
    /** 副文本，如门锁名、阶段说明。 */
    val content: String = "",
    /** 胶囊短文本；为空时各适配层回退到 [title]。 */
    val shortText: String = "",
    /** 0..100，null 表示无进度。 */
    val percent: Int? = null,
    /** true = 进行中（进度态），false = 结果态。 */
    val inProgress: Boolean = true,
    /** 仅结果态有意义：true 成功、false 失败、null 未知。 */
    val success: Boolean? = null,
) {
    val normalizedPercent: Int get() = (percent ?: 0).coerceIn(0, 100)

    val islandTitle: String get() = shortText.ifEmpty { title }

    /** 供各厂商做「同一张卡片的强标识」，避免更新落到别人的通知上。 */
    fun identifier(key: String): String = "${key}_${title.hashCode()}_${content.hashCode()}"
}
