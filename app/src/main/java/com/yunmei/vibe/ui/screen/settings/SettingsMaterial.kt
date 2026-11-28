package com.yunmei.vibe.ui.screen.settings

import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.LockOpen
import androidx.compose.material.icons.twotone.DisplaySettings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.twotone.BugReport
import androidx.compose.material.icons.twotone.KeyOff
import androidx.compose.material.icons.twotone.LocationOff
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Update
import androidx.compose.material.icons.twotone.Vibration
import androidx.compose.material.icons.twotone.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.yunmei.vibe.R
import kotlin.math.roundToInt
import com.yunmei.vibe.ui.SignLocationMode
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import com.yunmei.vibe.ui.component.material.SegmentedSliderItem
import com.yunmei.vibe.ui.component.material.SegmentedSwitchItem
import com.yunmei.vibe.ui.component.backup.BackupRestoreEntry
import com.yunmei.vibe.ui.component.backup.BackupSecureStoreWarning
import com.yunmei.vibe.ui.component.material.SendLogBottomSheet
import com.yunmei.vibe.core.HapticScene
import com.yunmei.vibe.ui.component.material.SnackBarHost

/**
 * 主设置页：与模板 KernelSU-Style-UI-Kit 一致的精简布局。
 */
@Composable
fun SettingPagerMaterial(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val snackBarHost = remember { SnackbarHostState() }
    var showBottomSheet by remember { mutableStateOf(false) }
    // 下拉顺序与文案统一取 SignLocationMode.entries（原先首页/设置动作/两个页面各自维护，易错位）。
    val signLocationModes = SignLocationMode.entries
    val signLocationItems = signLocationModes.map { stringResource(it.labelRes) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopBar(scrollBehavior = scrollBehavior)
        },
        snackbarHost = { SnackBarHost(hostState = snackBarHost, modifier = Modifier.padding(bottom = bottomInnerPadding)) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 通用
            SegmentedColumn(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                title = stringResource(R.string.settings_group_general),
                content = listOf {
                    SegmentedSwitchItem(
                        icon = Icons.TwoTone.Update,
                        title = stringResource(id = R.string.settings_check_update),
                        summary = stringResource(id = R.string.settings_check_update_summary),
                        checked = state.checkUpdate,
                        onCheckedChange = actions.onSetCheckUpdate
                    )
                }
            )

            // 外观与个性化（界面风格 / 主题设置 / 两个隐藏入口开关）
            SegmentedColumn(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                title = stringResource(R.string.settings_group_appearance),
                content = buildList {
                    add {
                        SegmentedDropdownItem(
                            icon = Icons.TwoTone.DisplaySettings,
                            title = stringResource(id = R.string.settings_ui_mode),
                            items = listOf("Miuix", "Material"),
                            selectedIndex = if (state.uiMode == "material") 1 else 0,
                            onItemSelected = actions.onSetUiModeIndex
                        )
                    }
                    add {
                        SegmentedListItem(
                            onClick = actions.onOpenTheme,
                            headlineContent = { Text(stringResource(id = R.string.settings_theme)) },
                            leadingContent = { Icon(Icons.TwoTone.Palette, stringResource(id = R.string.settings_theme)) },
                            trailingContent = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    null
                                )
                            }
                        )
                    }
                    add {
                        SegmentedSwitchItem(
                            icon = Icons.TwoTone.LocationOff,
                            title = stringResource(R.string.settings_hide_sign),
                            checked = state.settings.hideSign,
                            onCheckedChange = actions.onSetHideSign,
                        )
                    }
                    add {
                        SegmentedSwitchItem(
                            icon = Icons.TwoTone.KeyOff,
                            title = stringResource(R.string.settings_hide_code),
                            checked = state.settings.hideCode,
                            onCheckedChange = actions.onSetHideCode,
                        )
                    }
                    add {
                        SegmentedSwitchItem(
                            icon = Icons.TwoTone.Vibration,
                            title = stringResource(R.string.settings_enable_haptics),
                            summary = stringResource(R.string.settings_enable_haptics_summary),
                            checked = state.enableHaptics,
                            hapticScene = HapticScene.TOGGLE,
                            onCheckedChange = actions.onSetEnableHaptics,
                        )
                    }
                    // 强度只在总开关开启时出现：关掉后滑条没有意义，也不该占位。
                    if (state.enableHaptics) {
                        add {
                            SegmentedSliderItem(
                                icon = Icons.TwoTone.GraphicEq,
                                title = stringResource(R.string.settings_haptic_intensity),
                                summary = stringResource(R.string.settings_haptic_intensity_summary),
                                value = state.hapticIntensity.toFloat(),
                                valueRange = 0f..100f,
                                // 连续滑条，松手时四舍五入成整数百分比。
                                steps = 0,
                                valueText = "${state.hapticIntensity}%",
                                onValueChangeFinished = { actions.onSetHapticIntensity(it.roundToInt()) },
                            )
                        }
                    }
                }
            )

            // 开锁（二级页入口）
            // 门锁行为（开锁 / 取码与打卡 两个二级页入口，合并为一张卡片）
            SegmentedColumn(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                title = stringResource(R.string.settings_group_lock_behavior),
                content = listOf(
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenUnlockSettings,
                            headlineContent = { Text(stringResource(R.string.settings_group_unlock)) },
                            leadingContent = { Icon(Icons.TwoTone.LockOpen, stringResource(R.string.settings_group_unlock)) },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) }
                        )
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenCodeAndSignSettings,
                            headlineContent = { Text(stringResource(R.string.settings_group_code_sign)) },
                            leadingContent = { Icon(Icons.TwoTone.Key, stringResource(R.string.settings_group_code_sign)) },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) }
                        )
                    },
                )
            )


            // 其他
            // 安全存储不可用时的内联提示（方案 A：设置页，不弹阻断式对话框；恢复后自动隐藏）
            BackupSecureStoreWarning(show = !state.secureStoreAvailable)
            SegmentedColumn(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                title = stringResource(R.string.settings_group_other),
                content = listOf(
                    {
                        SegmentedListItem(
                            onClick = { showBottomSheet = true },
                            headlineContent = { Text(stringResource(id = R.string.send_log)) },
                            leadingContent = {
                                Icon(
                                    Icons.TwoTone.BugReport,
                                    stringResource(id = R.string.send_log)
                                )
                            },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                        )
                    },
                    {
                        BackupRestoreEntry()
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenAbout,
                            headlineContent = { Text(stringResource(id = R.string.settings_about)) },
                            leadingContent = {
                                Icon(
                                    Icons.TwoTone.Info,
                                    stringResource(id = R.string.settings_about)
                                )
                            },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                        )
                    }
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (showBottomSheet) {
                SendLogBottomSheet(
                    onDismiss = { showBottomSheet = false },
                    snackbarHostState = snackBarHost,
                )
            }
            Spacer(modifier = Modifier.height(bottomInnerPadding))
        }
    }
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    LargeFlexibleTopAppBar(
        title = { Text(stringResource(R.string.settings)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        scrollBehavior = scrollBehavior
    )
}
