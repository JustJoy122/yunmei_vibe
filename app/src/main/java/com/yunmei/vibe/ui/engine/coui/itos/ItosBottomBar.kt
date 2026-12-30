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
        // N2：未选 Filled.Lock，选中 SquareLock（ItosIcons.LockSelected，由 core 补入）。
        BottomBarDestination.Locks -> if (selected) ItosIcons.LockSelected else ItosIcons.Lock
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CouiCapsuleShape)
                    .background(if (selected) colors.onSurface.copy(alpha = 0.10f) else Color.Transparent)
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
