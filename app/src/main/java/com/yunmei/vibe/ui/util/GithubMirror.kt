package com.yunmei.vibe.ui.util

import java.net.URI
import android.util.Log
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * GitHub 下载镜像。
 *
 * 只改写「下载」用的 URL，不改写 API：`api.github.com` 不在白名单里，
 * 更新检查永远直连（镜像站普遍不代理 API）。
 *
 * 镜像站是第三方，存在返回被替换文件的可能性，所以下载完成后必须用
 * SHA-256 对官方记录做校验，见 [ApkDownloader]。
 */
object GithubMirror {
    /** 自动：用测速里最快的一条（云析）。 */
    const val PREF_AUTO = "auto"

    /** 官方直连，不使用任何镜像。 */
    const val PREF_DIRECT = "direct"

    /** 其它镜像：用列表里最后一条作为备选。 */
    const val PREF_OTHER = "other"

    data class Mirror(val key: String, val prefix: String, val label: String)

    /**
     * 前缀镜像列表，拼法是「前缀 + 原 URL」，顺序即备用顺序。
     *
     * 前 9 条来自 githup 项目的已验证列表（`DownloadChannels.java`），
     * 最后一条是同一项目里的候选通道，只在前面几条都不通时才有意义。
     */
    val MIRRORS: List<Mirror> = listOf(
        Mirror("cdn_gh_proxy_org", "https://cdn.gh-proxy.org/", "云析"),
        Mirror("gh_proxy_com", "https://gh-proxy.com/", "gh-proxy.com"),
        Mirror("gh_llkk_cc", "https://gh.llkk.cc/", "gh.llkk.cc"),
        Mirror("cors_isteed_cc", "https://cors.isteed.cc/", "cors.isteed.cc"),
        Mirror("gh_proxy_at9_net", "https://gh-proxy.at9.net/", "gh-proxy.at9.net"),
        Mirror("gh_noki_icu", "https://gh.noki.icu/", "gh.noki.icu"),
        Mirror("ghfile_geekertao_top", "https://ghfile.geekertao.top/", "ghfile.geekertao.top"),
        Mirror("ghproxy_net", "https://ghproxy.net/", "ghproxy.net"),
        Mirror("ghfast_top", "https://ghfast.top/", "ghfast.top"),
        Mirror("gh_ddlc_top", "https://gh.ddlc.top/", "gh.ddlc.top（候选）"),
    )

    /** 允许被镜像改写的 host；`api.github.com` 永远不在其中。 */
    private val ALLOWED_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "raw.githubusercontent.com",
        "codeload.github.com",
    )

    /** 下拉框顺序：自动 / 官方直连 / 其它镜像。 */
    val PREF_KEYS: List<String> = listOf(PREF_AUTO, PREF_DIRECT, PREF_OTHER)

    fun indexOf(pref: String): Int = PREF_KEYS.indexOf(pref).coerceAtLeast(0)

    fun prefAt(index: Int): String = PREF_KEYS.getOrElse(index) { PREF_AUTO }

    /** 偏好值 -> 镜像；[PREF_DIRECT] 返回 null。 */
    fun mirrorOf(pref: String): Mirror? = when (pref) {
        PREF_DIRECT -> null
        PREF_OTHER -> MIRRORS.last()
        PREF_AUTO -> MIRRORS.first()
        else -> MIRRORS.firstOrNull { it.key == pref } ?: MIRRORS.first()
    }

    /**
     * 给下载地址套上镜像前缀。
     *
     * - 非白名单 host（例如已经拼好前缀的地址、`api.github.com`）原样返回；
     * - [PREF_DIRECT] 原样返回；
     * - 其它情况返回「前缀 + 原 URL」，不做任何路径改写。
     */
    fun resolve(url: String, pref: String = PREF_AUTO): String {
        if (url.isBlank()) return url
        val host = runCatching { URI(url).host?.lowercase() }.getOrNull() ?: return url
        val mirror = mirrorOf(pref) ?: return url
        if (host !in ALLOWED_HOSTS) return url
        if (url.startsWith(mirror.prefix)) return url
        return mirror.prefix + url
    }

    /** 测速单条源的最长等待；超过即视为不可用。 */
    private const val PROBE_TIMEOUT_MS = 1_500L

    /** 没有下载地址时的探测目标：一个稳定存在的公开仓库地址。 */
    private const val PROBE_TARGET = "https://github.com/JustJoy122/yunmei_vibe/releases/latest"

    /**
     * 探针客户端：只有测速用它，超时略大于 [PROBE_TIMEOUT_MS]，
     * 免得协程超时和 OkHttp 超时同时触发、把异常吞在两层里。
     */
    private val probeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(PROBE_TIMEOUT_MS + 300, TimeUnit.MILLISECONDS)
            .readTimeout(PROBE_TIMEOUT_MS + 300, TimeUnit.MILLISECONDS)
            .callTimeout(PROBE_TIMEOUT_MS + 300, TimeUnit.MILLISECONDS)
            .build()
    }

    /**
     * 并发探测所有镜像（含官方直连），按耗时升序返回「完整 URL to 毫秒」。
     *
     * 请求形态：`HEAD`，失败再退一次 `GET` + `Range: bytes=0-100`——
     * 有的镜像不实现 HEAD，直接判死会误杀一条能用的源。
     * 只测「能不能在 1.5 秒内拿到响应头」，不下载正文，也不改写缓存。
     */
    suspend fun probeMirrors(originalUrl: String): List<Pair<String, Long>> = withContext(Dispatchers.IO) {
        // 还没有可下载的资产时（用户只是点「重新测速」），用一个固定的 GitHub 地址
        // 代替，保证镜像仍然可比较；它走白名单里的 github.com，拼前缀是合法的。
        val target = originalUrl.ifBlank { PROBE_TARGET }
        val candidates = buildList {
            add(PREF_DIRECT to target)
            MIRRORS.forEach { add(it.key to resolve(target, it.key)) }
        }.distinctBy { it.second }

        coroutineScope {
            candidates.map { (_, url) ->
                async {
                    val millis = measure(url)
                    if (millis == null) null else url to millis
                }
            }.awaitAll().filterNotNull().sortedBy { it.second }
        }
    }

    /** 单条源的耗时；超时或任何异常都返回 null。 */
    private suspend fun measure(url: String): Long? = withTimeoutOrNull(PROBE_TIMEOUT_MS) {
        val started = System.nanoTime()
        val ok = runCatching {
            probeClient.newCall(headRequest(url)).execute().use { it.isSuccessful || it.code in 200..399 }
        }.getOrDefault(false) || runCatching {
            probeClient.newCall(rangeRequest(url)).execute().use { it.isSuccessful || it.code in 200..399 }
        }.getOrDefault(false)
        if (!ok) return@withTimeoutOrNull null
        ((System.nanoTime() - started) / 1_000_000L).coerceAtLeast(1L)
    }

    private fun headRequest(url: String): Request = Request.Builder().url(url).head().build()

    private fun rangeRequest(url: String): Request =
        Request.Builder().url(url).header("Range", "bytes=0-100").get().build()
}
