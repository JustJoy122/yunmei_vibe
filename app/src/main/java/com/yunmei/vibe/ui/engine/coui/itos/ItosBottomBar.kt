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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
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
            runCatching { CouiFloatingRenderer.standalone() }.getOrElse { error ->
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
    val items = BottomBarDestination.entries.map { destination ->
        CouiNavigationItem(
            title = stringResource(destination.label),
            icon = destination.unselectedIcon,
            selectedIcon = destination.selectedIcon,
        )
    }
    CouiNavigationBar(
        modifier = modifier,
        backdrop = backdrop,
        renderer = renderer,
        items = items,
        selectedIndex = selectedIndex,
        showLabels = true,
        onSelection = onSelection,
    )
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
                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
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

/**
 * 底栏图标成对映射（选中/未选中）。ItosEO 的官方 `CouiIcons` 位于独立制品
 * `com.github.itoseo.coui-kit:coui-icons`，云莓当前只依赖 Kit 主制品（`libs.coui.icons`
 * 是 suqi8 的 `io.github.suqi8.coui.kmp:coui-icons`，没有 `CouiIcons`），本任务又禁止改
 * `app/build.gradle.kts`，因此三个入口暂时统一沿用参考 `NavigationRailCoui.kt` 的
 * Material Filled/Outlined 成对写法，登记为依赖缺口；引入官方图标制品后只需替换本映射。
 */
private val BottomBarDestination.selectedIcon: ImageVector
    @Composable get() = when (this) {
        BottomBarDestination.Home -> Icons.Filled.Home
        BottomBarDestination.Locks -> Icons.Filled.Lock
        BottomBarDestination.Settings -> Icons.Filled.Settings
    }

private val BottomBarDestination.unselectedIcon: ImageVector
    @Composable get() = when (this) {
        BottomBarDestination.Home -> Icons.Outlined.Home
        BottomBarDestination.Locks -> Icons.Outlined.Lock
        BottomBarDestination.Settings -> Icons.Outlined.Settings
    }
