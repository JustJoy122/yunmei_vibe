/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「开锁」二级页。
 *
 * 三行开关全部走 AppSettingItem；「自动开门 ↔ 开门后自动退出」的互斥状态机
 * 在 SettingsViewModel.dangerToggle 里，与页面实现无关，因此 COUI 下同样生效。
 */

package com.yunmei.vibe.ui.screen.subsettings

import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.twotone.Bluetooth
import androidx.compose.material.icons.twotone.LockOpen
import androidx.compose.material.icons.twotone.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState

@Composable
fun UnlockSettingsCoui(
    state: UnlockSettingsUiState,
    actions: UnlockSettingsActions,
) {
    val topBar = rememberAppTopBarState()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.background)
            .appTopBarNestedScroll(topBar)
    ) {
        AppTopBar(
            title = stringResource(R.string.settings_group_unlock),
            state = topBar,
            onBack = actions.onBack,
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            AppCard(
                items = listOf(
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.Bluetooth,
                            title = stringResource(R.string.unlock_quick_connect),
                            summary = stringResource(R.string.unlock_quick_connect_summary),
                            checked = state.settings.quickConnect,
                            onCheckedChange = actions.onSetQuickConnect,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.LockOpen,
                            title = stringResource(R.string.settings_auto_connect),
                            summary = stringResource(R.string.settings_auto_connect_summary),
                            checked = state.settings.autoConnect,
                            onCheckedChange = actions.onSetAutoConnect,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.PowerSettingsNew,
                            title = stringResource(R.string.settings_auto_exit),
                            checked = state.settings.autoExit,
                            onCheckedChange = actions.onSetAutoExit,
                        )
                    },
                )
            )

            Spacer(modifier = Modifier.height(16.dp + navBarPadding.calculateBottomPadding()))
        }
    }
}
