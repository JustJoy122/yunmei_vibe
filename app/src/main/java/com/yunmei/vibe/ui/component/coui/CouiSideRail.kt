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
import io.github.suqi8.coui.kmp.basic.NavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailItem

/**
 * COUI 原生侧边导航栏（横屏 / 平板）。
 *
 * 与 [CouiBottomBar] 同源：选中态、图标着色、按压蒙版与菜单垂直居中都交给 COUI 的
 * `NavigationRail`，不再借 Miuix 的 `NavigationRail`——两者的最小宽度、分割线位置与
 * 选中蒙版形状都不一样，横屏下混用会立刻看出不是同一套设计语言。
 */
@Composable
fun CouiSideRail(modifier: Modifier = Modifier) {
    val mainState = LocalMainPagerState.current

    NavigationRail(
        modifier = modifier.semantics { testTagsAsResourceId = true },
        defaultWindowInsetsPadding = true,
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            NavigationRailItem(
                selected = selected,
                onClick = { mainState.animateToPage(index) },
                icon = if (selected) destination.selectedIcon else destination.unselectedIcon,
                label = stringResource(destination.label),
                modifier = Modifier.testTag(destination.testTag),
            )
        }
    }
}
