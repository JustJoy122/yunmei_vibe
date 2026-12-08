/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「取码与打卡」页面。
 *
 * 这个页面只有三行，全部是列表型设置项，因此骨架与 Material/Miuix 两版完全一致：
 * 顶栏走 AppTopBar（COUI 内部是 COUIScrollBehavior + TopAppBar），
 * 分组走 AppCard（COUI 内部是 COUI Card），行用 AppSettingItem / AppDropdown。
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
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.LocationOn
import androidx.compose.material.icons.twotone.SupervisorAccount
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.SignLocationMode
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState

@Composable
fun CodeAndSignSettingsCoui(
    state: CodeAndSignSettingsUiState,
    actions: CodeAndSignSettingsActions,
) {
    val topBar = rememberAppTopBarState()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    val signLocationItems = SignLocationMode.entries.map { stringResource(it.labelRes) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.background)
            .appTopBarNestedScroll(topBar)
    ) {
        AppTopBar(
            title = stringResource(R.string.settings_group_code_sign),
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
                            icon = Icons.TwoTone.Key,
                            title = stringResource(R.string.settings_auto_code),
                            summary = stringResource(R.string.settings_auto_code_summary),
                            checked = state.settings.autoCode,
                            onCheckedChange = actions.onSetAutoCode,
                        )
                    },
                    {
                        AppSettingItem(
                            icon = Icons.TwoTone.SupervisorAccount,
                            title = stringResource(R.string.settings_always_code),
                            checked = state.settings.alwaysCode,
                            onCheckedChange = actions.onSetAlwaysCode,
                        )
                    },
                    {
                        AppDropdown(
                            icon = Icons.TwoTone.LocationOn,
                            title = stringResource(R.string.settings_sign_location_mode),
                            items = signLocationItems,
                            selectedIndex = SignLocationMode
                                .fromValue(state.settings.signLocationMode)
                                .ordinal,
                            onItemSelected = actions.onSetSignLocationMode,
                        )
                    },
                )
            )

            Spacer(modifier = Modifier.height(16.dp + navBarPadding.calculateBottomPadding()))
        }
    }
}
