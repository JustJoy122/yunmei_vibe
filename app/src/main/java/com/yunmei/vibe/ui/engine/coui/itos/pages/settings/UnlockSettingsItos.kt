/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「开锁」二级页。
 *
 * 三行开关与 *Coui 版共用同一份 UnlockSettingsUiState / Actions；
 * 「自动开门 ↔ 开门后自动退出」的互斥状态机在 SettingsViewModel.dangerToggle 里，
 * 与页面实现无关，因此 Itos 下同样生效。
 * 页面骨架由 ItosScreenTemplate 提供，卡片与行仍走 common 门面
 * （AppCard / AppSettingItem，内部按 LocalCouiEngine 分派到 Itos）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.screen.subsettings.UnlockSettingsActions
import com.yunmei.vibe.ui.screen.subsettings.UnlockSettingsUiState

@Composable
fun UnlockSettingsItos(
    state: UnlockSettingsUiState,
    actions: UnlockSettingsActions,
) {
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = stringResource(R.string.settings_group_unlock),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            AppCard {
                item(key = "quick_connect") {
                    AppSettingItem(
                        icon = ItosIcons.Link,
                        title = stringResource(R.string.unlock_quick_connect),
                        summary = stringResource(R.string.unlock_quick_connect_summary),
                        checked = state.settings.quickConnect,
                        onCheckedChange = actions.onSetQuickConnect,
                    )
                }
                item(key = "auto_connect") {
                    AppSettingItem(
                        icon = ItosIcons.Unlock,
                        title = stringResource(R.string.settings_auto_connect),
                        summary = stringResource(R.string.settings_auto_connect_summary),
                        checked = state.settings.autoConnect,
                        onCheckedChange = actions.onSetAutoConnect,
                    )
                }
                item(key = "auto_exit") {
                    AppSettingItem(
                        icon = ItosIcons.Timer,
                        title = stringResource(R.string.settings_auto_exit),
                        checked = state.settings.autoExit,
                        onCheckedChange = actions.onSetAutoExit,
                    )
                }
            }
        }
    }
}
