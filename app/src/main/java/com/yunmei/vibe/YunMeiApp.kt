package com.yunmei.vibe

import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.ApplicationInfo
import android.util.Log
import com.itos.coui.material3.CouiMaterial3Style
import com.itos.coui.theme.Coui
import com.yunmei.vibe.core.di.AppContainer
import com.yunmei.vibe.data.local.DemoDataCleaner
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.ui.unlock.UnlockNotifications
import com.yunmei.vibe.ui.sign.SignShortcut
import com.yunmei.vibe.ui.unlock.UnlockShortcut
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext
import org.lsposed.hiddenapibypass.HiddenApiBypass
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class YunMeiApp : Application() {

    lateinit var container: AppContainer
        private set

    /** 应用级协程作用域：订阅门锁数据变化，同步「开门」快捷方式的可用性。 */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // COUI-Kit 全局样式：与 COUI-Kit demo 的 DemoApplication 一致，在任何 Kit 组件/主题
        // 被组合之前初始化。CouiMaterial3Style 让未显式传主题的 Kit 组件（对话框、菜单、弹窗等）
        // 从宿主 MaterialTheme 派生官方颜色与字阶（ItosTemplateTheme 里是 MaterialExpressiveTheme）。
        Coui.initialize(defaultStyle = CouiMaterial3Style())
        installCrashHandler()
        app = this
        // FastBle 初始化已下沉到 UnlockManager（首次真正用到蓝牙时才 init），避免拖慢冷启动。
        container = AppContainer(this)

        // 演示模式（仅 debug 源集 + 显式 `-Pdemo=true`）：把假账号/假门锁写进进程内存沙盒，
        // 让界面上有内容。DEMO_MODE 在 release 固定为 false，release 永远不会进入此分支；
        // 普通 debug 包同样跳过，不触发任何演示灌入。
        if (BuildConfig.DEBUG && BuildConfig.DEMO_MODE) {
            runCatching {
                Class.forName("com.yunmei.vibe.demo.DemoGate")
                    .getMethod("seed", AppContainer::class.java)
                    .invoke(null, container)
            }.onFailure { error ->
                Log.i("YunMei", "demo seed skipped: " + (error.message ?: ""))
            }
        }

        // 「开门」快捷方式：通知渠道只建一次；可用性随默认门锁变化。
        // LockStore.revision 是 StateFlow，订阅时会先收到当前值，因此启动即完成一次同步。
        UnlockNotifications.ensureChannel(this)
        appScope.launch {
            container.lockStore.revision.collect {
                refreshUnlockShortcut()
            }
        }
        // 会话恢复：把上次保存的 token 填回内存，冷启动不必让用户重新登录。
        // 放在 appScope 里异步做，不阻塞主线程；未恢复成功时各入口会自行走静默登录。
        appScope.launch {
            // 普通 debug 包：先保守清理旧版演示构建可能留下的示例记录，再恢复真实会话。
            // 演示包（内存沙盒）与 release 包都不走这里。
            if (BuildConfig.DEBUG && !BuildConfig.DEMO_MODE) {
                runCatching { DemoDataCleaner.cleanup(container) }
                    .onFailure { error -> Log.i("YunMei", "demo cleanup skipped: " + error.message) }
            }
            runCatching { container.repository.restoreSession() }
                .onFailure { error -> Log.i("YunMei", "restoreSession skipped: " + error.message) }
        }
        // 预测性返回手势：按保存的偏好初始化（与模板 TemplateApplication 一致）。
        // 键名统一走 SettingsPrefs，避免此处与设置页各自手写字符串。
        if (SettingsPrefs.of(this).getBoolean(SettingsPrefs.ENABLE_PREDICTIVE_BACK, false)) {
            enableOnBackInvokedCallback(true)
        }
    }

    /** 读取默认门锁状态并同步「开门」快捷方式（图标按当前深色模式选择）。 */
    private suspend fun refreshUnlockShortcut() {
        val hasDefault = withContext(Dispatchers.IO) {
            container.lockStore.getDefault() != null
        }
        withContext(Dispatchers.Main) {
            UnlockShortcut.sync(this@YunMeiApp, hasDefault)
            SignShortcut.sync(this@YunMeiApp, hasDefault)
        }
    }

    /** 切换系统「预测性返回手势」（隐藏 API，与模板 TemplateApplication 相同的反射方案）。 */
    @SuppressLint("NewApi")
    fun enableOnBackInvokedCallback(enable: Boolean) {
        runCatching {
            HiddenApiBypass.addHiddenApiExemptions(
                "Landroid/content/pm/ApplicationInfo;->setEnableOnBackInvokedCallback"
            )
            val method = ApplicationInfo::class.java.getDeclaredMethod(
                "setEnableOnBackInvokedCallback",
                Boolean::class.javaPrimitiveType
            )
            method.isAccessible = true
            method.invoke(applicationInfo, enable)
        }.onFailure { error ->
            Log.w("YunMei", "enableOnBackInvokedCallback failed", error)
        }
    }

    /**
     * 崩溃兜底：把堆栈写入 filesDir/crash-latest.txt（覆盖式，方便反馈），
     * 同时保留带时间戳的完整记录，然后交给系统默认处理。
     */
    private fun installCrashHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val content = buildString {
                    appendLine("time=$time")
                    appendLine("thread=$thread")
                    appendLine(Log.getStackTraceString(throwable))
                }
                File(filesDir, "crash-latest.txt").writeText(content)
                File(filesDir, "crash-$time.txt".replace(":", "-").replace(" ", "_")).writeText(content)
                Log.e("YunMei", "FATAL crash captured: $content")
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        /** 供模板组件（SettingsRepository 等）引用的全局实例。 */
        lateinit var app: YunMeiApp
            private set
    }
}
