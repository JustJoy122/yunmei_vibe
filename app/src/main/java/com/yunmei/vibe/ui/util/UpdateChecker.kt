// SPDX-License-Identifier: GPL-3.0-only
package com.yunmei.vibe.ui.util

import android.util.Log
import com.yunmei.vibe.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** 本仓库的 GitHub Releases latest 接口（正式渠道，不含 pre-release）。 */
private const val LATEST_RELEASE_API =
    "https://api.github.com/repos/JustJoy122/yunmei_vibe/releases/latest"

/** GitHub Releases 列表接口（Debug / CI 渠道，按 run_number 判新）。 */
private const val RELEASES_API =
    "https://api.github.com/repos/JustJoy122/yunmei_vibe/releases?per_page=100"

/** 测试渠道列表：取最近 30 个已发布版本，足以覆盖近期的预发布与 CI 构建。 */
private const val BETA_RELEASES_API =
    "https://api.github.com/repos/JustJoy122/yunmei_vibe/releases?per_page=30"

/** CI 渠道 tag 前缀，格式为 `ci-YYYYMMDD-<run_number>`。 */
private const val CI_TAG_PREFIX = "ci-"

/** 从 `ci-YYYYMMDD-<run_number>` 中解析 run_number。 */
private val CI_TAG_REGEX = Regex("^ci-\\d{8}-(\\d+)$")

/** 从资产名（如 `YunmeiVibe-v0.5.0-release.apk`）中解析版本名。 */
private val APK_VERSION_REGEX = Regex("v(\\d+(?:\\.\\d+)+)")

/**
 * 从发版正文解析 versionCode：兼容 `versionCode 33`、`versionCode: 33`、
 * `versionCode=33` 与全角冒号 `versionCode：33`，大小写不敏感。
 * 大小写不敏感，允许冒号/等号之间出现空格。
 */
private val BODY_VERSION_CODE_REGEX = Regex("(?i)versioncode\\s*[:：=]?\\s*(\\d+)")

/** SHA256SUMS.txt 的体积上限：正常只有几百字节，超过就当异常。 */
private const val MAX_SHA256SUMS_BYTES = 64L * 1024

/** 从资产文件名解析 versionCode：约定写法 `-vc34` / `_versionCode-34`。 */
private val ASSET_VERSION_CODE_REGEX = Regex("(?i)(?:versioncode|vc)[-_]?(\\d+)")

/** `.apk.sha256` 资产里的十六进制摘要。 */
private val SHA256_REGEX = Regex("([a-fA-F0-9]{64})")

private const val TAG = "YunMeiUpdate"

private val updateHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
}

/**
 * 检查是否存在更新的构建版本。
 *
 * - **Release 构建**：走 [checkReleaseChannel]（GitHub Releases latest），只认正式 release APK；
 * - **Debug 构建**：走 [checkDebugChannel]，比较远端 `ci-*` 标签的 run_number 与本地
 *   `BuildConfig.BUILD_STAMP`（CI 通过 `-PbuildStamp` 注入），远端更大才提示更新。
 */
fun checkNewVersion(channel: String = UpdateChannel.STABLE): LatestVersionInfo =
    if (channel == UpdateChannel.BETA) checkBetaChannel() else checkReleaseChannel()

/**
 * 正式渠道：请求 GitHub Releases latest，遍历 assets，只认正式 release APK（跳过 debug 产物）。
 *
 * 版本比较优先用 versionCode（发版正文或资产名解析），解析不到时退回版本名字符串比较。
 */
private fun checkReleaseChannel(): LatestVersionInfo {
    val empty = LatestVersionInfo()
    return runCatching {
        updateHttpClient.newCall(Request.Builder().url(LATEST_RELEASE_API).build())
            .execute()
            .use { response ->
                if (!response.isSuccessful) return@use empty
                val body = response.body.string()
                if (body.isBlank()) return@use empty

                val json = JSONObject(body)
                val changelog = json.optString("body")
                val assets = json.optJSONArray("assets") ?: return@use empty
                val bodyVersionCode = parseVersionCode(body)

                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.getString("name")
                    if (!name.endsWith(".apk", ignoreCase = true)) continue
                    if (!name.contains("release", ignoreCase = true)) continue

                    val versionName = APK_VERSION_REGEX.find(name)?.groupValues?.getOrNull(1) ?: continue
                    val versionCode = parseVersionCode(name).takeIf { it > 0 } ?: bodyVersionCode

                    if (!isNewer(versionCode, versionName)) continue

                    return@use LatestVersionInfo(
                        versionName = versionName,
                        downloadUrl = asset.getString("browser_download_url"),
                        changelog = changelog,
                        versionCode = versionCode,
                        sha256 = fetchSha256(assets, name),
                        size = asset.optLong("size", 0L),
                        sha256sums = fetchSha256Sums(assets),
            publishedAt = json.optString("published_at"),
                    )
                }
                empty
            }
    }.getOrDefault(empty)
}

