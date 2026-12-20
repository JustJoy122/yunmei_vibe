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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.message.GlobalMessageHost
import com.yunmei.vibe.ui.component.message.LocalGlobalMessageHostProvided
import com.yunmei.vibe.ui.component.common.AppTopBarState
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import io.github.suqi8.coui.kmp.basic.Scaffold as CouiScaffold
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPanelMaterialBlur
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.itos.coui.layout.Scaffold as KitScaffold
import com.itos.coui.theme.CouiTheme as KitCouiTheme
import com.itos.coui.topappbar.TopAppBar as KitTopAppBar
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.LocalCouiLibrary
import io.github.suqi8.coui.kmp.basic.VerticalScrollBar
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.basic.rememberScrollBarAdapter

/**
 * COUI 页面内容区的安全区与顶栏内边距。
 *
 * 模板把内容铺满整个 Scaffold（Edge-to-Edge，官方 `AppPage.kt` 的布局），顶栏叠在内容之上，
 * 因此这份内边距必须由**可滚动内容的内部**消费：页面把它接到滚动修饰符之后
 * （`Modifier.verticalScroll(...).padding(LocalCouiPageContentPadding.current)`），
 * 内容初始时才会让开顶栏、滚动时又能从顶栏下方穿过。
 * 若直接给内容容器加 `padding`，内容会被挤出顶栏之外，辉光的 24dp 溢出带就会糊在卡片顶部。
 */
val LocalCouiPageContentPadding = staticCompositionLocalOf { PaddingValues(0.dp) }

/** 内容区与底栏之间的收尾间距，对齐官方 `AppPageContentPadding` 的 12dp。 */
private val ContentBottomTailGap = 12.dp

/** 顶栏与第一项内容之间的间距，对齐官方 `appPageContentPadding` 的 `topGap`。 */
private val TopBarGap = 12.dp

/**
 * COUI 标准页面模板。
 *
 * 负责七件事，页面只需要提供标题与内容：
 * 1. [CouiScaffold] 的 `containerColor` 用 `backgroundWithCard`（有卡片的页面该用这个角色）；
 * 2. 顶栏放进 `topBar` 插槽，[AppTopBar] 已经是独立的 composable，可直接被插槽调用；
 * 3. 内容区铺满整个 Scaffold（Edge-to-Edge），内边距通过 [LocalCouiPageContentPadding] 交给
 *    页面内部的滚动容器消费，并把底部换成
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
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        CouiKitScreenTemplate(
            title = title,
            topBar = topBar,
            modifier = modifier,
            onBack = onBack,
            actions = actions,
            bottomBar = bottomBar,
            extraBottomPadding = extraBottomPadding,
            overlayContent = overlayContent,
            messageHostEnabled = messageHostEnabled,
            content = content,
        )
        return
    }
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppTopBar(
                    title = title,
                    state = topBar,
                    onBack = onBack,
                    actions = actions,
                )
            },
            snackbarHost = {
                if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
                    GlobalMessageHost()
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
                overlayContent = overlayContent,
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
    overlayContent: @Composable () -> Unit = {},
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
    // 材质模糊（COUI 2.3.0）：在 Scaffold 的 content 槽里提供，而不是包在 CouiScaffold 调用处——
    // 官方 `Scaffold` 以「调用处能否读到 LocalPopupMaterialBlur」判断弹层宿主是否落在页面录制里
    // （`Scaffold.kt:120`），包在 Scaffold 外会让列表弹窗判定为「在录制内」而永远保持不透明。
    // provider 的 backdrop 是页面录制层；弹层本身渲染在根 Scaffold 的 popup host，不在录制范围内。
    // 作用域覆盖 content 与 overlayContent：两者里的弹窗/面板在调用处读取这两个 local。
    val materialBlurProvider = rememberCouiMaterialBlurProvider(backdrop)
    // 官方的层级是「录制层包住滚动效果」（`AppPage.kt:217-228`）：`layerBackdrop` 挂在
    // Scaffold content 的 Box 上，页面自己的列表再挂 `appPageScroll`（触感 / 越界回弹 /
    // 顶栏折叠联动）。顺序反了的话，`overScrollVertical()` 的 graphicsLayer 会把「录进
    // layer 的内容」和「屏幕上画的内容」拆成两套坐标，顶栏按 layer 坐标采样就会采到空白，
    // 表现为「层明明录到了、玻璃却是纯色」。
    CompositionLocalProvider(
        LocalPopupMaterialBlur provides materialBlurProvider,
        LocalPanelMaterialBlur provides materialBlurProvider,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .couiRecordBackdrop(backdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .appTopBarNestedScroll(topBar)
            ) {
                CompositionLocalProvider(LocalCouiPageContentPadding provides contentPadding) {
                    content()
                }
            }
            overlayContent()
        }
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

    override fun calculateTopPadding(): Dp = inner.calculateTopPadding() + TopBarGap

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
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    if (LocalCouiLibrary.current == CouiLibrary.CouiKit) {
        CouiKitLazyScreenTemplate(
            title = title,
            topBar = topBar,
            modifier = modifier,
            onBack = onBack,
            actions = actions,
            bottomBar = bottomBar,
            extraBottomPadding = extraBottomPadding,
            overlayContent = overlayContent,
            messageHostEnabled = messageHostEnabled,
            content = content,
        )
        return
    }
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppTopBar(
                    title = title,
                    state = topBar,
                    onBack = onBack,
                    actions = actions,
                )
            },
            snackbarHost = {
                if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
                    GlobalMessageHost()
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
            // 与普通模板同理：在 content 槽内提供材质模糊 provider，作用域覆盖列表与 overlayContent。
            val materialBlurProvider = rememberCouiMaterialBlurProvider(backdrop)
            CompositionLocalProvider(
                LocalPopupMaterialBlur provides materialBlurProvider,
                LocalPanelMaterialBlur provides materialBlurProvider,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .couiRecordBackdrop(backdrop)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .scrollEndHaptic()
                            .overScrollVertical()
                            .appTopBarNestedScroll(topBar),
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
                overlayContent()
            }
        }
    }
}

/**
 * COUI-Kit 页面模板。
 *
 * 视觉骨架用 Kit 的 [KitScaffold] + [KitTopAppBar]（底色取 Kit 的
 * `CouiTheme.colorScheme.background`）；外层再套一层透明、无栏位的 suqi8
 * `Scaffold`，只用来提供每页独立的弹层状态列表、`OverlayDialog` 宿主与全局提示宿主
 * （Kit 17.0.2-alpha2 的 `Scaffold` 没有 `snackbarHost` / `popupHost` 插槽）。
 * 同时保留 [CouiBackdropHost] 与材质模糊 provider，页面里仍在使用的 suqi8 图标按钮、
 * 底栏按钮与浮层才能继续拿到 `LocalCouiBackdrop` / `LocalPopupMaterialBlur`。
 */
