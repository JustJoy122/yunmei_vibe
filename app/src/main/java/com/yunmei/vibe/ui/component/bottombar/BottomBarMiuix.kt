package com.yunmei.vibe.ui.component.bottombar

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Cottage
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.LocalMainPagerState
import com.yunmei.vibe.ui.component.FloatingBottomBar
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.yunmei.vibe.ui.component.FloatingBottomBarItem
import com.yunmei.vibe.ui.theme.LocalEnableFloatingBottomBar
import com.yunmei.vibe.ui.theme.LocalEnableFloatingBottomBarBlur
import com.yunmei.vibe.ui.util.BlurredBar
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun BottomBarMiuix(
    blurBackdrop: LayerBackdrop?,
    backdrop: Backdrop,
    modifier: Modifier,
) {
    val mainState = LocalMainPagerState.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current

    val items = BottomBarDestination.entries.map { destination ->
        NavigationItem(
            label = stringResource(destination.label),
            icon = destination.icon,
        )
    }
    // 让底栏的 testTag 以 resource-id 曝光给 UiAutomator（截图测试用 By.res 点击 Tab）。
    val testTagModifier = Modifier.semantics { testTagsAsResourceId = true }
    if (!enableFloatingBottomBar) {
        BlurredBar(blurBackdrop) {
            NavigationBar(
                modifier = modifier.then(testTagModifier),
                color = if (blurBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                // 与悬浮底栏保持一致：悬浮态没有顶部分割线，这里也关掉库自带的 showDivider，
                // 避免切换「悬浮底栏」时多出一条线。
                showDivider = false,
                content = {
                    items.forEachIndexed { index, item ->
                        val destination = BottomBarDestination.entries[index]
                        val selected = mainState.selectedPage == index
                        NavigationBarItem(
                            modifier = Modifier
                                .weight(1f)
                                .testTag(destination.testTag),
                            icon = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            label = item.label,
                            selected = selected,
                            onClick = {
                                mainState.animateToPage(index)
                            }
                        )
                    }
                }
            )
        }
    } else {
        FloatingBottomBar(
            modifier = modifier
                .then(testTagModifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(bottom = 12.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            selectedIndex = { mainState.selectedPage },
            onSelected = { mainState.animateToPage(it) },
            backdrop = backdrop,
            tabsCount = items.size,
            isBlurEnabled = enableFloatingBottomBarBlur,
        ) {
            items.forEachIndexed { index, item ->
                val destination = BottomBarDestination.entries[index]
                val selected = mainState.selectedPage == index
                val unselectedColor = MiuixTheme.colorScheme.onSurfaceContainer
                val contentColor = if (selected) {
                    unselectedColor
                } else {
                    unselectedColor.copy(alpha = unselectedColor.alpha * NavigationBarDefaults.UnselectedAlpha)
                }
                FloatingBottomBarItem(
                    onClick = {
                        mainState.animateToPage(index)
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 76.dp)
                        .testTag(destination.testTag)
                ) {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentColor
                    )
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

enum class BottomBarDestination(
    @get:StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    /** UI 测试用的稳定标识，见 [BottomBarDestinationMaterial.testTag]。 */
    val testTag: String,
) {
    Home(R.string.home, Icons.Rounded.Cottage, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    Locks(R.string.locks, Icons.Rounded.Lock, Icons.Filled.Lock, Icons.Outlined.Lock, "tab_locks"),
    Settings(
        R.string.settings,
        Icons.Rounded.Settings,
        Icons.Filled.Settings,
        Icons.Outlined.Settings,
        "tab_settings",
    ),
}
