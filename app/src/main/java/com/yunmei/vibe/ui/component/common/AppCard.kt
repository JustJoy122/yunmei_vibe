/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 直接使用该模式原生的卡片容器，不做圆角/底色/内边距的抹平。
 */

package com.yunmei.vibe.ui.component.common

import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.basic.Card as CouiCard
import io.github.suqi8.coui.kmp.basic.CardDefaults as CouiCardDefaults
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle

/**
 * 通用卡片容器。
 *
 * 对外统一成「标题 + 若干行」，内部两种模式各用各的原生容器：
 * - Material 走 [SegmentedColumn]，每个 `items` 元素就是一段可独立成形的行，
 *   圆角、按下态、行间距全部由 `SegmentedColumn` 与 `SegmentedListItem` 决定；
 * - Miuix 走 [SmallTitle] + [Card]，标题与卡片的间距沿用设置页既有口径
 *   （标题 `top = 20.dp`、卡片 `top = 8.dp`），圆角与底色由 `Card` 默认值决定。
 *
 * 之所以用 `items: List<@Composable () -> Unit>` 而不是 `content: @Composable ColumnScope.() -> Unit`：
 * Material 的分段卡片需要把每一行当成独立条目参与圆角计算，合并成一个 lambda 就没法分段了。
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    title: String = "",
    visibleLen: Int = 0,
    items: List<@Composable () -> Unit>,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(
            modifier = modifier,
            title = title,
            visibleLen = visibleLen,
            content = items,
        )

        UiMode.Coui -> Column(modifier = modifier) {
            if (title.isNotEmpty()) {
                CouiText(
                    text = title,
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, end = 28.dp),
                )
            }
            CouiCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                insideMargin = PaddingValues(0.dp),
                colors = CouiCardDefaults.defaultColors(
                    color = io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme.cardBackground,
                ),
            ) {
                Column {
                    items.forEach { item -> item() }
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
                    items.forEach { item -> item() }
                }
            }
        }
    }
}
