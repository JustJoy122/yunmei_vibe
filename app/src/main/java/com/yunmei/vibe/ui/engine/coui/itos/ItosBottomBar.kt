// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar as CouiNavigationBar
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination

/**
 * Itos 引擎的主底栏（参考 KernelSU-ItosEO `bottombar/BottomBarCoui.kt`）。
 *
 * - API 34+ 且渲染器可用：Kit `NavigationBar`（胶囊材质 + 选中/未选中成对图标），
 *   材质采样宿主传入的正文 backdrop。
 * - 其余情况（API 31–33 或渲染器初始化失败）：参考文件同款回退——Kit 配色的胶囊 Row
 *   （`CouiCapsuleShape` + `colors.card` + `couiButtonFeedback` + `selectable` +
 *   `CouiTheme.typography.label`），**不再使用 M3 `NavigationBar`**。
 *
 * 两条路径共用同一套颜色角色（全部取自 [ItosTheme] 的 `colorScheme`，不落 Kit 默认的
 * 固定白/黑）：选中图标与文字 `onSurface`、未选中 `onSurfaceVariant`、选中胶囊为叠在卡片上的
 * 中性半透明层（见 [CouiNavigationCapsule] 与回退项里的说明）。
 */
@Composable
fun ItosBottomBar(
    modifier: Modifier = Modifier,
    backdrop: CouiBackdrop? = null,
) {
    val mainState = LocalMainPagerState.current
    if (Build.VERSION.SDK_INT >= 34 && backdrop != null) {
        val renderer = remember {
            // Kit NavigationBar 内部走三主体 couiFloatingSurfaces，需要默认三槽渲染器；
            // standalone 只适用于单主体组件（如 TopAppBarButton）。
            runCatching { CouiFloatingRenderer() }.getOrElse { error ->
                Log.w("ItosBottomBar", "Unable to initialize the COUI navigation renderer", error)
                null
            }
        }
        if (renderer != null) {
            CouiNavigationCapsule(
                modifier = modifier,
                backdrop = backdrop,
                renderer = renderer,
                selectedIndex = mainState.selectedPage,
                onSelection = { mainState.animateToPage(it) },
            )
            return
        }
    }
    ItosBottomNavigationFallback(modifier = modifier)
}

@RequiresApi(34)
@Composable
private fun CouiNavigationCapsule(
    modifier: Modifier,
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
    selectedIndex: Int,
    onSelection: (Int) -> Unit,
) {
    val mainState = LocalMainPagerState.current
    val colors = ItosTheme.colorScheme
    val items = BottomBarDestination.entries.map { destination ->
        CouiNavigationItem(
            title = stringResource(destination.label),
            icon = bottomBarIcon(destination, selected = false),
            selectedIcon = bottomBarIcon(destination, selected = true),
        )
    }
    CouiNavigationBar(
        modifier = modifier,
        backdrop = backdrop,
        renderer = renderer,
        items = items,
        selectedIndex = selectedIndex,
        showLabels = true,
        // Kit 的默认选中/未选中色是固定白/黑（随深浅模式取 230/255、184/255 透明度），不随
        // 种子色走；这里显式传主题角色，与 API31–33 回退路径同一口径（参考 EO BottomBarCoui.kt
        // `withCouiColors()`：selected = onSurface、unselected = onSurface 降透明度）。
        selectedColor = colors.onSurface,
        unselectedColor = colors.onSurfaceVariant,
        // 选中胶囊：Kit 默认不画；打开后由 Kit 画中性半透明胶囊（内部 drawNavigationMask：
        // 深色白 15% / 浅色黑 8%，见 CouiStateFeedback.kt:85），回退路径用同一组透明度对齐。
        showSelectionIndicator = true,
        // 参考 BottomBarCoui.kt:261-275：把 pager 交给 Kit，拖动胶囊时与页面联动预览。
        pagerState = mainState.pagerState,
        onSelection = onSelection,
    )
}

/**
 * 底栏图标统一走 [ItosIcons]（见 handoff/itos-round2/icon-map.md N1–N3），
 * 不直接使用 Miuix 的 `BottomBarDestination.selectedIcon/unselectedIcon`。
 */
@Composable
private fun bottomBarIcon(destination: BottomBarDestination, selected: Boolean): ImageVector =
    when (destination) {
        // 复用 ItosEO 的 manager_coui_home(_outline) 矢量资源：选中实心、未选线性
        // （参考 BottomBarCoui.kt:110-113 的成对图标）。
        BottomBarDestination.Home -> if (selected) ItosIcons.Home else ItosIcons.HomeOutline
        // ItosEO 没有门锁 tab；字形与 suqi8 底栏一致用单态 Lock，选中只靠胶囊底与官方
        // 选中着色表达，不再用语义不符的 SquareLock（那是隐私应用锁图标）。本地 COUI 图标集
        // （Kit Filled / suqi8 extended）没有线框版 Lock，故不成对。
        BottomBarDestination.Locks -> ItosIcons.Lock
        // N3：未选 Outlined.Setting，选中 Filled.Setting。
        BottomBarDestination.Settings -> if (selected) ItosIcons.SettingsFill else ItosIcons.Settings
    }

/**
 * 参考 BottomBarCoui.kt:184-235 的 API<34 回退：不依赖 Kit 的 34 级材质管线，
 * 用公开的 Capsule 形状、方案色与按钮反馈自绘胶囊底栏。
 */
@Composable
private fun ItosBottomNavigationFallback(modifier: Modifier = Modifier) {
    val colors = ItosTheme.colorScheme
    val dark = ItosTheme.isDark
    val mainState = LocalMainPagerState.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.systemBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(CouiCapsuleShape)
            .background(colors.card)
            .selectableGroup()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            val source = remember { MutableInteractionSource() }
            val foreground = if (selected) colors.onSurface else colors.onSurfaceVariant
            // 选中胶囊：与 API34+ Kit NavigationBar 的选中指示（showSelectionIndicator）对齐。
            // Kit 的 drawNavigationMask（CouiStateFeedback.kt:85）固定画 深色白 15% / 浅色黑 8%
            // 的中性胶囊且不暴露颜色参数，这里用同一组透明度叠 onSurface（深色为浅色、浅色为
            // 深色），让两条路径的选中态一致。
            val indicator = if (selected) {
                colors.onSurface.copy(alpha = if (dark) 0.15f else 0.08f)
            } else {
                Color.Transparent
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CouiCapsuleShape)
                    .background(indicator)
                    .couiButtonFeedback(dark, source)
                    .selectable(selected, source, null, role = Role.Tab, onClick = { mainState.animateToPage(index) })
                    .testTag(destination.testTag),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItosIcon(
                    imageVector = bottomBarIcon(destination, selected),
                    contentDescription = null,
                    tint = foreground,
                )
                ItosText(
                    text = stringResource(destination.label),
                    style = CouiTheme.typography.label,
                    color = foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
