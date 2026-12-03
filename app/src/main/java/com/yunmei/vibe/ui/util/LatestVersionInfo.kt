package com.yunmei.vibe.ui.util

/**
 * 远端最新 Release 版本信息。
 *
 * [versionCode] 是首选比较依据：GitHub Releases API 本身不提供 APK 的 versionCode，
 * 由发版正文（如 `versionCode: 34`）或资产文件名（如 `-vc34`）解析得到；解析不到时为 0，
 * 此时退回 [versionName] 的语义化比较。
 *
 * [sha256] / [size] 用于下载后的完整性校验。GitHub API 的资产对象只有 [size]，
 * [sha256] 需要同目录下的 `*.apk.sha256` 资产，拿不到时留空，仅做包名与版本校验。
 */
data class LatestVersionInfo(
    val versionName: String = "",
    val downloadUrl: String = "",
    val changelog: String = "",
    val versionCode: Int = 0,
    val sha256: String = "",
    val size: Long = 0,
    /** Release 附带的 `SHA256SUMS.txt` 原文；拿不到时为空，校验按 [sha256] 走。 */
    val sha256sums: String = "",
    /** Release 的发布时间（ISO 字符串），拿不到时为空。 */
    val publishedAt: String = "",
) {
    /** 是否存在可用更新（版本名或版本码非空即视为有更新）。 */
    val hasUpdate: Boolean get() = versionName.isNotBlank() || versionCode > 0
}