/**
 * 远端版本是否比本地新：有 versionCode 时只比 versionCode，否则退回版本名比较。
 */
private fun isNewer(remoteCode: Int, remoteName: String): Boolean {
    if (remoteCode > 0) return remoteCode > BuildConfig.VERSION_CODE
    return compareVersion(remoteName, BuildConfig.VERSION_NAME) > 0
}

/** 解析 versionCode；解析不到返回 0。 */
private fun parseVersionCode(text: String): Int =
    BODY_VERSION_CODE_REGEX.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        ?: ASSET_VERSION_CODE_REGEX.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        ?: 0

/**
 * 拉取同名 `*.apk.sha256` 资产的摘要。发版时不产出该资产就返回空串，
 * 下载后只做包名与 versionCode 校验。
 */
private fun fetchSha256(assets: JSONArray, apkName: String): String {
    val expected = "$apkName.sha256"
    for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        if (!asset.optString("name").equals(expected, ignoreCase = true)) continue
        return runCatching {
            updateHttpClient.newCall(Request.Builder().url(asset.getString("browser_download_url")).build())
                .execute()
                .use { response ->
                    if (!response.isSuccessful) return@use ""
                    val text = response.body.string()
                    SHA256_REGEX.find(text)?.groupValues?.getOrNull(1).orEmpty().lowercase()
                }
        }.onFailure { Log.i(TAG, "读取 sha256 资产失败：${it.message}") }.getOrDefault("")
    }
    return ""
}

/**
 * 拉取发版附带的 `SHA256SUMS.txt` 原文（体积很小，最多读 64 KB）。
 *
 * 注意：这份记录必须从官方地址取，不能走镜像，否则「镜像篡改 APK + 篡改摘要」就能自洽。
 */
private fun fetchSha256Sums(assets: JSONArray): String {
    for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        val name = asset.optString("name")
        val normalized = name.lowercase().replace("-", "").replace("_", "")
        if (normalized != "sha256sums.txt" && normalized != "sha256sums") continue
        return runCatching {
            updateHttpClient.newCall(Request.Builder().url(asset.getString("browser_download_url")).build())
                .execute()
                .use { response ->
                    if (!response.isSuccessful) return@use ""
                    val body = response.body
                    // 这个文件只有几百字节：固定读 64 KB 会抛 EOFException，必须整读。
                    if (body.contentLength() > MAX_SHA256SUMS_BYTES) return@use ""
                    body.string()
                }
        }.onFailure { Log.i(TAG, "读取 SHA256SUMS 失败：${it.message}") }.getOrDefault("")
    }
    return ""
}

/** 更新通道常量：`stable` 只看正式版，`beta` 看预发布（含 CI 构建）。 */
object UpdateChannel {
    const val STABLE = "stable"
    const val BETA = "beta"

    /** 合法取值，顺序即设置页下拉里的顺序。 */
    val KEYS = listOf(STABLE, BETA)

    /** 把偏好里的字符串校正成合法通道；空值或未知值回退正式版。 */
    fun of(pref: String?): String = if (pref != null && pref in KEYS) pref else STABLE
}

/**
 * 测试渠道：请求 Releases 列表，只保留 pre-release（含 `ci-*`）里最新的一条。
 *
 * 判新规则依次为：发版正文/资产名解析出的 versionCode → 资产版本名 → CI run_number
 * （与本地 [BuildConfig.BUILD_STAMP] 比较）。三者都拿不到时视为不更新。
 */
