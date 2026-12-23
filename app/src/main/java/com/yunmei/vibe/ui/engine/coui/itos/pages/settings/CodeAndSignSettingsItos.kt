/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「取码与打卡」页面。
 *
 * 业务状态/回调与 *Coui 版共用同一份 CodeAndSignSettingsUiState / Actions，
 * 仅把页面骨架与图标替换为 Itos 适配层：
 * 骨架由 ItosScreenTemplate 提供，卡片与行仍走 common 门面
 * （AppCard / AppSettingItem / AppDropdown，内部按 LocalCouiEngine 分派到 Itos）。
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
import com.yunmei.vibe.ui.SignLocationMode
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.screen.subsettings.CodeAndSignSettingsActions
import com.yunmei.vibe.ui.screen.subsettings.CodeAndSignSettingsUiState

@Composable
fun CodeAndSignSettingsItos(
    state: CodeAndSignSettingsUiState,
    actions: CodeAndSignSettingsActions,
) {
    val topBar = rememberAppTopBarState()
    val signLocationItems = SignLocationMode.entries.map { stringResource(it.labelRes) }

    ItosScreenTemplate(
        title = stringResource(R.string.settings_group_code_sign),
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
                item(key = "auto_code") {
                    AppSettingItem(
                        icon = ItosIcons.Lock,
                        title = stringResource(R.string.settings_auto_code),
                        summary = stringResource(R.string.settings_auto_code_summary),
                        checked = state.settings.autoCode,
                        onCheckedChange = actions.onSetAutoCode,
                    )
                }
                item(key = "always_code") {
                    AppSettingItem(
                        icon = ItosIcons.Community,
                        title = stringResource(R.string.settings_always_code),
                        checked = state.settings.alwaysCode,
                        onCheckedChange = actions.onSetAlwaysCode,
                    )
                }
                item(key = "sign_location_mode") {
                    AppDropdown(
                        icon = ItosIcons.Location,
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
