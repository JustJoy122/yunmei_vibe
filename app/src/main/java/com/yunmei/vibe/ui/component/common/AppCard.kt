/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 直接使用该模式原生的卡片容器，不做圆角/底色/内边距的抹平。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import io.github.suqi8.coui.kmp.basic.Card as CouiCard
import io.github.suqi8.coui.kmp.basic.CardDefaults as CouiCardDefaults
import io.github.suqi8.coui.kmp.basic.CardListGroup as CouiCardListGroup
import io.github.suqi8.coui.kmp.preference.PreferenceCategory as CouiPreferenceCategory
import io.github.suqi8.coui.kmp.theme.COUITheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner

/**
 * Itos 列表一组相邻行的首末边缘（对应 ItosEO `CouiItemEdges`）。
 *
 * Kit 的 `Group` 把卡片裁成 24dp 大圆角；组内首行顶部、末行底部各多撑 2dp 才不会被圆角裁到
 * 内容（ItosEO `couiGroupItemEdges`：只有首/末且非单行时补偿）。[AppCard] 在 Itos 分支为每个
 * 可见行提供，[AppSettingItem]、[AppSettingRow]、[AppDropdown] 读取后叠加到行内边距与最小高度。
 */
internal data class ItosListEdges(val top: Dp = 0.dp, val bottom: Dp = 0.dp) {
    val active: Boolean get() = top > 0.dp || bottom > 0.dp

    /** Kit `Item` 默认内边距（horizontal 16dp / vertical 10dp）叠加首末补偿。 */
    val contentPadding: PaddingValues
        get() = PaddingValues(
            start = 16.dp,
            top = 10.dp + top,
            end = 16.dp,
            bottom = 10.dp + bottom,
        )

    /** 行最小高度 48dp + 首末补偿，与 ItosEO `CouiItemEdges.applyMinHeight` 同构。 */
    fun applyMinHeight(modifier: Modifier): Modifier =
        if (!active) modifier else modifier.then(Modifier.defaultMinSize(minHeight = 48.dp + top + bottom))
}

internal fun itosListEdges(first: Boolean, last: Boolean): ItosListEdges = ItosListEdges(
    top = if (first && !last) 2.dp else 0.dp,
    bottom = if (last && !first) 2.dp else 0.dp,
)

/** 当前行在 [AppCard] Itos 分组内的首末边缘；不在卡片内时为零补偿。 */
internal val LocalItosListEdges = staticCompositionLocalOf { ItosListEdges() }

/**
 * Itos 列表图标缩放（对应 ItosEO `LocalCouiListIconScale`）。
 * ItosEO 只在设置页整体提供 0.95f（`SettingsCoui.kt:61`），其余页面保持 1f；由 `SettingsItos` 提供。
 */
internal val LocalItosListIconScale = staticCompositionLocalOf { 1f }

/**
 * [AppCard] 的行作用域。
 *
 * 一行就是一段「可以独立成形的条目」：Material 需要按条目计算首行/中间行/末行的圆角，
 * COUI 需要把它交给 `CardListGroup` 去画分隔线与按下态，Miuix 则直接平铺。
 * 因此这里不能收成一个 `@Composable ColumnScope.() -> Unit`。
 */
@Stable
interface AppCardScope {
    /**
     * 添加一行。
     *
     * @param key 稳定标识。COUI 的 `CardListGroup` 用 key 保留每一行的交互状态，
     *   条件渲染的行务必传 key，否则状态会在行增减时错位。
     * @param visible 是否显示。Itos 分支用 `AnimatedVisibility` 承载，隐藏时保留
     *   展开/收起动画（对照 ItosEO `SegmentedColumn` 的 `item(key, visible)` 语义）；
     *   其余主题只渲染可见行，不引入动画。
     */
    fun item(key: Any? = null, visible: Boolean = true, content: @Composable () -> Unit)
}

private class AppCardItem(
    val key: Any?,
    val visible: Boolean,
    val content: @Composable () -> Unit,
)

private class AppCardScopeImpl : AppCardScope {
    val items = mutableListOf<AppCardItem>()

    override fun item(key: Any?, visible: Boolean, content: @Composable () -> Unit) {
        items += AppCardItem(key, visible, content)
    }
}

