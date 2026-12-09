/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 分支的页面骨架：把「Scaffold + 顶栏 + 滚动行为 + 弹层宿主」
 * 收成一个模板，所有 COUI 页面都以它为入口，避免每页各写一套。
 */

package com.yunmei.vibe.ui.component.coui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppTopBarState
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import io.github.suqi8.coui.kmp.basic.Scaffold as CouiScaffold
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import io.github.suqi8.coui.kmp.basic.VerticalScrollBar
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.basic.rememberScrollBarAdapter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.Color

/** 内容区与底栏之间的收尾间距，对齐官方 `AppPageContentPadding` 的 12dp。 */
private val ContentBottomTailGap = 12.dp

/**
 * COUI 标准页面模板。
 *
 * 负责七件事，页面只需要提供标题与内容：
 * 1. [CouiScaffold] 的 `containerColor` 用 `backgroundWithCard`（有卡片的页面该用这个角色）；
 * 2. 顶栏放进 `topBar` 插槽，[AppTopBar] 已经是独立的 composable，可直接被插槽调用；
 * 3. 内容区消费 `paddingValues`，并把底部换成
 *    `max(Scaffold 给的 bottom, 导航栏) + 12dp + extraBottomPadding`——
 *    官方 `appPageContentPadding` 就是这套口径，页面里不需要再自己算安全区；
 * 4. 内容区挂 `scrollEndHaptic` + `overScrollVertical` + [appTopBarNestedScroll]，
 *    滚动到底的触感与越界回弹都对齐官方 `Modifier.appPageScroll`；
 * 5. `popupHost` 用 `Scaffold` 的默认值（`COUIPopupHost()`），下拉菜单、日期选择器等浮层才会挂到根 Scaffold 上；
 * 6. 页面内容由 [CouiBackdropHost] 录制进 `LayerBackdrop`，顶栏与弹窗因此能采到「内容区」的模糊；
 *    API 33 以下自动退化为无模糊，页面照常渲染；
 * 7. `bottomBar` 槽包一层 `navigationBarsPadding()`——COUI 的 `Scaffold` 用 `looseConstraints`
 *    测量底栏且不加 inset（见官方 `Scaffold.kt`），这一层必须由模板提供，页面里不再各写一遍。
 *
 * 页面里的滚动容器（`LazyColumn` / `Column`）不需要再自己加水平或底部 `padding`——外层已经消费过了。
 *
 * @param title 顶栏标题
 * @param topBar 由 `rememberAppTopBarState()` 得到的顶栏状态，必须与内容共用同一个
 * @param modifier 外层修饰符
 * @param onBack 返回回调，`null` 时不渲染返回键
 * @param actions 顶栏右侧动作（图标按钮等），默认没有
 * @param bottomBar 底部固定区域（主按钮等），可空；安全区由模板处理
 * @param extraBottomPadding 额外底部留白，用于给悬浮底栏让位（如首页、门锁页的 `bottomInnerPadding`）
 * @param content 页面内容，已经处理过安全区与滚动行为
 */
@Composable
fun CouiScreenTemplate(
    title: String,
    topBar: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    extraBottomPadding: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            // 顶栏外面再包一层与页面底色相同的背景：
            // 状态栏（时间/电量区域）由顶栏自己吃 inset，一旦顶部露出 Scaffold 的底色或
            // 转场瞬间的前一页，就会看到一条色带。这里把「状态栏 + 顶栏」整体铺成同一色。
            // 有 backdrop（模糊生效）时留透明白底，否则会盖住 blur 采样。
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (backdrop == null) {
                                COUITheme.colorScheme.backgroundWithCard
                            } else {
                                Color.Transparent
                            }
                        ),
                ) {
                    AppTopBar(
                        title = title,
                        state = topBar,
                        onBack = onBack,
                        actions = actions,
                    )
                }
            },
            bottomBar = {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    bottomBar()
                }
            },
            containerColor = COUITheme.colorScheme.backgroundWithCard,
        ) { paddingValues ->
            ContentWithInsetsAndScroll(
                paddingValues = paddingValues,
                extraBottomPadding = extraBottomPadding,
                topBar = topBar,
                backdrop = backdrop,
                content = content,
            )
        }
    }
}

