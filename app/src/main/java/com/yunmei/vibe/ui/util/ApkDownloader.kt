package com.yunmei.vibe.ui.util

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.data.preferences.SettingsPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/**
 * 应用内更新的下载状态。
 *
 * 下载、校验、安装是三个独立阶段，界面只需要按状态渲染，不需要自己维护进度。
 */
sealed interface UpdateDownloadState {
    /** 空闲：还没有开始下载。 */
    data object Idle : UpdateDownloadState

    /** 正在下载。`total` 未知时为 0，此时只展示已下载字节数。 */
    data class Downloading(val downloaded: Long, val total: Long) : UpdateDownloadState {
        val percent: Int
            get() = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
    }

    /** 下载完成，正在校验摘要、包名与版本号。 */
    data object Verifying : UpdateDownloadState

    /** 校验通过，可以交给系统安装器。 */
    data class Ready(val file: File) : UpdateDownloadState

    /** 下载或校验失败。`message` 直接给用户看。 */
    data class Failed(val message: String) : UpdateDownloadState
}

/**
 * 应用内更新下载器。
 *
 * 只负责「把 APK 拿到本地并证明它确实是我们自己的新版本」，安装交给 [ApkInstaller]。
 * 下载目录固定在 `cacheDir/updates`，对应的 FileProvider 路径见 `res/xml/filepaths.xml`。
 */
object ApkDownloader {
    private val SHA_HEX = Regex("[a-fA-F0-9]{64}")
    private const val TAG = "YunMeiUpdate"
    private const val UPDATE_DIR = "updates"
    private const val BUFFER_SIZE = 64 * 1024
    private const val EMIT_INTERVAL_MS = 120L
    private const val CONNECT_TIMEOUT_SECONDS = 20L
    private const val READ_TIMEOUT_SECONDS = 60L

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    fun download(
        context: Context,
        info: LatestVersionInfo,
        overrideUrl: String? = null,
    ): Flow<UpdateDownloadState> = flow {
        if (info.downloadUrl.isBlank()) {
            emit(UpdateDownloadState.Failed("下载地址为空"))
            return@flow
        }
        val dir = File(context.cacheDir, UPDATE_DIR)
        dir.mkdirs()
        // 每次只保留当前这一份安装包：既省空间，也避免旧包被误装。
        dir.listFiles()?.forEach { stale -> stale.delete() }
        val fileName = "yunmei-${info.versionCode}-${info.versionName}"
            .replace(Regex("[^A-Za-z0-9._-]"), "_") + ".apk"
        val target = File(dir, fileName)
        emit(UpdateDownloadState.Downloading(0L, info.size))
        val mirrorPref = SettingsPrefs.of(context)
            .getString(SettingsPrefs.GITHUB_MIRROR, GithubMirror.PREF_AUTO)
            .orEmpty()
        // 测速选出的源已经是完整 URL，直接使用；否则按偏好拼镜像前缀。
        val sourceUrl = overrideUrl ?: GithubMirror.resolve(info.downloadUrl, mirrorPref)
        val request = Request.Builder()
            .url(sourceUrl)
            .header("User-Agent", "YunMeiVibe")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                emit(UpdateDownloadState.Failed("服务器返回 HTTP ${response.code}"))
                return@flow
            }
            val body = response.body
            val total = body.contentLength().takeIf { it > 0L } ?: info.size
            body.byteStream().use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var downloaded = 0L
                    var lastEmit = 0L
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= EMIT_INTERVAL_MS) {
                            lastEmit = now
                            emit(UpdateDownloadState.Downloading(downloaded, total))
                        }
                    }
                }
            }
        }
        emit(UpdateDownloadState.Verifying)
        val problem = verify(context, info, target)
        if (problem == null) {
            emit(UpdateDownloadState.Ready(target))
        } else {
            target.delete()
            emit(UpdateDownloadState.Failed(problem))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * 校验顺序：非空 -> 大小 -> SHA-256（远端给了才比）-> 包名 -> versionCode 高于当前。
     * 任何一步失败都返回中文原因，由调用方原样展示。
     */
    private fun verify(context: Context, info: LatestVersionInfo, file: File): String? {
        if (!file.exists() || file.length() == 0L) return "下载的安装包为空"
        if (info.size > 0L && file.length() != info.size) {
            return "安装包大小不符（期望 ${info.size} 字节，实际 ${file.length()} 字节）"
        }
        val expected = expectedSha256(info)
        if (expected.isNotBlank()) {
            val actual = runCatching { sha256(file) }.getOrDefault("")
            if (!actual.equals(expected, ignoreCase = true)) {
                return if (info.sha256.isBlank()) {
                    "SHA-256 与官方 SHA256SUMS 不一致，下载内容可能被镜像篡改"
                } else {
                    "SHA-256 校验不通过"
                }
            }
        }
        val archive = context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
            ?: return "无法解析下载的安装包"
        if (archive.packageName != context.packageName) {
            return "安装包包名不符（${archive.packageName}）"
        }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archive.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archive.versionCode.toLong()
        }
        if (code <= BuildConfig.VERSION_CODE.toLong()) {
            return "安装包版本（$code）不高于当前版本（${BuildConfig.VERSION_CODE}）"
        }
        return null
    }

    /**
     * 期望的摘要：优先用单文件 `.apk.sha256`，其次在 `SHA256SUMS.txt` 里按文件名找。
     * 两者都没有返回空串，此时只做包名与 versionCode 校验。
     */
    private fun expectedSha256(info: LatestVersionInfo): String {
        if (info.sha256.isNotBlank()) return info.sha256.trim().lowercase()
        val sums = info.sha256sums
        if (sums.isBlank()) return ""
        val fileName = info.downloadUrl.substringAfterLast('/').substringBefore('?')
        for (line in sums.lineSequence()) {
            val parts = line.trim().split(Regex("\\s+"), limit = 2)
            if (parts.size == 2 && SHA_HEX.matches(parts[0])) {
                val sumName = parts[1].trim().removePrefix("*")
                if (sumName == fileName) return parts[0].lowercase()
            }
        }
        // 只有一组「摘要 + 文件名」或单独一行摘要时，直接当成本包的摘要。
        val tokens = sums.trim().split(Regex("\\s+"))
        val first = tokens.firstOrNull()
        if (first != null && SHA_HEX.matches(first) && (tokens.size == 1 || tokens.size == 2)) {
            return first.lowercase()
        }
        return ""
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
    }

    /** 是否允许安装未知来源应用（Android 8.0 起需要单独授权）。 */
    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    /** 通过现有 FileProvider 把 APK 交给系统安装器。 */
    fun install(context: Context, file: File): Boolean {
        if (!file.exists()) return false
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
    }

    /** 跳到「安装未知应用」授权页；返回后由调用方重试安装。 */
    fun openUnknownSourcesSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${context.packageName}".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
