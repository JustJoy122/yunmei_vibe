package com.yunmei.vibe.ui.screen.softwareupdate

import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.util.BlurredBar
import com.yunmei.vibe.ui.util.UpdateDownloadState
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 「软件更新」Miuix 版。
 *
 * 结构与 Oolong 的更新页对齐：版本信息 → 状态 / 更新说明 → 下载源 → 底部主按钮。
 * 选源用 [WindowDialog] 列出全部探测结果，不使用下拉组件。
 */
@Composable
fun SoftwareUpdateMiuix(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null) colorScheme.surface.copy(alpha = 0f) else colorScheme.surface
    var showSourceDialog by remember { mutableStateOf(false) }
    val info = state.latestVersionInfo

    Scaffold(
        topBar = {
            BlurredBar(backdrop) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.settings_software_update),
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        IconButton(onClick = actions.onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.settings_software_update),
                                tint = colorScheme.onBackground,
                            )
                        }
                    },
                )
            }
        },
        popupHost = { },
        bottomBar = { BottomActionBar(state = state, actions = actions) },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .padding(horizontal = 12.dp),
            contentPadding = innerPadding,
            overscrollEffect = null,
        ) {
            item {
                Spacer(Modifier.height(12.dp))

                // 版本信息
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(
                                R.string.software_update_current_version,
                                BuildConfig.VERSION_NAME,
                            ),
                            color = colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 状态 / 更新说明
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        when {
                            state.isChecking -> Text(
                                text = stringResource(R.string.software_update_checking),
                                color = colorScheme.onSurfaceVariantSummary,
                            )

                            state.hasUpdate && info != null -> {
                                Text(
                                    text = stringResource(R.string.software_update_found, info.versionName),
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val details = buildList {
                                    if (info.size > 0L) {
                                        add(
                                            stringResource(
                                                R.string.software_update_size,
                                                Formatter.formatShortFileSize(context, info.size),
                                            ),
                                        )
                                    }
                                    if (info.publishedAt.isNotBlank()) {
                                        add(
                                            stringResource(
                                                R.string.software_update_published,
                                                info.publishedAt.take(10),
                                            ),
                                        )
                                    }
                                }
                                if (details.isNotEmpty()) {
                                    Text(
                                        text = details.joinToString(" · "),
                                        color = colorScheme.onSurfaceVariantSummary,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                if (state.changelogGroups.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.software_update_changelog_empty),
                                        color = colorScheme.onSurfaceVariantSummary,
                                    )
                                } else {
                                    state.changelogGroups.forEach { group ->
                                        Text(
                                            text = group.title,
                                            color = colorScheme.primary,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                        )
                                        group.items.forEach { item ->
                                            Row(
                                                modifier = Modifier.padding(vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = "·",
                                                    color = colorScheme.onSurfaceVariantSummary,
                                                    modifier = Modifier.width(12.dp),
                                                )
                                                Text(text = item)
                                            }
                                        }
                                    }
                                }
                            }

                            info != null -> Text(
                                text = stringResource(R.string.software_update_latest),
                            )

                            else -> Text(
                                text = stringResource(R.string.software_update_status_idle),
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }

                // 下载源
                if (state.hasUpdate) {
                    Spacer(Modifier.height(12.dp))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        SwitchPreference(
                            title = stringResource(R.string.software_update_auto_mirror),
                            summary = stringResource(R.string.software_update_auto_mirror_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Update,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = null,
                                    tint = colorScheme.onBackground,
                                )
                            },
                            checked = state.isAutoMirror,
                            onCheckedChange = actions.onToggleAutoMirror,
                        )

                        val source = state.currentMirror
                        ArrowPreference(
                            title = stringResource(R.string.software_update_source_title),
                            summary = when {
                                state.isProbing -> stringResource(R.string.software_update_probing)
                                source == null -> stringResource(R.string.software_update_source_unknown)
                                state.isAutoMirror -> stringResource(
                                    R.string.software_update_auto_selected,
                                    hostOf(source),
                                    state.fastestLatencyMs ?: 0L,
                                )

                                else -> stringResource(
                                    R.string.software_update_manual_selected,
                                    hostOf(source),
                                )
                            },
                            onClick = { showSourceDialog = true },
                        )

                        ArrowPreference(
                            title = stringResource(R.string.software_update_refresh_speed),
                            summary = stringResource(R.string.software_update_refresh_speed_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = null,
                                    tint = colorScheme.onBackground,
                                )
                            },
                            onClick = actions.onRefreshMirrors,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showSourceDialog) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.software_update_choose_source),
            onDismissRequest = { showSourceDialog = false },
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (state.mirrorList.isEmpty()) {
                        Text(
                            text = stringResource(R.string.software_update_source_unknown),
                            color = colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                    state.mirrorList.forEach { (url, ms) ->
                        val selected = url == state.currentMirror
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    actions.onSelectManualMirror(url)
                                    showSourceDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${hostOf(url)} (${ms}ms)",
                                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Text(
                                    text = stringResource(R.string.software_update_source_selected),
                                    color = colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                TextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showSourceDialog = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
            }
        }
    }
}

/** 底部主按钮（Miuix）：宽度铺满，下载中按百分比从左填充。 */
@Composable
private fun BottomActionBar(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val percent = state.downloadPercent
    val enabled = !state.isBusy
    val shape = RoundedCornerShape(14.dp)
    val trackColor = if (percent != null) colorScheme.primary.copy(alpha = 0.18f) else colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.message?.let { text ->
            Text(text = text, color = colorScheme.error)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(trackColor)
                .clickable(enabled = enabled) {
                    when {
                        state.downloadState is UpdateDownloadState.Ready -> actions.onInstall()
                        state.downloadState is UpdateDownloadState.Failed -> actions.onDownload()
                        state.hasUpdate -> actions.onDownload()
                        else -> actions.onCheck()
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (percent != null) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                        .background(colorScheme.primary),
                )
            }
            Text(
                text = miuixActionLabel(state),
                color = if (percent != null) colorScheme.primary else colorScheme.onPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/** 供外层壳使用的按钮文案（与 Material 同一份状态机）。 */
@Composable
private fun miuixActionLabel(state: SoftwareUpdateUiState): String = when (val download = state.downloadState) {
    is UpdateDownloadState.Downloading -> stringResource(
        R.string.software_update_downloading,
        download.percent,
    )

    UpdateDownloadState.Verifying -> stringResource(R.string.software_update_verifying)
    is UpdateDownloadState.Ready -> stringResource(R.string.software_update_install)
    is UpdateDownloadState.Failed -> stringResource(R.string.software_update_retry)
    UpdateDownloadState.Idle -> when {
        state.hasUpdate -> stringResource(R.string.software_update_download_install)
        state.isChecking -> stringResource(R.string.software_update_checking)
        else -> stringResource(R.string.software_update_check)
    }
}
