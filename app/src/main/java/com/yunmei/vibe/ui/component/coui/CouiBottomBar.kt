// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.component.coui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem

/**
 * COUI 原生底栏。
 *
 * 用官方 `FloatingNavigationBar` 的浮动形态，选中态、图标尺寸、胶囊背景与按下反馈
 * 全部交给 COUI，不再借 Miuix 的 `FloatingBottomBar`——两者的圆角半径、内边距与
 * 选中指示器形状都不一样，混用会让底栏在 COUI 主题下看起来「不像 COUI」。
 *
 * 这里**不接材质模糊**：miuix 与 COUI 的 `LayerBackdrop` 是两个不同的类型，主页外壳
 * 只录制了 miuix 那份；`materialEffect` 因此关闭，栏底色走 COUI 自己的浮动栏颜色，
 * 与页面底色属于同一套色阶，不会出现深浅差。
 */
@Composable
fun CouiBottomBar(modifier: Modifier = Modifier) {
    val mainState = LocalMainPagerState.current

    FloatingNavigationBar(
        modifier = modifier.semantics { testTagsAsResourceId = true },
        materialEffect = false,
        defaultWindowInsetsPadding = true,
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            FloatingNavigationBarItem(
                selected = selected,
                onClick = { mainState.animateToPage(index) },
                icon = if (selected) destination.selectedIcon else destination.unselectedIcon,
                label = stringResource(destination.label),
                modifier = Modifier.testTag(destination.testTag),
            )
        }
    }
}
