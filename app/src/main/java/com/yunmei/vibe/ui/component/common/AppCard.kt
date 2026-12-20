/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 直接使用该模式原生的卡片容器，不做圆角/底色/内边距的抹平。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.LocalCouiLibrary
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
     */
    fun item(key: Any? = null, content: @Composable () -> Unit)
}

private class AppCardItem(val key: Any?, val content: @Composable () -> Unit)

private class AppCardScopeImpl : AppCardScope {
    val items = mutableListOf<AppCardItem>()

    override fun item(key: Any?, content: @Composable () -> Unit) {
        items += AppCardItem(key, content)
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
 * 用法：
 * ```
 * AppCard(title = "分组标题") {
 *     item { AppSettingItem(...) }
 *     item(key = "aes") { AppSettingRow(...) }
 * }
 * ```
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    title: String = "",
    visibleLen: Int = 0,
    content: AppCardScope.() -> Unit,
) {
    val scope = AppCardScopeImpl().apply(content)
    if (LocalUiMode.current == UiMode.Coui && LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        KitGroup(modifier = modifier, title = title.ifEmpty { null }) {
            scope.items.forEachIndexed { index, item ->
                androidx.compose.foundation.layout.Box { item.content() }
                if (index != scope.items.lastIndex) KitDivider()
            }
        }
        return
    }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(
            modifier = modifier,
            title = title,
            visibleLen = visibleLen,
            content = scope.items.map { it.content },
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
                    scope.items.forEach { item ->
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
                    scope.items.forEach { item -> item.content() }
                }
            }
        }
    }
}
