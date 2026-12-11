/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「取码与打卡」页面。
 *
 * 这个页面只有三行，全部是列表型设置项：两行开关 + 一行下拉。
 * 页面骨架由 CouiScreenTemplate 提供，卡片与行分别走 AppCard / AppSettingItem / AppDropdown。
 */

package com.yunmei.vibe.ui.screen.subsettings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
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
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding

@Composable
fun CodeAndSignSettingsCoui(
    state: CodeAndSignSettingsUiState,
    actions: CodeAndSignSettingsActions,
) {
    val topBar = rememberAppTopBarState()
    val signLocationItems = SignLocationMode.entries.map { stringResource(it.labelRes) }

    CouiScreenTemplate(
        title = stringResource(R.string.settings_group_code_sign),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            AppCard {
                item(key = "auto_code") {
                    AppSettingItem(
                        icon = Icons.TwoTone.Key,
                        title = stringResource(R.string.settings_auto_code),
                        summary = stringResource(R.string.settings_auto_code_summary),
                        checked = state.settings.autoCode,
                        onCheckedChange = actions.onSetAutoCode,
                    )
                }
                item(key = "always_code") {
                    AppSettingItem(
                        icon = Icons.TwoTone.SupervisorAccount,
                        title = stringResource(R.string.settings_always_code),
                        checked = state.settings.alwaysCode,
                        onCheckedChange = actions.onSetAlwaysCode,
                    )
                }
                item(key = "sign_location_mode") {
                    AppDropdown(
                        icon = Icons.TwoTone.LocationOn,
                        title = stringResource(R.string.settings_sign_location_mode),
                        items = signLocationItems,
                        selectedIndex = SignLocationMode
                            .fromValue(state.settings.signLocationMode)
                            .ordinal,
                        onItemSelected = actions.onSetSignLocationMode,
                    )
                }
            }
        }
    }
}
