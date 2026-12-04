package com.yunmei.vibe.ui.screen.softwareupdate

import androidx.compose.runtime.Immutable
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.UpdateChannel
import com.yunmei.vibe.ui.util.UpdateDownloadState

/**
 * 更新说明里的一个分组（「添加」「更改」「修复」「移除」）。
 *
 * 直接从 Release 正文解析：`### 添加` / `## 修复` / `**更改**` 视作组名，
 * 紧随其后的 `- 条目` 视作组内项；解析不出分组时整段作为一组「更新内容」。
 */
@Immutable
data class ChangelogGroup(
    val title: String,
    val items: List<String>,
)

/**
 * 「软件更新」二级页状态。
 *
 * 下载进度不自己算，直接持有 [UpdateDownloadState]：下载、校验、安装是三个独立阶段，
 * 界面按状态渲染即可，避免 ViewModel 和 UI 各维护一份百分比。
 */
@Immutable
data class SoftwareUpdateUiState(
    /** 正在请求 GitHub Releases。 */
    val isChecking: Boolean = false,
    /** 远端存在比当前更新的版本。 */
    val hasUpdate: Boolean = false,
    /** 远端版本信息（`hasUpdate` 为 false 时也可能有值，用于展示「已是最新」）。 */
    val latestVersionInfo: LatestVersionInfo? = null,
    /** 下载 / 校验 / 就绪 / 失败。 */
    val downloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    /** 自动挑最快源；关闭后使用 [selectedManualMirror]。 */
    val isAutoMirror: Boolean = true,
    /** 正在并发测速。 */
    val isProbing: Boolean = false,
    /** 测速结果，按耗时升序；元素为「完整下载 URL to 毫秒」。 */
    val mirrorList: List<Pair<String, Long>> = emptyList(),
    /** 手动选择的下载源（完整 URL）。 */
    val selectedManualMirror: String? = null,
    val probeAt: Long = 0L,
    /** 一次性提示（允许未知来源、测速失败等）。 */
    val message: String? = null,
    /** 启动应用时是否自动检查更新。 */
    val autoCheckUpdate: Boolean = true,
    /** 更新通道：`UpdateChannel.STABLE` 或 `UpdateChannel.BETA`。 */
    val channel: String = UpdateChannel.STABLE,
) {
    val fastestMirror: String? get() = mirrorList.firstOrNull()?.first
    val fastestLatencyMs: Long? get() = mirrorList.firstOrNull()?.second

    /** 当前实际会用的下载地址：自动取最快，手动取选中项。 */
    val currentMirror: String? get() = if (isAutoMirror) fastestMirror else selectedManualMirror

    val downloadPercent: Int? get() = (downloadState as? UpdateDownloadState.Downloading)?.percent

    val isBusy: Boolean
        get() = downloadState is UpdateDownloadState.Downloading || downloadState is UpdateDownloadState.Verifying

    val changelogGroups: List<ChangelogGroup>
        get() = parseChangelog(latestVersionInfo?.changelog.orEmpty())
}

/** 页面回调；两套主题共用。 */
@Immutable
data class SoftwareUpdateActions(
    val onBack: () -> Unit,
    val onCheck: () -> Unit,
    val onToggleAutoMirror: (Boolean) -> Unit,
    val onSelectManualMirror: (String) -> Unit,
    val onRefreshMirrors: () -> Unit,
    val onDownload: () -> Unit,
    val onInstall: () -> Unit,
    val onSkipVersion: () -> Unit,
    val onToggleAutoCheck: (Boolean) -> Unit,
    val onSelectChannel: (Int) -> Unit,
)

/** 通道在设置页下拉里的序号：0＝正式版，1＝测试版。 */
@get:JvmName("channelIndex")
val SoftwareUpdateUiState.channelIndex: Int
    get() = if (channel == UpdateChannel.BETA) 1 else 0

/** 只取 host 显示，URL 太长会把一行撑爆。 */
internal fun hostOf(url: String): String =
    runCatching { java.net.URI(url).host }.getOrNull()?.takeIf { it.isNotBlank() } ?: url

private val GROUP_HEADER = Regex("^\\s*(?:#{2,}\\s*|\\*\\*)(.+?)(?:\\*\\*)?\\s*$")
private val LIST_ITEM = Regex("^\\s*[-*]\\s+(.+)$")

/**
 * 解析 Release 正文里的分组条目。
 *
 * GitHub 的正文常带 `- 条目` 与 `### 组名` 两种行，其余（空行、说明段）直接忽略；
 * 一条分组都解析不出时，把非空行整体塞进「更新内容」，避免页面空白。
 */
internal fun parseChangelog(text: String): List<ChangelogGroup> {
    if (text.isBlank()) return emptyList()
    val groups = mutableListOf<ChangelogGroup>()
    var title = "更新内容"
    var items = mutableListOf<String>()

    fun flush() {
        if (items.isNotEmpty()) {
            groups += ChangelogGroup(title, items.toList())
            items = mutableListOf()
        }
    }

    text.lineSequence().forEach { raw ->
        val line = raw.trim()
        if (line.isEmpty()) return@forEach
        val item = LIST_ITEM.find(line)?.groupValues?.getOrNull(1)?.trim()
        if (!item.isNullOrBlank()) {
            items += item
            return@forEach
        }
        val header = GROUP_HEADER.find(line)?.groupValues?.getOrNull(1)?.trim()
        if (!header.isNullOrBlank() && !header.startsWith("Full changelog")) {
            flush()
            title = header
        }
    }
    flush()
    return groups
}