/**
 * 通用卡片容器。
 *
 * 对外统一成「标题 + 若干行」，内部三种模式各用各的原生容器：
 * - Material：走 [SegmentedColumn]，每一行独立参与分段圆角计算；
 * - COUI：标题走 `PreferenceCategory`，卡片走 `Card` + `CardListGroup`
 *   （分隔线起点对齐图标、终点距卡片 16dp，都由 `CardListGroup` 负责）；
 * - Miuix：走 [SmallTitle] + [Card]，标题与卡片间距沿用设置页既有口径。
 *
 * Itos 分支对齐 ItosEO `SegmentedColumn`：
 * - 行支持 `visible` + `AnimatedVisibility`（展开/收起随行一起走，分隔线画在行内，
 *   隐藏时随行收起，不会留下悬空分隔线）；
 * - 分隔线缩进由 [dividerStartIndent] 控制：默认 16dp（无图标卡片），带行首图标的
 *   设置卡片传 56dp（16dp 内边距 + 24dp 图标 + 16dp 间距，与 `SettingsCoui` 一致）。
 * - 间距对齐 ItosEO `CouiListGroup`：裁掉 Kit `Group` 内置的顶部留白（有标题 12dp / 无标题 16dp）
 *   与卡片左右 16dp 外边距，改由本组件自带等价间距——左右 16dp、底部 13dp
 *   （对应 ItosEO 页面统一 `padding(start=16.dp, end=16.dp, bottom=13.dp)`）。
 *   调用页不需要再给 AppCard 外层加水平 padding；分组之间的顶部间距由页面自己给。
 * - 首末可见行通过 [LocalItosListEdges] 获得 2dp 圆角补偿，图标缩放读取 [LocalItosListIconScale]。
 *
 * 用法：
 * ```
 * AppCard(title = "分组标题") {
 *     item { AppSettingItem(...) }
 *     item(key = "aes", visible = showAes) { AppSettingRow(...) }
 * }
 * ```
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    title: String = "",
    visibleLen: Int = 0,
    dividerStartIndent: Dp = 16.dp,
    content: AppCardScope.() -> Unit,
) {
    val scope = AppCardScopeImpl().apply(content)
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        // 首/末「可见」的条目下标：只有末可见行之前的行才画分隔线，避免最后一行隐藏时
        // 上方留下悬空分隔线；隐藏行本身仍参与组合，退场动画才能播完，但不吃首末补偿。
        val firstVisibleIndex = scope.items.indexOfFirst { it.visible }
        val lastVisibleIndex = scope.items.indexOfLast { it.visible }
        // 与 ItosEO `CouiListGroup` 同一裁剪算法：让 Kit Group 以「父宽 + 左右各 16dp」测量
        // （Group 自己会给卡片内缩 16dp），再按裁掉外边距后的尺寸布局并偏移回原位；
        // 顶部同理多量出 Group 自带的 categoryTopSpacing(12dp)/groupSpacing(16dp) 后裁掉。
        // 净效果：卡片左右仍内缩 16dp（与改前一致），卡片下方 13dp；标题起点距屏 48dp
        // （本组件 16dp 页边距 + Kit Group 标题行自带 32dp，与 ItosEO 页 padding(16)+Group 同构）。
        val itosModifier = modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 13.dp)
            .layout { measurable, constraints ->
                val margin = 16.dp.roundToPx()
                val spacing = if (title.isEmpty()) 16.dp else 12.dp
                val top = spacing.roundToPx()
                val group = measurable.measure(
                    constraints.offset(horizontal = margin * 2, vertical = top),
                )
                layout(group.width - margin * 2, group.height - top) {
                    group.placeRelative(-margin, -top)
                }
            }
        KitGroup(modifier = itosModifier, title = title.ifEmpty { null }) {
            scope.items.forEachIndexed { index, item ->
                key(item.key ?: index) {
                    val edges = if (item.visible && firstVisibleIndex >= 0) {
                        itosListEdges(index == firstVisibleIndex, index == lastVisibleIndex)
                    } else {
                        ItosListEdges()
                    }
                    AnimatedVisibility(
                        visible = item.visible,
                        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
                    ) {
                        CompositionLocalProvider(LocalItosListEdges provides edges) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box { item.content() }
                                if (index < lastVisibleIndex) {
                                    KitDivider(
                                        startIndent = dividerStartIndent,
                                        endIndent = 16.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }
    val visibleItems = scope.items.filter { it.visible }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(
            modifier = modifier,
            title = title,
            visibleLen = visibleLen,
            content = visibleItems.map { it.content },
        )

        UiMode.Coui -> Column(modifier = modifier) {
            if (title.isNotEmpty()) {
                CouiPreferenceCategory(title = title)
            }
            CouiCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                cornerRadius = COUIRoundCorner.Normal.XL,
                insideMargin = PaddingValues(0.dp),
                colors = CouiCardDefaults.defaultColors(
                    color = COUITheme.colorScheme.cardBackground,
                ),
            ) {
                CouiCardListGroup {
                    visibleItems.forEach { item ->
                        item(key = item.key) { item.content() }
                    }
                }
            }
        }

        else -> Column(modifier = modifier) {
            if (title.isNotEmpty()) {
                SmallTitle(
                    text = title,
                    insideMargin = PaddingValues(
                        start = 16.dp,
                        top = 20.dp,
                        end = 28.dp,
                        bottom = 0.dp,
                    ),
                )
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Column {
                    visibleItems.forEach { item -> item.content() }
                }
            }
        }
    }
}
