/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「软件更新」页。
 *
 * 与 *Coui / Material / Miuix 同构：居中展示区 → 更新日志卡 → 设置卡 → 底部主按钮。
 * 主按钮放在 ItosScreenTemplate 的 bottomBar 插槽里；Itos 的 Button 不支持内置进度填充，
 * 所以下载进度用按钮上方一条 4dp 的进度槽单独表达。
 * 业务状态、更新动作、来源选择弹窗的索引与回调均与 *Coui 版逐行一致，
 * 仅把 UI 层替换为 Itos 适配层（ItosScreenTemplate / ItosButton / ItosListDialog / ItosText 等）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.softwareupdate

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosListDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosListDialogItem
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosRoundCorner
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.softwareupdate.SoftwareUpdateActions
import com.yunmei.vibe.ui.screen.softwareupdate.SoftwareUpdateUiState
import com.yunmei.vibe.ui.screen.softwareupdate.channelIndex
import com.yunmei.vibe.ui.screen.softwareupdate.hostOf
import com.yunmei.vibe.ui.util.UpdateDownloadState

@Composable
internal fun SoftwareUpdateItos(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val topBar = rememberAppTopBarState()
    val context = LocalContext.current
    val info = state.latestVersionInfo
    var showSourceDialog by remember { mutableStateOf(false) }

    ItosScreenTemplate(
        title = stringResource(R.string.settings_software_update),
        topBar = topBar,
        onBack = actions.onBack,
        // 来源选择弹窗组合在模板内部的 overlay 槽里：等 ItosScreenTemplate 的弹层宿主
        // 注册到模板内容层，写在模板外就找不到宿主，点了不会显示。
        overlayContent = {
            // 常驻组合：去掉外层 if 与常量 show=true，由 showSourceDialog 驱动显示与退场动画。
            val autoMirrorSelected = state.isAutoMirror
            val items = buildList {
                add(
                    ItosListDialogItem(
                        text = stringResource(R.string.software_update_auto_mirror),
                        summary = stringResource(R.string.software_update_auto_mirror_summary),
                        textColor = if (autoMirrorSelected) {
                            ItosTheme.colorScheme.primary
                        } else {
                            Color.Unspecified
                        },
                    )
                )
                add(
                    if (state.isProbing) {
                        ItosListDialogItem(
                            text = stringResource(R.string.software_update_probing),
                            enabled = false,
                        )
                    } else {
                        ItosListDialogItem(text = stringResource(R.string.software_update_refresh_speed))
                    }
                )
                state.mirrorList.forEach { (url, latency) ->
                    add(
                        ItosListDialogItem(
                            text = hostOf(url),
                            summary = "latency ms",
                            textColor = if (!autoMirrorSelected && url == state.selectedManualMirror) {
                                ItosTheme.colorScheme.primary
                            } else {
                                Color.Unspecified
                            },
                        )
                    )
                }
            }
            ItosListDialog(
                show = showSourceDialog,
                title = stringResource(R.string.software_update_choose_source),
                items = items,
                onDismissRequest = { showSourceDialog = false },
                onItemClick = { index ->
                    when (index) {
                        0 -> actions.onToggleAutoMirror(!state.isAutoMirror)
                        1 -> if (!state.isProbing) {
                            actions.onRefreshMirrors()
                        }
                        else -> state.mirrorList.getOrNull(index - 2)?.let { (url, _) ->
                            actions.onSelectManualMirror(url)
                            showSourceDialog = false
                        }
                    }
                },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                state.message?.let { message ->
                    ItosText(
                        text = message,
                        style = ItosTheme.textStyles.bodyXS,
                        color = ItosTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                val percent = state.downloadPercent ?: 0
                if (percent > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(ItosRoundCorner.XS))
                            .background(ItosTheme.colorScheme.secondaryButton),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(percent / 100f)
                                .height(4.dp)
                                .background(ItosTheme.colorScheme.primary),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                ItosButton(
                    onClick = { couiUpdateAction(state, actions) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !state.isBusy,
                    colors = ItosButtonDefaults.buttonColorsPrimary(),
                ) {
                    ItosText(text = couiActionLabel(state), style = ItosTheme.textStyles.buttonL)
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // 横向内边距由 AppCard 自己给 16dp；这里再给一次会变成 32dp，
                // 卡片明显比其它页面窄（这就是更新页宽度异常的根因）。
                .padding(LocalItosPageContentPadding.current),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ItosIcon(
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = ItosTheme.colorScheme.primary,
                )
                ItosText(
                    text = stringResource(R.string.app_name),
                    style = ItosTheme.textStyles.headlineM,
                )
                ItosText(
                    text = stringResource(R.string.software_update_current_version_label) +
                        "：" + com.yunmei.vibe.BuildConfig.VERSION_NAME,
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.labelSecondary,
                )
                ItosText(
                    text = when {
                        state.isChecking -> stringResource(R.string.software_update_checking)
                        state.hasUpdate && info != null ->
                            stringResource(R.string.update_available_title) + " " + info.versionName
                        else -> stringResource(R.string.software_update_latest)
                    },
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (state.hasUpdate && info != null) {
                AppCard {
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ItosText(text = info.versionName, style = ItosTheme.textStyles.bodyL)
                            val meta = buildList {
                                if (info.size > 0L) {
                                    add(Formatter.formatShortFileSize(context, info.size))
                                }
                                if (info.publishedAt.isNotBlank()) {
                                    add(info.publishedAt.take(10))
                                }
                            }.joinToString(" · ")
                            if (meta.isNotEmpty()) {
                                ItosText(
                                    text = meta,
                                    modifier = Modifier.padding(top = 2.dp),
                                    style = ItosTheme.textStyles.bodyXS,
                                    color = ItosTheme.colorScheme.labelSecondary,
                                )
                            }
                            val groups = state.changelogGroups
                            if (groups.isEmpty()) {
                                ItosText(
                                    text = stringResource(R.string.software_update_changelog_empty),
                                    modifier = Modifier.padding(top = 8.dp),
                                    style = ItosTheme.textStyles.bodyS,
                                    color = ItosTheme.colorScheme.labelSecondary,
                                )
                            } else {
                                groups.forEach { group ->
                                    ItosText(
                                        text = group.title,
                                        modifier = Modifier.padding(top = 12.dp),
                                        style = ItosTheme.textStyles.bodyM,
                                        color = ItosTheme.colorScheme.labelPrimary,
                                    )
                                    group.items.forEach { item ->
                                        ItosText(
                                            text = "· $item",
                                            modifier = Modifier
                                                .padding(start = 8.dp, top = 4.dp)
                                                .fillMaxWidth(),
                                            style = ItosTheme.textStyles.bodyS,
                                            color = ItosTheme.colorScheme.labelSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AppCard(title = stringResource(R.string.software_update_settings)) {
                item {
                    AppSettingItem(
                        icon = ItosIcons.Refresh,
                        title = stringResource(R.string.software_update_auto_check),
                        summary = stringResource(R.string.software_update_auto_check_summary),
                        checked = state.autoCheckUpdate,
                        onCheckedChange = actions.onToggleAutoCheck,
                    )
                }
                item {
                    AppDropdown(
                        icon = ItosIcons.Sort,
                        title = stringResource(R.string.software_update_channel),
                        summary = stringResource(R.string.software_update_channel_summary),
                        items = listOf(
                            stringResource(R.string.software_update_channel_stable),
                            stringResource(R.string.software_update_channel_beta),
                        ),
                        selectedIndex = state.channelIndex,
                        onItemSelected = actions.onSelectChannel,
                    )
                }
                item {
                    AppSettingRow(
                        icon = ItosIcons.Download,
                        title = stringResource(R.string.software_update_source_title),
                        summary = couiSourceSummary(state),
                        onClick = { showSourceDialog = true },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
