/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「软件更新」页。
 *
 * 与 Material/Miuix 同构：居中展示区 → 更新日志卡 → 设置卡 → 底部主按钮。
 * 底部按钮用 COUI 的 `Button`（`buttonColorsPrimary()`），下载中在按钮上方叠一条进度槽，
 * 因为 COUI 的按钮不支持内置进度填充。
 */

package com.yunmei.vibe.ui.screen.softwareupdate

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.SwapVert
import androidx.compose.material.icons.twotone.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.util.UpdateDownloadState
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Switch as CouiSwitch
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowDialog as CouiWindowDialog

@Composable
internal fun SoftwareUpdateCoui(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val topBar = rememberAppTopBarState()
    val context = LocalContext.current
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    val info = state.latestVersionInfo
    var showSourceDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appTopBarNestedScroll(topBar)
            ) {
                AppTopBar(
                    title = stringResource(R.string.settings_software_update),
                    state = topBar,
                    onBack = actions.onBack,
                )

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CouiIcon(
                            painter = painterResource(R.drawable.ic_launcher_monochrome),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = COUITheme.colorScheme.primary,
                        )
                        CouiText(
                            text = stringResource(R.string.app_name),
                            fontSize = 22.sp,
                        )
                        CouiText(
                            text = stringResource(R.string.software_update_current_version_label) +
                                "：" + com.yunmei.vibe.BuildConfig.VERSION_NAME,
                            fontSize = 13.sp,
                        )
                        CouiText(
                            text = when {
                                state.isChecking -> stringResource(R.string.software_update_checking)
                                state.hasUpdate && info != null ->
                                    stringResource(R.string.update_available_title) + " " + info.versionName
                                else -> stringResource(R.string.software_update_latest)
                            },
                            fontSize = 13.sp,
                            color = COUITheme.colorScheme.primary,
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (state.hasUpdate && info != null) {
                        AppCard(
                            items = listOf(
                                {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        CouiText(text = info.versionName, fontSize = 16.sp)
                                        val meta = buildList {
                                            if (info.size > 0L) {
                                                add(Formatter.formatShortFileSize(context, info.size))
                                            }
                                            if (info.publishedAt.isNotBlank()) {
                                                add(info.publishedAt.take(10))
                                            }
                                        }.joinToString(" · ")
                                        if (meta.isNotEmpty()) {
                                            CouiText(
                                                text = meta,
                                                modifier = Modifier.padding(top = 2.dp),
                                                fontSize = 12.sp,
                                            )
                                        }
                                        val groups = state.changelogGroups
                                        if (groups.isEmpty()) {
                                            CouiText(
                                                text = stringResource(R.string.software_update_changelog_empty),
                                                modifier = Modifier.padding(top = 8.dp),
                                                fontSize = 13.sp,
                                            )
                                        } else {
                                            groups.forEach { group ->
                                                CouiText(
                                                    text = group.title,
                                                    modifier = Modifier.padding(top = 10.dp),
                                                    fontSize = 13.sp,
                                                )
                                                group.items.forEach { item ->
                                                    CouiText(
                                                        text = "· $item",
                                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                                                        fontSize = 13.sp,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                },
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    AppCard(
                        title = stringResource(R.string.software_update_settings),
                        items = listOf(
                            {
                                AppSettingItem(
                                    icon = Icons.TwoTone.Update,
                                    title = stringResource(R.string.software_update_auto_check),
                                    summary = stringResource(R.string.software_update_auto_check_summary),
                                    checked = state.autoCheckUpdate,
                                    onCheckedChange = actions.onToggleAutoCheck,
                                )
                            },
                            {
                                AppDropdown(
                                    icon = Icons.TwoTone.SwapVert,
                                    title = stringResource(R.string.software_update_channel),
                                    summary = stringResource(R.string.software_update_channel_summary),
                                    items = listOf(
                                        stringResource(R.string.software_update_channel_stable),
                                        stringResource(R.string.software_update_channel_beta),
                                    ),
                                    selectedIndex = state.channelIndex,
                                    onItemSelected = actions.onSelectChannel,
                                )
                            },
                            {
                                AppSettingRow(
                                    icon = Icons.TwoTone.Download,
                                    title = stringResource(R.string.software_update_source_title),
                                    summary = couiSourceSummary(state),
                                    onClick = { showSourceDialog = true },
                                )
                            },
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            state.message?.let { message ->
                CouiText(text = message, fontSize = 12.sp, color = COUITheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            val percent = state.downloadPercent ?: 0
            if (percent > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(COUITheme.colorScheme.secondaryButton),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percent / 100f)
                            .height(4.dp)
                            .background(COUITheme.colorScheme.primary),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            CouiButton(
                onClick = { couiUpdateAction(state, actions) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !state.isBusy,
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                CouiText(text = couiActionLabel(state))
            }

            Spacer(modifier = Modifier.height(navBarPadding.calculateBottomPadding()))
        }
    }

    if (showSourceDialog) {
        CouiWindowDialog(
            show = true,
            title = stringResource(R.string.software_update_choose_source),
            onDismissRequest = { showSourceDialog = false },
        ) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { actions.onToggleAutoMirror(!state.isAutoMirror) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiText(
                        text = stringResource(R.string.software_update_auto_mirror),
                        modifier = Modifier.weight(1f),
                    )
                    CouiSwitch(
                        checked = state.isAutoMirror,
                        onCheckedChange = actions.onToggleAutoMirror,
                    )
                }
                CouiText(
                    text = if (state.isProbing) {
                        stringResource(R.string.software_update_probing)
                    } else {
                        stringResource(R.string.software_update_refresh_speed)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { actions.onRefreshMirrors() }
                        .padding(vertical = 10.dp),
                    color = COUITheme.colorScheme.primary,
                )
                state.mirrorList.forEach { (url, latency) ->
                    val selected = url == state.selectedManualMirror
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                actions.onSelectManualMirror(url)
                                showSourceDialog = false
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CouiText(
                            text = "${hostOf(url)}  ($latency ms)",
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            CouiIcon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = COUITheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun couiSourceSummary(state: SoftwareUpdateUiState): String {
    val source = state.currentMirror
    return when {
        state.isProbing -> stringResource(R.string.software_update_probing)
        source == null -> stringResource(R.string.software_update_source_unknown)
        state.isAutoMirror -> stringResource(
            R.string.software_update_auto_selected,
            hostOf(source),
            state.fastestLatencyMs ?: 0L,
        )
        else -> stringResource(R.string.software_update_manual_selected, hostOf(source))
    }
}

@Composable
private fun couiActionLabel(state: SoftwareUpdateUiState): String = when (state.downloadState) {
    is UpdateDownloadState.Downloading -> "${state.downloadPercent}%"
    UpdateDownloadState.Verifying -> stringResource(R.string.software_update_verifying)
    is UpdateDownloadState.Ready -> stringResource(R.string.software_update_install)
    is UpdateDownloadState.Failed -> stringResource(R.string.software_update_retry)
    UpdateDownloadState.Idle -> if (state.hasUpdate) {
        stringResource(R.string.software_update_download_install)
    } else {
        stringResource(R.string.software_update_check)
    }
}

private fun couiUpdateAction(state: SoftwareUpdateUiState, actions: SoftwareUpdateActions) {
    when (state.downloadState) {
        is UpdateDownloadState.Ready -> actions.onInstall()
        is UpdateDownloadState.Failed -> actions.onDownload()
        UpdateDownloadState.Idle -> if (state.hasUpdate) actions.onDownload() else actions.onCheck()
        else -> Unit
    }
}
