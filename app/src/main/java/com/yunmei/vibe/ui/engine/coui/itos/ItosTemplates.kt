// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Scaffold as KitScaffold
import com.itos.coui.topappbar.TopAppBar as KitTopAppBar
import com.yunmei.vibe.ui.component.common.AppTopBarState
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.message.LocalGlobalMessageHostProvided

/**
 * Itos 页面内容区的安全区与顶栏内边距。
 * 模板把内容铺满整个 Kit Scaffold（Edge-to-Edge），这份内边距必须由**可滚动内容的内部**消费：
 * 页面把它接到滚动修饰符之后（`Modifier.verticalScroll(...).padding(LocalItosPageContentPadding.current)`）。
 * 若直接给内容容器加 padding，内容会被挤出顶栏之外。
 */
val LocalItosPageContentPadding = staticCompositionLocalOf { PaddingValues(0.dp) }

/** 内容区与顶栏/底栏之间的收尾间距。 */
private val ContentBottomTailGap = 12.dp

/** 顶栏与第一项内容之间的间距。 */
private val TopBarGap = 12.dp

/**
 * Itos 标准页面模板：Kit Scaffold + Kit TopAppBar + 底部栏槽 + 弹层宿主。
 *
 * - 底色取 [ItosTheme.colorScheme].backgroundWithCard（有卡片的页面用这个角色）；
 * - 顶栏用 COUI-Kit 的紧凑 TopAppBar（52dp，自带状态栏安全区与返回/操作槽）；
 *   注意：Kit 的紧凑 TopAppBar 不折叠大标题，[topBar] 里的 Material3 滚动行为只用于
 *   喂给内容区的嵌套滚动连接，不会让顶栏收缩；
 * - 内容区铺满整个 Scaffold，内边距通过 [LocalItosPageContentPadding] 交给页面内部滚动容器消费；
 * - [bottomBar] 槽由模板包一层 `navigationBarsPadding()` 并铺不透明底色，页面里不必再写安全区；
 * - [overlayContent] 与正文同层叠放（弹窗、弹层、ActionSheet 放这里）；
 * - [messageHostEnabled] 为 true 且根外壳没有提供全局消息宿主时，模板自带 [ItosMessageHost]。
 */
@Composable
fun ItosScreenTemplate(
    title: String,
    modifier: Modifier = Modifier,
    topBar: AppTopBarState? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    KitScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = scheme.backgroundWithCard,
        topBar = {
            ItosTopAppBar(
                title = title,
                onBack = onBack,
                actions = actions,
            )
        },
        bottomBar = {
            if (bottomBar != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(scheme.backgroundWithCard)
                        .navigationBarsPadding(),
                ) {
                    bottomBar()
                }
            }
        },
    ) { innerPadding ->
        val contentPadding = rememberItosPageContentPadding(
            inner = innerPadding,
            extraBottomPadding = extraBottomPadding,
        )
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (topBar != null) Modifier.appTopBarNestedScroll(topBar) else Modifier,
                    ),
            ) {
                CompositionLocalProvider(LocalItosPageContentPadding provides contentPadding) {
                    Column(modifier = Modifier.fillMaxSize(), content = content)
                }
            }
            ItosOverlayLayer(
                overlayContent = overlayContent,
                messageHostEnabled = messageHostEnabled,
            )
        }
    }
}

/**
 * Itos 长列表页面模板：[ItosScreenTemplate] 的 LazyColumn 版。
 * 内边距走 `contentPadding`，列表项可以滚到顶栏下方又被顶栏盖住。
 */
@Composable
fun ItosLazyScreenTemplate(
    title: String,
    modifier: Modifier = Modifier,
    topBar: AppTopBarState? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    KitScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = scheme.backgroundWithCard,
        topBar = {
            ItosTopAppBar(
                title = title,
                onBack = onBack,
                actions = actions,
            )
        },
        bottomBar = {
            if (bottomBar != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(scheme.backgroundWithCard)
                        .navigationBarsPadding(),
                ) {
                    bottomBar()
                }
            }
        },
    ) { innerPadding ->
        val contentPadding = rememberItosPageContentPadding(
            inner = innerPadding,
            extraBottomPadding = extraBottomPadding,
        )
        val listState = rememberLazyListState()
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (topBar != null) Modifier.appTopBarNestedScroll(topBar) else Modifier,
                    ),
                state = listState,
                contentPadding = contentPadding,
                content = content,
            )
            ItosOverlayLayer(
                overlayContent = overlayContent,
                messageHostEnabled = messageHostEnabled,
            )
        }
    }
}

@Composable
private fun ItosTopAppBar(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    KitTopAppBar(
        title = {
            ItosText(
                text = title,
                style = ItosTheme.textStyles.headlineS,
                color = scheme.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                ItosIconButton(onClick = onBack) {
                    ItosIcon(
                        imageVector = ItosIcons.Basic.ArrowBack,
                        contentDescription = null,
                        tint = scheme.labelPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
        actions = actions,
    )
}

@Composable
private fun ItosOverlayLayer(
    overlayContent: @Composable () -> Unit,
    messageHostEnabled: Boolean,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        overlayContent()
        if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
            ItosMessageHost(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}

@Composable
private fun rememberItosPageContentPadding(
    inner: PaddingValues,
    extraBottomPadding: Dp,
): PaddingValues {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return remember(inner, navigationBarBottom, extraBottomPadding) {
        ItosPageContentPadding(
            inner = inner,
            bottom = maxOf(
                inner.calculateBottomPadding(),
                navigationBarBottom,
            ) + ContentBottomTailGap + extraBottomPadding,
        )
    }
}

/**
 * 只在底部做替换：底部取「Scaffold 给的底 + 收尾间距 + 额外让位」，顶部在 Scaffold 给的
 * 顶栏高度上再加 [TopBarGap]，左右透传。用独立实现而不是 `copy`，因为左右内边距要按
 * [LayoutDirection] 求值。
 */
private class ItosPageContentPadding(
    private val inner: PaddingValues,
    private val bottom: Dp,
) : PaddingValues {

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        inner.calculateLeftPadding(layoutDirection)

    override fun calculateTopPadding(): Dp = inner.calculateTopPadding() + TopBarGap

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        inner.calculateRightPadding(layoutDirection)

    override fun calculateBottomPadding(): Dp = bottom
}
