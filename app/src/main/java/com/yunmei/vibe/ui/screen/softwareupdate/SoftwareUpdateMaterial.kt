package com.yunmei.vibe.ui.screen.softwareupdate

import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.SwapVert
import androidx.compose.material.icons.twotone.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import com.yunmei.vibe.ui.component.material.SegmentedDropdownItem
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import com.yunmei.vibe.ui.component.material.SegmentedSwitchItem
import com.yunmei.vibe.ui.util.UpdateChannel
import com.yunmei.vibe.ui.util.UpdateDownloadState

/**
 * 「软件更新」二级页（Material）。
 *
 * 结构照 Oolong 的克制版式：居中展示区 → 更新日志卡 → 单个设置卡组 → 跳过入口 → 底部主按钮。
 * 不展示 versionCode、构建渠道等实现细节。
 */
@Composable
internal fun SoftwareUpdateMaterial(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val info = state.latestVersionInfo
    var showSourceDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings_software_update)) },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.lock_detail_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                ),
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
                ) {
                    state.message?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    UpdateActionButton(
                        text = actionLabel(state),
                        percent = state.downloadPercent ?: 0,
                        enabled = !state.isBusy,
                        onClick = { updateAction(state, actions) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // 展示区：图标、应用名、版本、状态
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(88.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.software_update_current_version_label) +
                    "：" + BuildConfig.VERSION_NAME,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))

            val status = when {
                state.isChecking -> stringResource(R.string.software_update_checking)
                state.hasUpdate && info != null ->
                    stringResource(R.string.update_available_title) + " " + info.versionName
                info != null -> stringResource(R.string.software_update_latest)
                else -> stringResource(R.string.software_update_status_idle)
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.hasUpdate) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (state.hasUpdate && info != null) {
                ChangelogCard(
                    versionName = info.versionName,
                    sizeBytes = info.size,
                    publishedAt = info.publishedAt,
                    groups = state.changelogGroups,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            SettingsCard(
                state = state,
                actions = actions,
                onOpenSource = { showSourceDialog = true },
            )

            if (state.hasUpdate) {
                TextButton(onClick = actions.onSkipVersion) {
                    Text(stringResource(R.string.update_skip_version))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSourceDialog) {
        SourceDialog(
            state = state,
            actions = actions,
            onDismiss = { showSourceDialog = false },
        )
    }
}

/** 更新日志卡片：第一行「版本号 ｜ 大小 · 日期」，其后按分组列条目。 */
@Composable
private fun ChangelogCard(
    versionName: String,
    sizeBytes: Long,
    publishedAt: String,
    groups: List<ChangelogGroup>,
) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceBright,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = versionName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = buildMeta(context, sizeBytes, publishedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (groups.isEmpty()) {
                Text(
                    text = stringResource(R.string.software_update_changelog_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                groups.forEach { group ->
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    )
                    group.items.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(12.dp),
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 设置卡组：自动检查 / 更新通道 / 下载源，三行，不再拆卡。 */
@Composable
private fun SettingsCard(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
    onOpenSource: () -> Unit,
) {
    val channelLabels = listOf(
        stringResource(R.string.software_update_channel_stable),
        stringResource(R.string.software_update_channel_beta),
    )

    SegmentedColumn(
        title = stringResource(R.string.software_update_settings),
        content = listOf(
            {
                SegmentedSwitchItem(
                    icon = Icons.TwoTone.Update,
                    title = stringResource(R.string.software_update_auto_check),
                    summary = stringResource(R.string.software_update_auto_check_summary),
                    checked = state.autoCheckUpdate,
                    onCheckedChange = actions.onToggleAutoCheck,
                )
            },
            {
                SegmentedDropdownItem(
                    icon = Icons.TwoTone.SwapVert,
                    title = stringResource(R.string.software_update_channel),
                    summary = stringResource(R.string.software_update_channel_summary),
                    items = channelLabels,
                    selectedIndex = state.channelIndex,
                    onItemSelected = actions.onSelectChannel,
                )
            },
            {
                SegmentedListItem(
                    onClick = onOpenSource,
                    headlineContent = { Text(stringResource(R.string.software_update_source_title)) },
                    supportingContent = { Text(sourceSummary(state)) },
                    leadingContent = { Icon(Icons.TwoTone.Download, contentDescription = null) },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    },
                )
            },
        ),
    )
}

/** 选源弹窗：自动开关、重新测速、节点列表都收在这里。 */
@Composable
private fun SourceDialog(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.software_update_choose_source)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
            ) {
                // 首次打开弹窗时没有任何数据，直接补一次测速。
                LaunchedEffect(Unit) {
                    if (state.mirrorList.isEmpty() && !state.isProbing) {
                        actions.onRefreshMirrors()
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.software_update_auto_mirror),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.software_update_auto_mirror_summary),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.isAutoMirror,
                        onCheckedChange = actions.onToggleAutoMirror,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable(enabled = !state.isProbing) { actions.onRefreshMirrors() }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.isProbing) {
                            stringResource(R.string.software_update_probing)
                        } else {
                            stringResource(R.string.software_update_refresh_speed)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                if (state.mirrorList.isEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.software_update_source_unknown),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    state.mirrorList.forEach { (url, latency) ->
                        val selected = state.currentMirror == url
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { actions.onSelectManualMirror(url) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = hostOf(url),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "$latency ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}

private fun buildMeta(context: android.content.Context, sizeBytes: Long, publishedAt: String): String {
    val parts = buildList {
        if (sizeBytes > 0L) add(Formatter.formatShortFileSize(context, sizeBytes))
        if (publishedAt.isNotBlank()) add(publishedAt.take(10))
    }
    return parts.joinToString(" · ")
}

@Composable
private fun sourceSummary(state: SoftwareUpdateUiState): String {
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
internal fun actionLabel(state: SoftwareUpdateUiState): String = when (state.downloadState) {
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

private fun updateAction(state: SoftwareUpdateUiState, actions: SoftwareUpdateActions) {
    when (state.downloadState) {
        is UpdateDownloadState.Ready -> actions.onInstall()
        is UpdateDownloadState.Failed -> actions.onDownload()
        UpdateDownloadState.Idle -> if (state.hasUpdate) actions.onDownload() else actions.onCheck()
        else -> Unit
    }
}

/** 胶囊主按钮：下载中按比例填充，文字居中。 */
@Composable
internal fun UpdateActionButton(
    text: String,
    percent: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val track = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    val fill = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(50)

    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = track, shape = shape) {}
        if (percent > 0) {
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(percent / 100f).fillMaxSize(),
                    color = fill,
                    shape = shape,
                ) {}
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (percent > 0) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
