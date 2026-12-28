/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「软件更新」页。
 *
 * 参考 KernelSU-ItosEO 没有软件更新页，本页按 COUI-Kit 官方组件组合：
 * - 居中展示区对齐 `ref/screen/about/AboutCoui.kt:66-97`：80dp 白底圆角 16dp 承载应用图标、
 *   48dp 垂直留白、应用名大字号、版本/状态居中；
 * - 更新设置走 Kit `Group` / `Item`；更新日志整段放在一张卡片的一个内容项里
 *   （版本行 + meta + 分组标题 + 圆点条目 / 空态文案，对齐 suqi8 SoftwareUpdateCoui.kt:229-281）；
 * - 下载进度只在 percent > 0 时显示，轨道用 Itos 主题 token 自绘 4dp 圆角条，
 *   不再分 API 版本（Kit 媒体进度条 @RequiresApi(33)，见文件末尾）；
 * - 主按钮高度 52dp（ItosButton minHeight 覆盖）；状态行恒用 primary，底部错误文案用 bodyXS。
 * 业务状态、更新动作、来源选择弹窗的索引与回调均与 *Coui 版逐行一致。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.softwareupdate

import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppDropdown
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosListDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosListDialogItem
import com.yunmei.vibe.ui.engine.coui.itos.ItosRoundCorner
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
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
                            summary = "$latency ms",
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
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = ItosTheme.textStyles.bodyXS,
                        color = ItosTheme.colorScheme.error,
                    )
                }

                // 参考软件更新页仅在 percent > 0 时绘制进度条，0% 时不占位。
                val percent = state.downloadPercent
                if (percent != null && percent > 0) {
                    DownloadProgressItos(
                        percent = percent,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                ItosButton(
                    onClick = { itosUpdateAction(state, actions) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isBusy,
                    colors = ItosButtonDefaults.buttonColorsPrimary(),
                    minHeight = 52.dp,
                ) {
                    ItosText(text = itosActionLabel(state), style = ItosTheme.textStyles.buttonL)
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // 横向内边距由 AppCard（Kit Group）自己给 16dp；这里再给一次会变成 32dp。
                .padding(LocalItosPageContentPadding.current),
        ) {
            // 居中展示区：对齐参考 AboutCoui.kt:66-97 —— 48dp 垂直留白 + 80dp 白底圆角图标承载。
            // 应用图标是自适应图标的 foreground（108dp 矢量），按参考用 FixedScale(1f) 居中裁切。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        contentScale = FixedScale(1f),
                    )
                }
                ItosText(
                    text = stringResource(R.string.app_name),
                    modifier = Modifier.padding(top = 12.dp),
                    style = ItosTheme.textStyles.headlineM,
                    textAlign = TextAlign.Center,
                )
                ItosText(
                    text = stringResource(R.string.software_update_current_version_label) +
                        "：" + com.yunmei.vibe.BuildConfig.VERSION_NAME,
                    modifier = Modifier.padding(top = 4.dp),
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                )
                ItosText(
                    text = when {
                        state.isChecking -> stringResource(R.string.software_update_checking)
                        state.hasUpdate && info != null ->
                            stringResource(R.string.update_available_title) + " " + info.versionName
                        else -> stringResource(R.string.software_update_latest)
                    },
                    modifier = Modifier.padding(top = 4.dp),
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }

            // 更新日志：整张卡只有一个内容项 —— 版本行、meta、分组标题与圆点条目连续排在同一列。
            if (state.hasUpdate && info != null) {
                val meta = buildList {
                    if (info.size > 0L) {
                        add(Formatter.formatShortFileSize(context, info.size))
                    }
                    if (info.publishedAt.isNotBlank()) {
                        add(info.publishedAt.take(10))
                    }
                }.joinToString(" · ")
                val groups = state.changelogGroups
                AppCard {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            ItosText(
                                text = info.versionName,
                                style = ItosTheme.textStyles.bodyL,
                            )
                            if (meta.isNotEmpty()) {
                                ItosText(
                                    text = meta,
                                    modifier = Modifier.padding(top = 2.dp),
                                    style = ItosTheme.textStyles.bodyXS,
                                    color = ItosTheme.colorScheme.labelSecondary,
                                )
                            }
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
                                    )
                                    group.items.forEach { entry ->
                                        ItosText(
                                            text = "· $entry",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 8.dp, top = 4.dp),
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

            // 全部行带行首图标：分隔线起点 56dp（16 内边距 + 24 图标 + 16 间距）。
            AppCard(
                title = stringResource(R.string.software_update_settings),
                dividerStartIndent = 56.dp,
            ) {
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
                        summary = itosSourceSummary(state),
                        onClick = { showSourceDialog = true },
                    )
                }
            }
        }
    }
}

/**
 * 下载进度。
 *
 * Kit 17.0.2-alpha2 只有媒体进度条（`@RequiresApi(33)`），minSdk 31 无法统一使用。
 * 这里用 Itos 主题 token 自绘 4dp 圆角轨道（secondaryButton）+ 进度（primary），全 API 一致。
 */
@Composable
private fun DownloadProgressItos(percent: Int, modifier: Modifier = Modifier) {
    val fraction = (percent / 100f).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(ItosRoundCorner.XS))
            .background(ItosTheme.colorScheme.secondaryButton),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(4.dp)
                .background(ItosTheme.colorScheme.primary),
        )
    }
}

@Composable
private fun itosSourceSummary(state: SoftwareUpdateUiState): String {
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
private fun itosActionLabel(state: SoftwareUpdateUiState): String = when (state.downloadState) {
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

private fun itosUpdateAction(state: SoftwareUpdateUiState, actions: SoftwareUpdateActions) {
    when (state.downloadState) {
        is UpdateDownloadState.Ready -> actions.onInstall()
        is UpdateDownloadState.Failed -> actions.onDownload()
        UpdateDownloadState.Idle -> if (state.hasUpdate) actions.onDownload() else actions.onCheck()
        else -> Unit
    }
}
