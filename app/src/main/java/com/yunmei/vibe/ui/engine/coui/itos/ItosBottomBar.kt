// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar as CouiNavigationBar
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.bottombar.BottomBarDestination

/**
 * Itos 引擎的主底栏。
 *
 * On API 34+ this uses COUI-Kit's own navigation bar with the backdrop recorded
 * from the host's content node. API 31–33 use the Material3 fallback because the
 * Kit bar requires API 34. Both paths keep the label text visible so screenshot
 * tests and accessibility services can locate tabs.
 */
@Composable
fun ItosBottomBar(
    modifier: Modifier = Modifier,
    backdrop: CouiBackdrop? = null,
) {
    val mainState = LocalMainPagerState.current
    if (Build.VERSION.SDK_INT >= 34) {
        val titles = BottomBarDestination.entries.map { stringResource(it.label) }
        CouiNavigationBar(
            modifier = modifier,
            backdrop = backdrop ?: error("ItosBottomBar requires an explicit COUI backdrop"),
            items = BottomBarDestination.entries.mapIndexed { index, destination ->
                CouiNavigationItem(
                    title = titles[index],
                    icon = destination.itosIcon,
                )
            },
            selectedIndex = mainState.selectedPage,
            showLabels = true,
            onSelection = { mainState.animateToPage(it) },
        )
        return
    }
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            NavigationBarItem(
                selected = mainState.selectedPage == index,
                onClick = { mainState.animateToPage(index) },
                icon = { Icon(imageVector = destination.itosIcon, contentDescription = null) },
                label = { Text(text = stringResource(destination.label)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag(destination.testTag),
            )
        }
    }
}

private val BottomBarDestination.itosIcon: ImageVector
    get() = when (this) {
        BottomBarDestination.Home -> Icons.Rounded.Home
        BottomBarDestination.Locks -> Icons.Rounded.Lock
        BottomBarDestination.Settings -> Icons.Rounded.Settings
    }
