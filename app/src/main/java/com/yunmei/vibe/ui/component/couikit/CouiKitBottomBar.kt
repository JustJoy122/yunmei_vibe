// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.component.couikit

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination
import com.yunmei.vibe.ui.component.coui.CouiBottomBar
import com.yunmei.vibe.ui.component.coui.couiIcon
import com.yunmei.vibe.ui.component.coui.couiSelectedIcon

/**
 * COUI-Kit 底栏。
 *
 * API 34+ 走 Kit 的 [NavigationBar]：图标、选中态与「凝光」材质由 Kit 负责，backdrop 来自外层
 * COUI-Kit `Scaffold` 独立栏位提供的 `LocalCouiBackdrop`（调用方必须用 Kit Scaffold 包裹，
 * 这里不显式传 backdrop）。条目顺序与 [BottomBarDestination.entries] 一致，页面状态仍由
 * [LocalMainPagerState] 持有。
 *
 * API < 34 时 Kit 的 NavigationBar（依赖 API 34 的图形能力）不可用，退回 suqi8 版
 * [CouiBottomBar]（`FloatingNavigationBar`）作为 fallback，选中态与点击语义保持同一份状态。
 */
@SuppressLint("NewApi")
@Composable
fun CouiKitBottomBar(modifier: Modifier = Modifier) {
    if (Build.VERSION.SDK_INT >= 34) {
        val mainState = LocalMainPagerState.current
        val items = BottomBarDestination.entries.map { destination ->
            CouiNavigationItem(
                title = stringResource(destination.label),
                icon = destination.couiIcon,
                selectedIcon = destination.couiSelectedIcon,
            )
        }
        NavigationBar(
            modifier = modifier,
            items = items,
            selectedIndex = mainState.selectedPage,
            onSelection = { index -> mainState.animateToPage(index) },
        )
    } else {
        CouiBottomBar(modifier = modifier)
    }
}
