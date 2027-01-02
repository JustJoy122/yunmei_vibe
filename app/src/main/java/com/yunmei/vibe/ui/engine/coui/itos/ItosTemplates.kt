/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 Itos（COUI-Kit）引擎的页面骨架。
 * 结构与 KernelSU-ItosEO 的 ManagerPageScaffold / ExpressiveScaffold / ManagerTopAppBar 对齐：
 * M3 Scaffold 只做布局容器，顶栏用 Kit LargeTopAppBar（ExitUntilCollapsed 大标题 + 材质），
 * 顶栏材质采样页面正文 backdrop；底部栏由模板包 navigationBarsPadding 并铺不透明底色。
 */

package com.yunmei.vibe.ui.engine.coui.itos

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.LocalCouiContourGlowEnabled
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.scroll.rememberCouiOverscrollEffect
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.CouiTopAppBarButtonDefaults
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import com.itos.coui.topappbar.CouiToolbarStyle
import com.itos.coui.topappbar.LargeTopAppBar as CouiLargeTopAppBar
import com.itos.coui.topappbar.TopAppBarButton as CouiTopAppBarButton
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.message.LocalGlobalMessageHostProvided

/** 页面内容通过 `Modifier.padding(LocalItosPageContentPadding.current)` 取到的内边距。 */
val LocalItosPageContentPadding = staticCompositionLocalOf { PaddingValues(0.dp) }

/** 页面滚动内容末尾的收尾留白（参考 ManagerScroll：列表底部多留一段，避免被底栏/导航条压住）。 */
val ContentBottomTailGap = 12.dp

/** 参考 ManagerTopAppBar.kt: LargeTopBarContentSpacing（大标题模糊区向下延伸 8dp，正文额外让出）。 */
val TopBarGap = 8.dp

/**
 * 普通页面骨架。
 *
 * @param bottomBar 底部操作区；模板负责铺页面底色与 navigationBarsPadding，
 *   并把它接进页面正文的 backdrop（顶栏/底栏里的图标按钮都能采样到正文材质）。
 * @param overlayContent 页面内浮层（如加载遮罩）；popup/dialog 窗口不在此处。
 * @param messageHostEnabled 为 false 时本页不挂消息宿主（由全局宿主或其它页承担）。
 *   为 true 时宿主挂在 Scaffold 的 `snackbarHost` 槽（参考 ExpressiveScaffold 的接法）：
 *   有底栏时 M3 把消息摆在底栏之上；无底栏时 `contentWindowInsets` 不含底部，
 *   这里补 `navigationBarsPadding()` 避免消息落进手势导航条区域。
 */
@Composable
fun ItosScreenTemplate(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    ItosPageScaffold(
        title = title,
        modifier = modifier,
        onBack = onBack,
        actions = actions,
        bottomBar = bottomBar,
        extraBottomPadding = extraBottomPadding,
        overlayContent = overlayContent,
        messageHostEnabled = messageHostEnabled,
    ) { _, bodyModifier ->
        Column(modifier = bodyModifier, content = content)
    }
}

/** 懒加载列表页骨架；滚动与顶栏折叠由 `bodyModifier` 上的 nestedScroll 驱动。 */
@Composable
fun ItosLazyScreenTemplate(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    extraBottomPadding: Dp = 0.dp,
    overlayContent: @Composable () -> Unit = {},
    messageHostEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    ItosPageScaffold(
        title = title,
        modifier = modifier,
        onBack = onBack,
        actions = actions,
        bottomBar = bottomBar,
        extraBottomPadding = extraBottomPadding,
        overlayContent = overlayContent,
        messageHostEnabled = messageHostEnabled,
    ) { contentPadding, bodyModifier ->
        LazyColumn(
            modifier = bodyModifier,
            state = rememberLazyListState(),
            contentPadding = contentPadding,
            overscrollEffect = rememberCouiOverscrollEffect(),
            content = content,
        )
    }
}

/**
 * 参考 ExpressiveScaffold：M3 Scaffold 提供布局与 insets；页面正文自身录进一个 backdrop 图层，
 * 顶栏采样该图层（排除顶栏自身，避免自采样）；`contentPadding` 随顶栏折叠位移实时收缩。
 */
@Composable
private fun ItosPageScaffold(
    title: String,
    modifier: Modifier,
    onBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    bottomBar: (@Composable () -> Unit)?,
    extraBottomPadding: Dp,
    overlayContent: @Composable () -> Unit,
    messageHostEnabled: Boolean,
    content: @Composable (PaddingValues, Modifier) -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val density = LocalDensity.current
    val scrollBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val bodyBackdrop = rememberCouiBackdrop(diagnosticName = "itos-page-body")
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = scheme.backgroundWithCard,
        contentWindowInsets = insets,
        topBar = {
            ProvideCouiBackdrop(bodyBackdrop) {
                ItosLargeTopAppBar(
                    title = title,
                    onBack = onBack,
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    backdrop = bodyBackdrop,
                    insets = insets,
                )
            }
        },
        snackbarHost = {
            if (messageHostEnabled && !LocalGlobalMessageHostProvided.current) {
                ItosMessageHost(
                    modifier = if (bottomBar == null) Modifier.navigationBarsPadding() else Modifier
                )
            }
        },
        bottomBar = {
            if (bottomBar != null) {
                ProvideCouiBackdrop(bodyBackdrop) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(scheme.backgroundWithCard)
                            .navigationBarsPadding()
                    ) {
                        bottomBar()
                    }
                }
            }
        },
    ) { innerPadding ->
        val contentPadding = rememberItosPageContentPadding(innerPadding, extraBottomPadding, scrollBehavior, density)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .couiBackdrop(bodyBackdrop)
                .background(scheme.backgroundWithCard)
                .consumeWindowInsets(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            ProvideCouiBackdrop(bodyBackdrop) {
                CompositionLocalProvider(LocalItosPageContentPadding provides contentPadding) {
                    content(contentPadding, Modifier.fillMaxSize())
                }
            }
            ProvideCouiBackdrop(bodyBackdrop) { overlayContent() }
        }
    }
}

