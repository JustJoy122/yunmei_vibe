/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的一级「设置」页。
 *
 * 四组与 Material/Miuix 完全对齐：个性化（两个二级页入口）、门锁行为（两个入口）、
 * 通用（软件更新 / 关于）、其他（发送日志 / 备份与还原）。跳转行走 AppSettingRow，
 * 备份与还原沿用现有组件（它自带主题分支）。
 */

package com.yunmei.vibe.ui.screen.settings

import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.BugReport
import androidx.compose.material.icons.twotone.Gesture
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.LockOpen
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Update
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.backup.BackupRestoreEntry
import com.yunmei.vibe.ui.component.backup.BackupSecureStoreWarning
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.material.SendLogBottomSheet
import com.yunmei.vibe.ui.component.material.SnackBarHost

@Composable
fun SettingPagerCoui(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    val snackBarHost = remember { SnackbarHostState() }
    var showBottomSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appTopBarNestedScroll(topBar)
        ) {
            AppTopBar(title = stringResource(R.string.settings), state = topBar)

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                AppCard(
                    title = stringResource(R.string.settings_group_personal),
                    items = listOf(
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.Palette,
                                title = stringResource(R.string.settings_open_visual_theme),
                                summary = stringResource(R.string.settings_open_visual_theme_summary),
                                onClick = actions.onOpenVisualAndTheme,
                            )
                        },
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.Gesture,
                                title = stringResource(R.string.settings_open_interaction_gestures),
                                summary = stringResource(R.string.settings_open_interaction_gestures_summary),
                                onClick = actions.onOpenInteractionAndGestures,
                            )
                        },
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                AppCard(
                    title = stringResource(R.string.settings_group_lock_behavior),
                    items = listOf(
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.LockOpen,
                                title = stringResource(R.string.settings_group_unlock),
                                onClick = actions.onOpenUnlockSettings,
                            )
                        },
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.Key,
                                title = stringResource(R.string.settings_group_code_sign),
                                onClick = actions.onOpenCodeAndSignSettings,
                            )
                        },
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                AppCard(
                    title = stringResource(R.string.settings_group_general),
                    items = listOf(
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.Update,
                                title = stringResource(R.string.settings_software_update),
                                onClick = actions.onOpenSoftwareUpdate,
                            )
                        },
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.Info,
                                title = stringResource(R.string.settings_about),
                                onClick = actions.onOpenAbout,
                            )
                        },
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                BackupSecureStoreWarning(show = !state.secureStoreAvailable)

                AppCard(
                    title = stringResource(R.string.settings_group_other),
                    items = listOf(
                        {
                            AppSettingRow(
                                icon = Icons.TwoTone.BugReport,
                                title = stringResource(R.string.send_log),
                                onClick = { showBottomSheet = true },
                            )
                        },
                        {
                            BackupRestoreEntry()
                        },
                    )
                )

                Spacer(modifier = Modifier.height(16.dp + bottomInnerPadding + navBarPadding.calculateBottomPadding()))
            }
        }

        SnackBarHost(
            hostState = snackBarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomInnerPadding),
        )
    }

    if (showBottomSheet) {
        SendLogBottomSheet(
            onDismiss = { showBottomSheet = false },
            snackbarHostState = snackBarHost,
        )
    }
}
