package com.yunmei.vibe.data.local

import android.util.Log
import com.yunmei.vibe.core.di.AppContainer
import com.yunmei.vibe.data.model.UserProfile

/**
 * 保守清理旧版演示构建（`-Pdemo` 的 debug 包）写进真实加密存储的示例数据。
 *
 * 背景：旧版演示模式把演示账号、会话、学校、门锁、档案写进正常的 `SecureStore`。
 * 现在的演示构建改为进程内存沙盒，不再落盘；但之前跑过旧版演示包的设备上，真实存储里
 * 可能仍混着这些示例记录。普通 debug 包启动时调用 [cleanup] 处理它们。
 *
 * 原则（宁可漏删，绝不误删）：
 *  - **只按完整示例标记匹配**：账号、会话、学校、门锁、档案逐项校验全部字段才删除；
 *    只要存在“看起来像示例、但字段对不上”的记录，就整项保持原样并记日志；
 *  - 每项只在内存里算出要保留的数据，然后经 Store API 写回，不直接改 SharedPreferences 文件；
 *  - 不碰 `unlock_device_id`、`dorm_members_cache`、`last_location`、设置偏好、旧版全局档案；
 *  - 幂等：没有示例标记时只读不写；
 *  - 只在 **debug 且非演示** 构建里调用（见 [com.yunmei.vibe.YunMeiApp]）；release 包不自动清理，
 *    避免正式签名构建去动用户数据。
 *
 * 日志只记录处理了哪一项、几条记录，不打印姓名/手机号/密钥/档案内容。
 */
object DemoDataCleaner {

    private const val TAG = "DemoDataCleaner"

    /** 旧版 DemoSeeder 的示例账号（手机号即用户名，passwordMd5 = md5("demo1234")）。 */
    private const val DEMO_TEL = "13800000000"
    private const val DEMO_USERNAME_MD5 = "5daad257487f1b493114181a22e37eb5"
    private const val DEMO_PASSWORD_MD5 = "6e9bece1914809fb8493146417e722f6"

    /** 旧版 DemoSeeder 的示例会话。 */
    private const val DEMO_USER_ID = "345943"
    private const val DEMO_SESSION_TOKEN = "demo-login-token"

    /** 旧版 DemoSeeder 的示例学校会话。 */
    private const val DEMO_SCHOOL_NO = "001"
    private const val DEMO_SCHOOL_URL = "https://xiaoyun.yunmeitech.com"
    private const val DEMO_SCHOOL_TOKEN = "demo-school-token"

    /** 旧版 DemoSeeder 的两把示例门锁：label -> (mac, secret)，必须同一组的三个字段都对上。 */
    private val DEMO_LOCKS: Map<String, Pair<String, String>> = mapOf(
        "示例门锁" to ("E1:C4:5E:97:49:94" to "demo-secret-0001"),
        "扫码导入的门锁" to ("AA:BB:CC:DD:EE:FF" to "demo-secret-0003"),
    )

    /** 旧版 DemoSeeder 的示例档案标记（姓名、手机号、userId 三项同时匹配才算示例）。 */
    private const val DEMO_PROFILE_NAME = "张三"

    fun cleanup(container: AppContainer) {
        cleanupAccount(container)
        cleanupSession(container)
        cleanupSchools(container)
        cleanupLocks(container)
        cleanupProfile(container)
    }

    private fun cleanupAccount(container: AppContainer) {
        runCatching {
            val accountStore = container.accountStore
            val marked = accountStore.getAll().filter { it.usernameMd5 == DEMO_USERNAME_MD5 }
            if (marked.isEmpty()) return
            if (marked.all { it.username == DEMO_TEL && it.passwordMd5 == DEMO_PASSWORD_MD5 }) {
                accountStore.removeByUsernameMd5(DEMO_USERNAME_MD5)
                Log.i(TAG, "removed legacy demo account marker (${marked.size})")
            } else {
                Log.w(TAG, "account under demo md5 has unexpected username; keep untouched")
            }
        }.onFailure { Log.w(TAG, "demo account cleanup failed; keep untouched", it) }
    }

    private fun cleanupSession(container: AppContainer) {
        runCatching {
            val sessionStore = container.sessionStore
            val session = sessionStore.loadSession() ?: return
            val tokenMatches = session.token == DEMO_SESSION_TOKEN
            val userMatches = session.userId == DEMO_USER_ID
            if (tokenMatches && userMatches) {
                sessionStore.clearSession()
                Log.i(TAG, "cleared legacy demo session marker")
            } else if (tokenMatches || userMatches) {
                Log.w(TAG, "session only partially matches demo markers; keep untouched")
            }
        }.onFailure { Log.w(TAG, "demo session cleanup failed; keep untouched", it) }
    }

    private fun cleanupSchools(container: AppContainer) {
        runCatching {
            val sessionStore = container.sessionStore
            val schools = sessionStore.loadSchools()
            val marked = schools.filter { it.schoolNo == DEMO_SCHOOL_NO }
            if (marked.isEmpty()) return
            val allMatch = marked.all {
                it.schoolToken == DEMO_SCHOOL_TOKEN && it.serverUrl == DEMO_SCHOOL_URL
            }
            if (!allMatch) {
                Log.w(TAG, "school 001 entry does not fully match demo markers; keep untouched")
                return
            }
            val remaining = schools.filterNot { it.schoolNo == DEMO_SCHOOL_NO }
            sessionStore.replaceSchools(remaining)
            Log.i(TAG, "removed legacy demo school marker (${marked.size})")
        }.onFailure { Log.w(TAG, "demo school cleanup failed; keep untouched", it) }
    }

    private fun cleanupLocks(container: AppContainer) {
        runCatching {
            val lockStore = container.lockStore
            val locks = lockStore.getAll()
            val marked = locks.filter { it.label in DEMO_LOCKS }
            if (marked.isEmpty()) return
            val allMatch = marked.all { lock ->
                val expected = DEMO_LOCKS[lock.label] ?: return@all false
                lock.mac == expected.first &&
                    lock.secret == expected.second &&
                    lock.usernameMd5 == DEMO_USERNAME_MD5
            }
            if (!allMatch) {
                Log.w(TAG, "demo-labelled lock does not fully match demo markers; keep all locks untouched")
                return
            }
            val remaining = locks.filterNot { it.label in DEMO_LOCKS }
            if (remaining.isEmpty()) {
                lockStore.replaceAll(emptyList(), null)
            } else {
                val currentDefault = lockStore.getDefault()
                val newDefault = currentDefault?.takeIf { candidate ->
                    remaining.any { it == candidate }
                } ?: remaining.first()
                lockStore.replaceAll(remaining, newDefault)
            }
            Log.i(TAG, "removed legacy demo lock marker(s) (${marked.size}), remaining=${remaining.size}")
        }.onFailure { Log.w(TAG, "demo lock cleanup failed; keep untouched", it) }
    }

    private fun cleanupProfile(container: AppContainer) {
        runCatching {
            val sessionStore = container.sessionStore
            val profile: UserProfile = sessionStore.peekProfile(DEMO_USERNAME_MD5) ?: return
            if (profile.userId == DEMO_USER_ID &&
                profile.realName == DEMO_PROFILE_NAME &&
                profile.userTel == DEMO_TEL
            ) {
                sessionStore.clearProfile(DEMO_USERNAME_MD5)
                Log.i(TAG, "cleared legacy demo profile marker")
            } else {
                Log.w(TAG, "profile under demo account key has unexpected fields; keep untouched")
            }
        }.onFailure { Log.w(TAG, "demo profile cleanup failed; keep untouched", it) }
    }
}
