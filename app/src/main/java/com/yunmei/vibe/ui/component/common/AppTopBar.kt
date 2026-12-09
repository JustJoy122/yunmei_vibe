/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 直接使用该模式原生的顶栏与滚动行为，不做折叠/模糊等效果的抹平。
 */

package com.yunmei.vibe.ui.component.common

import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import com.yunmei.vibe.ui.component.coui.LocalCouiBackdrop
import io.github.suqi8.coui.kmp.basic.TopAppBar as CouiTopAppBar
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.IconButton as CouiIconButton
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.TopAppBarDefaults as CouiTopAppBarDefaults
import androidx.compose.ui.unit.dp

/**
 * 顶栏滚动行为的持有者。
 *
 * 顶栏必须与页面内容共用同一个滚动行为（折叠、模糊都建立在它之上），
 * 而两种模式的类型完全不同（Material 的 [TopAppBarScrollBehavior] 与
 * miuix 的 `ScrollBehavior`），所以这里用一个密封接口把「状态」提升出去，
 * 由调用方在 `Scaffold` 外 `rememberAppTopBarState()` 一次，再分别交给
 * [AppTopBar] 与 [appTopBarNestedScroll]。
 */
sealed interface AppTopBarState {
    class Material(val scrollBehavior: TopAppBarScrollBehavior) : AppTopBarState
    class Miuix(val scrollBehavior: top.yukonga.miuix.kmp.basic.ScrollBehavior) : AppTopBarState

    /**
     * COUI 分支不持有滚动行为：COUI 的 `TopAppBar` 折叠依赖它自己的
     * `ScrollBehavior`（`coui-ui` 目前没有对外暴露 remember 工厂），
     * 因此这里先使用不折叠的 `SmallTopAppBar`。
     */
    class Coui(
        val scrollBehavior: io.github.suqi8.coui.kmp.basic.ScrollBehavior,
        /** COUI 17 设置首页的大标题样式：116dp 高、40sp 标题、24dp 侧边距。18dp 底边距。 */
        val settingsHome: Boolean = false,
    ) : AppTopBarState
}

/** 按当前界面模式创建对应的顶栏状态。 */
@Composable
fun rememberAppTopBarState(settingsHome: Boolean = false): AppTopBarState {
    return when (LocalUiMode.current) {
        UiMode.Material -> AppTopBarState.Material(
            TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
        )

        UiMode.Coui -> AppTopBarState.Coui(COUIScrollBehavior(), settingsHome = settingsHome)

        else -> AppTopBarState.Miuix(MiuixScrollBehavior())
    }
}

/**
 * 通用顶栏。
 *
 * - Material：`LargeFlexibleTopAppBar`（可折叠大标题 + `exitUntilCollapsed`），
 *   容器色取 `surfaceContainer` 与页面底色一致。
 * - Miuix：miuix 的 `TopAppBar` + `MiuixScrollBehavior`（顶栏模糊由外层的
 *   `BlurredBar` 负责，本组件不参与）。
 *
 * `actions` 在两种模式下都是 `RowScope` 内的内容，可以放图标按钮；
 * 返回键在 `onBack == null` 时不渲染。
 */
@Composable
fun AppTopBar(
    title: String,
    state: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    barColor: Color? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    when (state) {
        is AppTopBarState.Material -> LargeFlexibleTopAppBar(
            modifier = modifier,
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                }
            },
            title = { Text(title) },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
            windowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
            ),
            scrollBehavior = state.scrollBehavior,
        )

        is AppTopBarState.Coui -> {
            // 顶栏的模糊**只由 glow 绘制**（官方 AppPageTopBar：`TopAppBar(color = barColor, glow = glow)`）。
            // 以前这里额外挂了 `couiPopupBlur()`，等于在同一个矩形上画两遍材质：
            // 一遍是错位的采样（出现蓝色色块与图形残影），一遍是 glow，两层叠加就是真机上那圈脏色。
            val backdrop = LocalCouiBackdrop.current
            CouiTopAppBar(
                modifier = modifier,
                title = title,
                largeTitle = title,
                // 顶栏始终是不透明的页面底色。
                // 官方的透明底 + glow 之所以成立，是因为它的内容区**从屏幕顶端开始**、卡片会滚到
                // 顶栏下面；我们的页面模板把内容整体让到顶栏下方（内容不穿状态栏，见任务 3 的要求），
                // 于是 glow 那条 24dp 的溢出带（TopAppBar.kt:1985 `GlowExtraHeight = 24.dp`）
                // 没有内容可采样，只会把颜色糊到第一张卡片顶上——真机截图里那道紫灰色阴影就是它。
                color = barColor ?: COUITheme.colorScheme.backgroundWithCard,
                showDivider = false,
                // COUI 17 设置首页的大标题尺寸（官方 AppPage.kt:370-376）。
                expandedHeight = if (state.settingsHome) 116.dp else CouiTopAppBarDefaults.ExpandedHeight,
                largeTitleFontSize = if (state.settingsHome) 40.sp else CouiTopAppBarDefaults.largeTitleFontSize(),
                titlePadding = if (state.settingsHome) 24.dp else Dp.Unspecified,
                largeTitleBottomMargin = if (state.settingsHome) 18.dp else Dp.Unspecified,
                // 凝光层本轮关闭：见上面的注释——内容不让到顶栏下方时，glow 的 24dp 溢出带
                // 会直接压在卡片上，形成色块阴影。等页面模板支持「内容穿顶栏」再开。
                glow = null,
                scrollBehavior = state.scrollBehavior,
            navigationIcon = {
                if (onBack != null) {
                    CouiIconButton(onClick = onBack) {
                        CouiIcon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                        )
                    }
                }
            },
                actions = actions,
            )
        }

        is AppTopBarState.Miuix -> MiuixTopAppBar(
            modifier = modifier,
            color = barColor ?: colorScheme.surface,
            title = title,
            navigationIcon = {
                if (onBack != null) {
                    MiuixIconButton(onClick = onBack) {
                        val layoutDirection = LocalLayoutDirection.current
                        MiuixIcon(
                            modifier = Modifier.graphicsLayer {
                                if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                            },
                            imageVector = MiuixIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.onBackground,
                        )
                    }
                }
            },
            actions = actions,
            scrollBehavior = state.scrollBehavior,
        )
    }
}

/**
 * 把顶栏滚动行为接到内容列表上。
 *
 * Material 侧必须显式 `nestedScroll`，否则大标题不会折叠；
 * Miuix 侧由 `TopAppBar` 自己消费 `ScrollBehavior`，这里不加任何修饰。
 */
@Composable
fun Modifier.appTopBarNestedScroll(state: AppTopBarState): Modifier {
    return when (state) {
        is AppTopBarState.Material -> this.nestedScroll(state.scrollBehavior.nestedScrollConnection)
        is AppTopBarState.Miuix -> this.nestedScroll(state.scrollBehavior.nestedScrollConnection)

        // COUI 使用不折叠的 SmallTopAppBar，内容不需要接嵌套滚动。
        is AppTopBarState.Coui -> this.nestedScroll(state.scrollBehavior.nestedScrollConnection)
    }
}
