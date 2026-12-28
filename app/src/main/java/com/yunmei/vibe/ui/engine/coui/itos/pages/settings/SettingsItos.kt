/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的一级「设置」页。
 *
 * 四组与 Material/Miuix/suqi8 完全对齐：个性化（两个二级页入口）、门锁行为（两个入口）、
 * 通用（软件更新 / 关于）、其他（发送日志 / 备份与还原）。
 * 骨架交给 ItosLazyScreenTemplate（Scaffold + topBar 插槽 + inset 消费），
 * 分组交给 AppCard，跳转行走 AppSettingRow（common 门面按 LocalCouiEngine 分派到 Itos）。
 * 发送日志面板改用 ItosSendLogSheet，仍由 showBottomSheet 常驻驱动显隐与退场。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.backup.BackupRestoreEntry
import com.yunmei.vibe.ui.component.backup.BackupSecureStoreWarning
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosSendLogSheet
import com.yunmei.vibe.ui.screen.settings.SettingsScreenActions
import com.yunmei.vibe.ui.screen.settings.SettingsScreenState

@Composable
fun SettingPagerItos(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        ItosLazyScreenTemplate(
            title = stringResource(R.string.settings),
            topBar = topBar,
            overlayContent = {
                // 常驻组合：show 由 showBottomSheet 驱动，退场动画由面板自己播完。
                ItosSendLogSheet(
                    show = showBottomSheet,
                    onDismiss = { showBottomSheet = false },
                )
            },
            extraBottomPadding = bottomInnerPadding,
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                AppCard(title = stringResource(R.string.settings_group_personal)) {
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Theme,
                            title = stringResource(R.string.settings_open_visual_theme),
                            summary = stringResource(R.string.settings_open_visual_theme_summary),
                            onClick = actions.onOpenVisualAndTheme,
                        )
                    }
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Tune,
                            title = stringResource(R.string.settings_open_interaction_gestures),
                            summary = stringResource(R.string.settings_open_interaction_gestures_summary),
                            onClick = actions.onOpenInteractionAndGestures,
                        )
                    }
                }
            }

            item {
                AppCard(title = stringResource(R.string.settings_group_lock_behavior)) {
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Unlock,
                            title = stringResource(R.string.settings_group_unlock),
                            onClick = actions.onOpenUnlockSettings,
                        )
                    }
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Lock,
                            title = stringResource(R.string.settings_group_code_sign),
                            onClick = actions.onOpenCodeAndSignSettings,
                        )
                    }
                }
            }

            item {
                AppCard(title = stringResource(R.string.settings_group_general)) {
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Refresh,
                            title = stringResource(R.string.settings_software_update),
                            onClick = actions.onOpenSoftwareUpdate,
                        )
                    }
                    item {
                        AppSettingRow(
                            icon = ItosIcons.Info,
                            title = stringResource(R.string.settings_about),
                            onClick = actions.onOpenAbout,
                        )
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    BackupSecureStoreWarning(show = !state.secureStoreAvailable)
                }
            }

            item {
                AppCard(title = stringResource(R.string.settings_group_other)) {
                    item {
                        AppSettingRow(
                            icon = ItosIcons.File,
                            title = stringResource(R.string.send_log),
                            onClick = { showBottomSheet = true },
                        )
                    }
                    item {
                        BackupRestoreEntry()
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

        }

    }

}

/** 路由层按页面名 `*Itos` 查找时的别名，等价于 [SettingPagerItos]。 */
@Composable
fun SettingsItos(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) = SettingPagerItos(state, actions, bottomInnerPadding)
