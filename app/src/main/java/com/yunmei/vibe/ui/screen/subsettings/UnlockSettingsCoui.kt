/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「开锁」二级页。
 *
 * 三行开关全部走 AppSettingItem；「自动开门 ↔ 开门后自动退出」的互斥状态机
 * 在 SettingsViewModel.dangerToggle 里，与页面实现无关，因此 COUI 下同样生效。
 *
 * 页面骨架由 CouiScreenTemplate 提供（Scaffold + 顶栏 + 滚动行为 + 弹层宿主），
 * 本文件只负责内容；卡片的 16dp 外边距与圆角 24dp 由 AppCard 的 COUI 分支负责。
 */

package com.yunmei.vibe.ui.screen.subsettings

import io.github.suqi8.coui.kmp.icon.extended.Pause

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import io.github.suqi8.coui.kmp.icon.COUIIcons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.icon.extended.Pause
import io.github.suqi8.coui.kmp.icon.extended.Unlock
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding

@Composable
fun UnlockSettingsCoui(
    state: UnlockSettingsUiState,
    actions: UnlockSettingsActions,
) {
    val topBar = rememberAppTopBarState()

    CouiScreenTemplate(
        title = stringResource(R.string.settings_group_unlock),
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
                item(key = "quick_connect") {
                    AppSettingItem(
                        icon = COUIIcons.Link,
                        title = stringResource(R.string.unlock_quick_connect),
                        summary = stringResource(R.string.unlock_quick_connect_summary),
                        checked = state.settings.quickConnect,
                        onCheckedChange = actions.onSetQuickConnect,
                    )
                }
                item(key = "auto_connect") {
                    AppSettingItem(
                        icon = COUIIcons.Unlock,
                        title = stringResource(R.string.settings_auto_connect),
                        summary = stringResource(R.string.settings_auto_connect_summary),
                        checked = state.settings.autoConnect,
                        onCheckedChange = actions.onSetAutoConnect,
                    )
                }
                item(key = "auto_exit") {
                    AppSettingItem(
                        icon = COUIIcons.Pause,
                        title = stringResource(R.string.settings_auto_exit),
                        checked = state.settings.autoExit,
                        onCheckedChange = actions.onSetAutoExit,
                    )
                }
            }
        }
    }
}
