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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Text as M3Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.R
import com.yunmei.vibe.YunMeiApp
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.util.BlurredBar
import com.yunmei.vibe.ui.util.UpdateDownloadState
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 「软件更新」二级页（Miuix）。
 *
 * 与 Material 版共用同一分区：居中展示区 → 更新日志卡 → 单个设置卡组 → 跳过入口 → 底部主按钮。
 * 不展示 versionCode、构建渠道等实现细节。
 */
@Composable
internal fun SoftwareUpdateMiuix(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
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
                                contentDescription = stringResource(R.string.lock_detail_back),
                                tint = colorScheme.onBackground,
                            )
                        }
                    },
                )
            }
        },
        popupHost = { },
        bottomBar = { BottomActionBar(state = state, actions = actions) },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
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
                Spacer(modifier = Modifier.height(12.dp))
                ShowcaseBlock(state = state)
                Spacer(modifier = Modifier.height(12.dp))

                if (state.hasUpdate && info != null) {
                    ChangelogCard(
                        versionName = info.versionName,
                        sizeBytes = info.size,
                        publishedAt = info.publishedAt,
                        groups = state.changelogGroups,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                SettingsCard(
                    state = state,
                    actions = actions,
                    onOpenSource = { showSourceDialog = true },
                )

                if (state.hasUpdate) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        TextButton(
                            text = stringResource(R.string.update_skip_version),
                            onClick = actions.onSkipVersion,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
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

/** 展示区：图标、应用名、版本与状态，不入卡片。 */
@Composable
private fun ShowcaseBlock(state: SoftwareUpdateUiState) {
    val info = state.latestVersionInfo
    val status = when {
        state.isChecking -> stringResource(R.string.software_update_checking)
        state.hasUpdate && info != null ->
            stringResource(R.string.update_available_title) + " " + info.versionName
        info != null -> stringResource(R.string.software_update_latest)
        else -> stringResource(R.string.software_update_status_idle)
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(88.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        M3Text(
            text = stringResource(R.string.app_name),
            color = colorScheme.onBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        M3Text(
            text = stringResource(R.string.software_update_current_version_label) +
                "：" + BuildConfig.VERSION_NAME,
            color = colorScheme.onSurfaceVariantSummary,
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        M3Text(
            text = status,
            color = if (state.hasUpdate) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
            fontSize = 14.sp,
        )
    }
}

/** 更新日志卡：首行版本号 +「大小 · 日期」，其后分组列条目。 */
@Composable
private fun ChangelogCard(
    versionName: String,
    sizeBytes: Long,
    publishedAt: String,
    groups: List<ChangelogGroup>,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                M3Text(
                    text = versionName,
                    color = colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                M3Text(
                    text = buildMeta(sizeBytes, publishedAt),
                    color = colorScheme.onSurfaceVariantSummary,
                    fontSize = 11.sp,
                )
            }

            if (groups.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                M3Text(
                    text = stringResource(R.string.software_update_changelog_empty),
                    color = colorScheme.onSurfaceVariantSummary,
                    fontSize = 12.sp,
                )
            } else {
                groups.forEach { group ->
                    M3Text(
                        text = group.title,
                        color = colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    )
                    group.items.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            M3Text(
                                text = "·",
                                color = colorScheme.onSurfaceVariantSummary,
                                fontSize = 12.sp,
                                modifier = Modifier.width(12.dp),
                            )
                            M3Text(
                                text = item,
                                color = colorScheme.onSurfaceVariantSummary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 设置卡组：自动检查 / 更新通道 / 下载源。 */
@Composable
private fun SettingsCard(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
    onOpenSource: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        SwitchPreference(
            title = stringResource(R.string.software_update_auto_check),
            summary = stringResource(R.string.software_update_auto_check_summary),
            startAction = {
                Icon(
                    Icons.Rounded.Update,
                    contentDescription = null,
                )
            },
            checked = state.autoCheckUpdate,
            onCheckedChange = actions.onToggleAutoCheck,
        )
        OverlayDropdownPreference(
            title = stringResource(R.string.software_update_channel),
            startAction = {
                Icon(
                    Icons.Rounded.SwapVert,
                    contentDescription = null,
                )
            },
            summary = stringResource(R.string.software_update_channel_summary),
            items = listOf(
                stringResource(R.string.software_update_channel_stable),
                stringResource(R.string.software_update_channel_beta),
            ),
            selectedIndex = state.channelIndex,
            onSelectedIndexChange = actions.onSelectChannel,
        )
        ArrowPreference(
            title = stringResource(R.string.software_update_source_title),
            summary = sourceSummary(state),
            startAction = {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = null,
                )
            },
            onClick = onOpenSource,
        )
    }
}

/** 选源弹窗：自动开关 + 重新测速 + 节点列表。 */
@Composable
private fun SourceDialog(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
    onDismiss: () -> Unit,
) {
    WindowDialog(
        show = true,
        title = stringResource(R.string.software_update_choose_source),
        onDismissRequest = onDismiss,
        content = {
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
                        M3Text(
                            text = stringResource(R.string.software_update_auto_mirror),
                            color = colorScheme.onSurface,
                            fontSize = 14.sp,
                        )
                        M3Text(
                            text = stringResource(R.string.software_update_auto_mirror_summary),
                            color = colorScheme.onSurfaceVariantSummary,
                            fontSize = 12.sp,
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
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !state.isProbing) { actions.onRefreshMirrors() }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    M3Text(
                        text = if (state.isProbing) {
                            stringResource(R.string.software_update_probing)
                        } else {
                            stringResource(R.string.software_update_refresh_speed)
                        },
                        color = colorScheme.primary,
                        fontSize = 14.sp,
                    )
                }

                if (state.mirrorList.isEmpty()) {
                    M3Text(
                        text = stringResource(R.string.software_update_source_unknown),
                        color = colorScheme.onSurfaceVariantSummary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
                state.mirrorList.forEach { (url, latency) ->
                    val selected = state.currentMirror == url
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { actions.onSelectManualMirror(url) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        M3Text(
                            text = hostOf(url),
                            color = colorScheme.onSurface,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                        )
                        M3Text(
                            text = "$latency ms",
                            color = colorScheme.onSurfaceVariantSummary,
                            fontSize = 11.sp,
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        text = stringResource(R.string.close),
                        onClick = onDismiss,
                    )
                }
            }
        },
    )
}

/** 底部主操作区。 */
@Composable
private fun BottomActionBar(
    state: SoftwareUpdateUiState,
    actions: SoftwareUpdateActions,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        state.message?.let { message ->
            M3Text(
                text = message,
                color = colorScheme.error,
                fontSize = 12.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        UpdateActionButtonMiuix(
            text = actionLabel(state),
            percent = state.downloadPercent ?: 0,
            enabled = !state.isBusy,
            onClick = {
                when (state.downloadState) {
                    is UpdateDownloadState.Ready -> actions.onInstall()
                    is UpdateDownloadState.Failed -> actions.onDownload()
                    UpdateDownloadState.Idle ->
                        if (state.hasUpdate) actions.onDownload() else actions.onCheck()
                    else -> Unit
                }
            },
        )
    }
}

@Composable
private fun UpdateActionButtonMiuix(
    text: String,
    percent: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.primary.copy(alpha = 0.15f), shape),
        )
        if (percent > 0) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(percent / 100f)
                        .fillMaxHeight()
                        .background(colorScheme.primary, shape),
                ) {}
            }
        }
        M3Text(
            text = text,
            color = if (percent > 0) colorScheme.onPrimary else colorScheme.onSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun buildMeta(sizeBytes: Long, publishedAt: String): String {
    val parts = buildList {
        if (sizeBytes > 0L) add(Formatter.formatShortFileSize(YunMeiApp.app, sizeBytes))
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