private fun checkBetaChannel(): LatestVersionInfo {
    val empty = LatestVersionInfo()
    val localStamp = BuildConfig.BUILD_STAMP.toIntOrNull() ?: 0
    val keyword = if (BuildConfig.DEBUG) "debug" else "release"

    return runCatching {
        updateHttpClient.newCall(Request.Builder().url(BETA_RELEASES_API).build())
            .execute()
            .use { response ->
                if (!response.isSuccessful) return@use empty
                val body = response.body.string()
                if (body.isBlank()) return@use empty

                val releases = JSONArray(body)
                var bestRank = -1L
                var best = empty

                for (i in 0 until releases.length()) {
                    val release = releases.optJSONObject(i) ?: continue
                    val tag = release.optString("tag_name")
                    val isPrerelease = release.optBoolean("prerelease", false) || tag.startsWith(CI_TAG_PREFIX)
                    if (!isPrerelease) continue

                    val assets = release.optJSONArray("assets") ?: continue
                    val asset = findChannelApk(release, keyword) ?: findAnyApk(release) ?: continue
                    val assetName = asset.optString("name")
                    val releaseBody = release.optString("body")

                    val versionCode = parseVersionCode(assetName).takeIf { it > 0 }
                        ?: parseVersionCode(releaseBody)
                    val versionName = APK_VERSION_REGEX.find(assetName)
                        ?.groupValues
                        ?.getOrNull(1)
                        .orEmpty()
                    val runNumber = CI_TAG_REGEX.find(tag)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0

                    val newer = when {
                        versionCode > 0 -> versionCode > BuildConfig.VERSION_CODE
                        versionName.isNotBlank() ->
                            compareVersion(versionName, BuildConfig.VERSION_NAME) > 0
                        runNumber > 0 -> runNumber > localStamp
                        else -> false
                    }
                    if (!newer) continue

                    val rank = versionCode.toLong() * 100_000L + runNumber
                    if (rank <= bestRank) continue
                    bestRank = rank
                    best = LatestVersionInfo(
                        versionName = when {
                            versionName.isNotBlank() -> versionName
                            runNumber > 0 -> "CI #$runNumber"
                            else -> tag
                        },
                        downloadUrl = asset.optString("browser_download_url"),
                        changelog = releaseBody,
                        versionCode = versionCode,
                        sha256 = fetchSha256(assets, assetName),
                        size = asset.optLong("size", 0L),
                        sha256sums = fetchSha256Sums(assets),
                        publishedAt = release.optString("published_at"),
                    )
                }
                best
            }
    }.getOrDefault(empty)
}

/** 在 release 的资产里取第一个 APK（测试渠道兜底：产物可能不带 debug/release 字样）。 */
private fun findAnyApk(release: JSONObject): JSONObject? {
    val assets = release.optJSONArray("assets") ?: return null
    for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        if (asset.optString("name").endsWith(".apk", ignoreCase = true)) return asset
    }
    return null
}

/**
 * Debug / CI 渠道：请求 Releases 列表，取 run_number 最大的 `ci-*` Pre-release，
 * 与本地的 `BuildConfig.BUILD_STAMP` 比较，远端 run_number 更大才提示更新。
 */
private fun checkDebugChannel(): LatestVersionInfo {
    val empty = LatestVersionInfo()
    val localStamp = BuildConfig.BUILD_STAMP.toIntOrNull() ?: 0

    return runCatching {
        updateHttpClient.newCall(Request.Builder().url(RELEASES_API).build())
            .execute()
            .use { response ->
                if (!response.isSuccessful) return@use empty
                val body = response.body.string()
                if (body.isBlank()) return@use empty

                val releases = JSONArray(body)
                var bestRun = localStamp
                var best = empty

                for (i in 0 until releases.length()) {
                    val release = releases.optJSONObject(i) ?: continue
                    val tag = release.optString("tag_name")
                    if (!tag.startsWith(CI_TAG_PREFIX)) continue

                    val runNumber = CI_TAG_REGEX.find(tag)
                        ?.groupValues
                        ?.getOrNull(1)
                        ?.toIntOrNull()
                        ?: continue
                    if (runNumber <= bestRun) continue

                    val asset = findChannelApk(release, keyword = "debug") ?: continue
                    val versionName = APK_VERSION_REGEX
                        .find(asset.optString("name"))
                        ?.groupValues
                        ?.getOrNull(1)
                        .orEmpty()

                    bestRun = runNumber
                    best = LatestVersionInfo(
                        versionName = if (versionName.isBlank()) {
                            "CI #$runNumber"
                        } else {
                            "$versionName (CI #$runNumber)"
                        },
                        downloadUrl = asset.optString("browser_download_url"),
                        changelog = release.optString("body"),
                        size = asset.optLong("size", 0L),
                    )
                }
                best
            }
    }.getOrDefault(empty)
}

/** 在 release 的资产中查找包含指定关键字的 APK（CI 渠道产物名含 `debug`）。 */
private fun findChannelApk(release: JSONObject, keyword: String): JSONObject? {
    val assets = release.optJSONArray("assets") ?: return null
    for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        val name = asset.optString("name")
        if (!name.endsWith(".apk", ignoreCase = true)) continue
        if (!name.contains(keyword, ignoreCase = true)) continue
        return asset
    }
    return null
}

/** 语义化版本比较：a > b 时返回正数。 */
private fun compareVersion(a: String, b: String): Int {
    val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
    val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val diff = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
        if (diff != 0) return diff
    }
    return 0
}
