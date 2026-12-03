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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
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
import com.yunmei.vibe.ui.util.UpdateDownloadState

/**
 * 「软件更新」Material 版。
 *
 * 四块：版本信息 → 状态 / 更新说明 → 下载源 → 底部主按钮。
 * 主按钮的状态机与 Oolong 一致：检查更新 → 下载并安装 → 下载中（内部填充进度）
 * → 正在校验 → 立即安装 / 重试。
 */
@Composable
fun SoftwareUpdateMaterial(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    var showSourceDialog by remember { mutableStateOf(false) }
    val info = state.latestVersionInfo

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            LargeFlexibleTopAppBar(
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                title = { Text(stringResource(R.string.settings_software_update)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.message?.let { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    UpdateActionButton(
                        text = actionLabel(state),
                        percent = state.downloadPercent,
                        enabled = !state.isBusy,
                        onClick = {
                            when {
                                state.downloadState is UpdateDownloadState.Ready -> actions.onInstall()
                                state.downloadState is UpdateDownloadState.Failed -> actions.onDownload()
                                state.hasUpdate -> actions.onDownload()
                                else -> actions.onCheck()
                            }
                        },
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 版本信息
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.software_update_current_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 状态 / 更新说明
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    when {
                        state.isChecking -> Text(
                            text = stringResource(R.string.software_update_checking),
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        state.hasUpdate && info != null -> {
                            Text(
                                text = stringResource(R.string.software_update_found, info.versionName),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val details = buildList {
                                if (info.size > 0L) {
                                    add(stringResource(R.string.software_update_size, Formatter.formatShortFileSize(context, info.size)))
                                }
                                if (info.publishedAt.isNotBlank()) {
                                    add(stringResource(R.string.software_update_published, info.publishedAt.take(10)))
                                }
                            }
                            if (details.isNotEmpty()) {
                                Text(
                                    text = details.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (state.changelogGroups.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.software_update_changelog_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                state.changelogGroups.forEach { group ->
                                    Text(
                                        text = group.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                    )
                                    group.items.forEach { item ->
                                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                            Text(
                                                text = "·",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(end = 8.dp),
                                            )
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        info != null -> Text(
                            text = stringResource(R.string.software_update_latest),
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        else -> Text(
                            text = stringResource(R.string.software_update_status_idle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 下载源
            if (state.hasUpdate) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceBright,
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onToggleAutoMirror(!state.isAutoMirror) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.TwoTone.Update,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.software_update_auto_mirror),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = stringResource(R.string.software_update_auto_mirror_summary),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.isAutoMirror, onCheckedChange = actions.onToggleAutoMirror)
                        }

                        HorizontalDivider(modifier = Modifier.padding(start = 48.dp))

                        val source = state.currentMirror
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !state.isAutoMirror || state.mirrorList.isNotEmpty()) {
                                    showSourceDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.TwoTone.Refresh,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        state.isProbing -> stringResource(R.string.software_update_probing)
                                        source == null -> stringResource(R.string.software_update_source_unknown)
                                        state.isAutoMirror -> stringResource(
                                            R.string.software_update_auto_selected,
                                            hostOf(source),
                                            state.fastestLatencyMs ?: 0L,
                                        )
                                        else -> stringResource(R.string.software_update_manual_selected, hostOf(source))
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (!state.isAutoMirror) {
                                    Text(
                                        text = stringResource(R.string.software_update_choose_source),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                        }

                        HorizontalDivider(modifier = Modifier.padding(start = 48.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !state.isProbing) { actions.onRefreshMirrors() }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.TwoTone.Refresh,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                            Text(
                                text = stringResource(R.string.software_update_refresh_speed),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = { Text(stringResource(R.string.software_update_choose_source)) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    if (state.mirrorList.isEmpty()) {
                        Text(
                            text = stringResource(R.string.software_update_source_unknown),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    state.mirrorList.forEach { (url, ms) ->
                        val selected = url == state.currentMirror
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    actions.onSelectManualMirror(url)
                                    showSourceDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${hostOf(url)} (${ms}ms)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Text(
                                    text = stringResource(R.string.software_update_source_selected),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

/** 主按钮文案：随下载状态机切换（与 Oolong 的 Dock 一致）。 */
@Composable
internal fun actionLabel(state: SoftwareUpdateUiState): String = when (val download = state.downloadState) {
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

/**
 * 主操作按钮：整条都是按钮，下载中按百分比从左填充。
 *
 * 填充用两层 Box 叠画（底层淡色、上层按 `fraction` 裁剪），比在按钮里塞进度条更接近
 * Oolong 的观感，也不依赖任何自定义绘制 API。
 */
@Composable
internal fun UpdateActionButton(
    text: String,
    percent: Int?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val base = if (enabled) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.surfaceVariant
    val content = if (enabled) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onSurfaceVariant
    val fraction = (percent ?: 100).coerceIn(0, 100) / 100f

    val trackColor = if (percent != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else base

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(trackColor)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (percent != null) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (percent != null) MaterialTheme.colorScheme.primary else content,
        )
    }
}