@Composable
private fun ContentWithInsetsAndScroll(
    paddingValues: PaddingValues,
    extraBottomPadding: Dp,
    topBar: AppTopBarState,
    backdrop: LayerBackdrop?,
    content: @Composable () -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentPadding = remember(paddingValues, navigationBarBottom, extraBottomPadding) {
        PageContentPadding(
            inner = paddingValues,
            bottom = maxOf(
                paddingValues.calculateBottomPadding(),
                navigationBarBottom,
            ) + ContentBottomTailGap + extraBottomPadding,
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            // 官方 `Modifier.appPageScroll` 的三段：滚动到底触感 → 越界回弹 → 顶栏折叠联动。
            .scrollEndHaptic()
            .overScrollVertical()
            .appTopBarNestedScroll(topBar)
            // 录制内容区：顶栏与弹窗都从这里采样。
            // 顶栏是 Scaffold 的兄弟节点（后绘制），不会被录进这一层。
            .couiRecordBackdrop(backdrop)
    ) {
        content()
    }
}

/**
 * 只在底部做替换、其余三边透传的 [PaddingValues]。
 *
 * 用独立实现而不是 `copy`，是因为 [PaddingValues] 的左右内边距要按 [LayoutDirection] 求值，
 * 必须在 layout 阶段才知道最终数值。
 */
private class PageContentPadding(
    private val inner: PaddingValues,
    private val bottom: Dp,
) : PaddingValues {

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        inner.calculateLeftPadding(layoutDirection)

    override fun calculateTopPadding(): Dp = inner.calculateTopPadding()

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        inner.calculateRightPadding(layoutDirection)

    override fun calculateBottomPadding(): Dp = bottom
}

/**
 * COUI 标准页面模板的「长列表」版本。
 *
 * 与 [CouiScreenTemplate] 的区别只在内容区：
 * - 内容用 [LazyColumn] 承载（官方 [AppPageList] 的做法），惰性组合，长列表不重建所有条目；
 * - 挂官方 [rememberCOUIFlingBehavior] 的抛掷手感；
 * - 右侧叠官方 [VerticalScrollBar]，滚动位置可见；
 * - 内边距改由 `contentPadding` 提供（而不是给容器加 `padding`），
 *   这样列表项能滚到顶栏下方、又被顶栏盖住，滚动条也能用同一份 `trackPadding` 对齐。
 *
 * 安全区、顶栏折叠联动、背景录制与 [CouiScreenTemplate] 共用同一套实现。
 *
 * @param content `LazyListScope` 内容，调用方用 `item { }` / `items( ) { }` 组织
 */
@Composable
fun CouiLazyScreenTemplate(
    title: String,
    topBar: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    extraBottomPadding: Dp = 0.dp,
    content: LazyListScope.() -> Unit,
) {
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            // 顶栏外面再包一层与页面底色相同的背景：
            // 状态栏（时间/电量区域）由顶栏自己吃 inset，一旦顶部露出 Scaffold 的底色或
            // 转场瞬间的前一页，就会看到一条色带。这里把「状态栏 + 顶栏」整体铺成同一色。
            // 有 backdrop（模糊生效）时留透明白底，否则会盖住 blur 采样。
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (backdrop == null) {
                                COUITheme.colorScheme.backgroundWithCard
                            } else {
                                Color.Transparent
                            }
                        ),
                ) {
                    AppTopBar(
                        title = title,
                        state = topBar,
                        onBack = onBack,
                        actions = actions,
                    )
                }
            },
            bottomBar = {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    bottomBar()
                }
            },
            containerColor = COUITheme.colorScheme.backgroundWithCard,
        ) { paddingValues ->
            val navigationBarBottom =
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val contentPadding = remember(paddingValues, navigationBarBottom, extraBottomPadding) {
                PageContentPadding(
                    inner = paddingValues,
                    bottom = maxOf(
                        paddingValues.calculateBottomPadding(),
                        navigationBarBottom,
                    ) + ContentBottomTailGap + extraBottomPadding,
                )
            }
            val listState = rememberLazyListState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .scrollEndHaptic()
                        .overScrollVertical()
                        .appTopBarNestedScroll(topBar)
                        .couiRecordBackdrop(backdrop),
                    state = listState,
                    contentPadding = contentPadding,
                    flingBehavior = rememberCOUIFlingBehavior(),
                    content = content,
                )
                VerticalScrollBar(
                    adapter = rememberScrollBarAdapter(listState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                    trackPadding = contentPadding,
                )
            }
        }
    }
}