@Composable
private fun CouiKitScreenTemplate(
    title: String,
    topBar: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {},
            bottomBar = {},
            snackbarHost = {
                if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
                    GlobalMessageHost()
                }
            },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            KitScaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    // Kit 顶栏通过自己的 LocalCouiContentColor 下发标题/图标色；Material3 的
                    // Text/Icon 只读 LocalContentColor，必须把 Kit 的内容色桥接过来，否则深色
                    // 模式下标题和返回键会沿用默认黑色，在深色底上不可见。
                    CompositionLocalProvider(LocalContentColor provides KitCouiTheme.colorScheme.onSurface) {
                        KitTopAppBar(
                            title = {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            navigationIcon = {
                                if (onBack != null) {
                                    IconButton(onClick = onBack) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = null,
                                        )
                                    }
                                }
                            },
                            actions = actions,
                        )
                    }
                },
                bottomBar = {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        bottomBar()
                    }
                },
                containerColor = KitCouiTheme.colorScheme.background,
            ) { paddingValues ->
                CouiKitContent(
                    paddingValues = paddingValues,
                    extraBottomPadding = extraBottomPadding,
                    topBar = topBar,
                    backdrop = backdrop,
                    content = content,
                    overlayContent = overlayContent,
                )
            }
        }
    }
}

/**
 * COUI-Kit 普通页面的内容区：与 suqi8 版共用 [PageContentPadding] 口径，
 * 滚动内容依旧通过 [LocalCouiPageContentPadding] 消费顶栏/底栏安全区。
 */
@Composable
private fun CouiKitContent(
    paddingValues: PaddingValues,
    extraBottomPadding: Dp,
    topBar: AppTopBarState,
    backdrop: LayerBackdrop?,
    content: @Composable () -> Unit,
    overlayContent: @Composable () -> Unit = {},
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
    val materialBlurProvider = rememberCouiMaterialBlurProvider(backdrop)
    CompositionLocalProvider(
        LocalPopupMaterialBlur provides materialBlurProvider,
        LocalPanelMaterialBlur provides materialBlurProvider,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .couiRecordBackdrop(backdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .appTopBarNestedScroll(topBar)
            ) {
                CompositionLocalProvider(LocalCouiPageContentPadding provides contentPadding) {
                    content()
                }
            }
            overlayContent()
        }
    }
}

/**
 * COUI-Kit 长列表页面模板：保留 `LazyListScope` 内容 lambda、滚动条与底部留白。
 */
@Composable
private fun CouiKitLazyScreenTemplate(
    title: String,
    topBar: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {},
            bottomBar = {},
            snackbarHost = {
                if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
                    GlobalMessageHost()
                }
            },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            KitScaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    CompositionLocalProvider(LocalContentColor provides KitCouiTheme.colorScheme.onSurface) {
                        KitTopAppBar(
                            title = {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            navigationIcon = {
                                if (onBack != null) {
                                    IconButton(onClick = onBack) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = null,
                                        )
                                    }
                                }
                            },
                            actions = actions,
                        )
                    }
                },
                bottomBar = {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        bottomBar()
                    }
                },
                containerColor = KitCouiTheme.colorScheme.background,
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
                val materialBlurProvider = rememberCouiMaterialBlurProvider(backdrop)
                CompositionLocalProvider(
                    LocalPopupMaterialBlur provides materialBlurProvider,
                    LocalPanelMaterialBlur provides materialBlurProvider,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .couiRecordBackdrop(backdrop)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .scrollEndHaptic()
                                .overScrollVertical()
                                .appTopBarNestedScroll(topBar),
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
                    overlayContent()
                }
            }
        }
    }
}
