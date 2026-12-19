// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.component.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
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
 * COUI 底栏图标（三枚统一为线框风格）。
 *
 * 官方的 `FloatingNavigationBarItem` 不画选中指示器、也没有选中/未选中两套图标：
 * 选中只是把图标与文字换成 `selectedColor`（见 coui FloatingNavigationBar.kt:131/733）。
 * 因此这里不能再沿用 Miuix 那套 `selectedIcon`/`unselectedIcon` 的 Material 图标，
 * 否则会同时出现「Material 实心/线框切换」和额外的视觉块。
 *
 * COUI 2.1.0 图标库里 `Lock`、`Settings` 是线框，`Home` 却是唯一的实心剪影
 * （ColorOS `ic_location_resident`，`Home.kt` 的单个 EvenOdd 填充路径）。库中没有
 * 线框版 `Home`，因此这里用官方 `Home` 的**同一份路径数据**改成描边渲染（几何未改），
 * 线宽 1.2 按 Lock 的 1.4 / 24 视口换算到 Home 的 20.3 视口，使三枚图标观感一致。
 */
internal val BottomBarDestination.couiIcon: ImageVector
    get() = when (this) {
        BottomBarDestination.Home -> CouiLineHome
        BottomBarDestination.Locks -> COUIIcons.Lock
        BottomBarDestination.Settings -> COUIIcons.Settings
    }

/** 官方 `COUIIcons.Home` 路径的线框渲染（几何与官方一致，仅把 fill 改成 stroke）。 */
internal val CouiLineHome: ImageVector by lazy {
    ImageVector.Builder(
        name = "HomeLine",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 20.3f,
        viewportHeight = 20.3f,
    ).apply {
        group(translationX = -3.85f, translationY = -3.71f) {
            group(clipPathData = addPathNodes("M5,5h18v18h-18z")) {
                addPath(
                    pathData = addPathNodes(
                        "M14.328,6.315C14.136,6.162 13.863,6.162 13.672,6.315" +
                            "L6.172,12.315C5.998,12.455 5.93,12.689 6.004,12.899" +
                            "C6.078,13.109 6.277,13.25 6.5,13.25H8V20" +
                            "C8,20.829 8.672,21.5 9.5,21.5H12.48" +
                            "C12.487,21.5 12.493,21.5 12.5,21.5H15.5" +
                            "C15.507,21.5 15.513,21.5 15.52,21.5H18.5" +
                            "C19.703,21.5 20,20.829 20,20V13.25H21.5" +
                            "C21.723,13.25 21.921,13.109 21.995,12.899" +
                            "C22.069,12.689 22.002,12.455 21.828,12.315L14.328,6.315Z" +
                            "M15.5,20.45L15.5,16.1C15.5,15.893 15.333,15.725 15.126,15.725" +
                            "H12.874C12.667,15.725 12.5,15.893 12.5,16.1" +
                            "L12.5,20.45H15.5C15.5,20.45 15.5,20.45 15.5,20.45Z",
                    ),
                    pathFillType = PathFillType.EvenOdd,
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.2f,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineCap = StrokeCap.Round,
                )
            }
        }
    }.build()
}
