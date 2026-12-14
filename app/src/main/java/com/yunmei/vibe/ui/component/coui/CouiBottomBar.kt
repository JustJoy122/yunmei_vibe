// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.component.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Home
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop

/**
 * COUI 原生底栏。
 *
 * 用官方 `FloatingNavigationBar` 的浮动形态，选中态、图标尺寸、胶囊背景与按下反馈
 * 全部交给 COUI，不再借 Miuix 的 `FloatingBottomBar`——两者的圆角半径、内边距与
 * 选中指示器形状都不一样，混用会让底栏在 COUI 主题下看起来「不像 COUI」。
 *
 * 「凝光」与背景模糊都由 COUI 的材质通道给出：外壳用 coui-blur 录制一份**不含底栏**的
 * 页面层（[LayerBackdrop]），这里再把它桥接成 `MaterialBackdropProvider` 交给
 * `FloatingNavigationBar` 的 `materialEffect`。拿不到录制层时退回不透明胶囊色，
 * 与 COUI 自己在无运行时着色器时的降级一致。
 *
 * @param backdrop 外壳录制的页面层；null 表示当前设备/主题拿不到模糊
 */
@Composable
fun CouiBottomBar(
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = null,
) {
    val mainState = LocalMainPagerState.current
    val materialBackdrop = rememberCouiMaterialBackdropProvider(backdrop)

    CompositionLocalProvider(LocalMaterialBackdrop provides materialBackdrop) {
        FloatingNavigationBar(
            modifier = modifier.semantics { testTagsAsResourceId = true },
            materialEffect = materialBackdrop != null,
            defaultWindowInsetsPadding = true,
        ) {
            BottomBarDestination.entries.forEachIndexed { index, destination ->
                val selected = mainState.selectedPage == index
                FloatingNavigationBarItem(
                    selected = selected,
                    onClick = { mainState.animateToPage(index) },
                    icon = destination.couiIcon,
                    label = stringResource(destination.label),
                    modifier = Modifier.testTag(destination.testTag),
                )
            }
        }
    }
}

/**
 * COUI 底栏图标。
 *
 * 官方的 `FloatingNavigationBarItem` 不画选中指示器、也没有选中/未选中两套图标：
 * 选中只是把图标与文字换成 `selectedColor`（见 coui FloatingNavigationBar.kt:131/733）。
 * 因此这里不能再沿用 Miuix 那套 `selectedIcon`/`unselectedIcon` 的 Material 图标，
 * 否则会同时出现「Material 实心/线框切换」和额外的视觉块。
 */
private val BottomBarDestination.couiIcon: ImageVector
    get() = when (this) {
        BottomBarDestination.Home -> COUIIcons.Home
        BottomBarDestination.Locks -> COUIIcons.Lock
        BottomBarDestination.Settings -> COUIIcons.Settings
    }