@Composable
private fun ItosLargeTopAppBar(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    scrollBehavior: CouiTopAppBarScrollBehavior,
    backdrop: CouiBackdrop,
    insets: WindowInsets,
) {
    // 与参考 ManagerTopAppBar / LocalManagerCouiToolbar 一致：只有真正位于顶栏里的
    // 图标按钮才走 Kit TopAppBarButton（API 34+ 材质），正文里的同名按钮回退为自绘圆形反馈。
    CompositionLocalProvider(LocalItosTopBar provides true) {
        CouiLargeTopAppBar(
            title = { ItosTopBarTitle(title) },
            navigationIcon = {
                if (onBack != null) {
                    ItosTopBarBackButton(onClick = onBack)
                }
            },
            actions = actions,
            scrollBehavior = scrollBehavior,
            dark = ItosTheme.isDark,
            windowInsets = insets,
            backdrop = backdrop,
        )
    }
}

/**
 * 标题槽直接用 Material3 `Text`（参考 ItosEO ManagerPageScaffold 的 `title = { Text(title) }`）。
 * 二轮接入 `coui-material3` 并在应用启动时 `Coui.initialize(defaultStyle = CouiMaterial3Style())`，
 * Kit 顶栏的展开 40sp / 收起 18sp 字阶与内容色会经官方适配层写入 Material 文本局部量，
 * 不再需要自造的 BasicText 桥接。
 */
@Composable
private fun ItosTopBarTitle(title: String) {
    Text(
        text = title,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * 顶栏返回键，逐项对齐 KernelSU-ItosEO `TopBarBackButton.kt`：
 * 22dp 的自绘 `coui_back_filled` 箭头；API 34+ 用 Kit TopAppBarButton 的材质/轮廓光/阴影，
 * 不可用时回退为 48dp 触控区 + 40dp 圆形 `container` 反馈底。
 * 回退态图标色对齐参考 `TopBarBackButton.kt:82-85`：启用 `onSurface`，禁用走语义
 * `disabledButton`（onSurface 38%，与参考同值）。
 */
@Composable
private fun ItosTopBarBackButton(onClick: () -> Unit, enabled: Boolean = true) {
    val dark = CouiTheme.isDark
    val density = LocalDensity.current.density
    val contour = LocalCouiContourGlowEnabled.current
    val tint = CouiTheme.materialTintFor(dark)
    val style = CouiTopAppBarButtonDefaults.style(dark).copy(
        material = { CouiTopAppBarButtonDefaults.systemMaterial(dark, it).copy(themeTint = tint) },
        shadow = { CouiTopAppBarButtonDefaults.shadow(dark, it, density, contour, alphaScale = 1f) },
    )
    val renderer = remember {
        if (Build.VERSION.SDK_INT >= 34) {
            runCatching { CouiFloatingRenderer.standalone() }.getOrNull()
        } else {
            null
        }
    }
    if (renderer != null) {
        CouiTopAppBarButton(
            onClick = onClick,
            enabled = enabled,
            renderer = renderer,
            style = style,
        ) {
            Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_itos_back),
                    contentDescription = null,
                )
            }
        }
        return
    }
    val interaction = remember { MutableInteractionSource() }
    val scheme = ItosTheme.colorScheme
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(scheme.container)
                .couiButtonFeedback(dark = dark, interactionSource = interaction, enabled = enabled),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    scheme.onSurface
                } else {
                    scheme.disabledButton
                },
            ) {
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_itos_back),
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

/**
 * 参考 ManagerTopAppBar.kt 的 `ManagerTopBarScrollBehavior.contentPadding`：
 * `CouiCollapsingAppBarState.contentPadding` 会按 `contentTranslationY` 收缩顶部内边距，
 * 这里再叠加 `LargeTopBarContentSpacing`（8dp）作为正文与顶栏的间距。
 */
@Composable
private fun rememberItosPageContentPadding(
    inner: PaddingValues,
    extraBottomPadding: Dp,
    scrollBehavior: CouiTopAppBarScrollBehavior,
    density: Density,
): PaddingValues {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val adjusted = scrollBehavior.state.contentPadding(inner, density)
    val top = adjusted.calculateTopPadding() + TopBarGap
    val bottom = maxOf(adjusted.calculateBottomPadding(), navigationBarBottom) +
        ContentBottomTailGap + extraBottomPadding
    return remember(adjusted, top, bottom) {
        ItosPageContentPadding(adjusted, top, bottom)
    }
}

private class ItosPageContentPadding(
    private val inner: PaddingValues,
    private val top: Dp,
    private val bottom: Dp,
) : PaddingValues {
    override fun calculateTopPadding(): Dp = top

    override fun calculateBottomPadding(): Dp = bottom

    override fun calculateLeftPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection): Dp =
        inner.calculateLeftPadding(layoutDirection)

    override fun calculateRightPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection): Dp =
        inner.calculateRightPadding(layoutDirection)
}
