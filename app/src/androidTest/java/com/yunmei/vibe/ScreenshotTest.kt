package com.yunmei.vibe

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.util.Log
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.yunmei.vibe.data.preferences.SettingsPrefs
import com.yunmei.vibe.ui.MainActivity
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.theme.ColorMode
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * README 截图流水线的本地版。
 *
 * **为什么不用 Compose 测试规则**：`createAndroidComposeRule` 的同步依赖 Espresso，
 * 而 Espresso 在部分定制 ROM（本机 ColorOS / API 37）初始化时会调
 * `InputManager.getInstance()`——这方法已被移除，直接抛 `NoSuchMethodException`。
 * 所以这里只用 UiAutomator 点按 + `UiDevice.takeScreenshot`，不碰 Espresso。
 *
 * 流程：写偏好 → 冷启 `MainActivity` → 依次点底栏三页 → 每页截一张（裁掉状态栏）；
 * 在门锁页再进入「门锁详情」与「开门记录」各截一张；COUI 的浅色 / 深色两态再多进
 * 「关于」页截一张。产物落在
 * `getExternalFilesDir(null)/screenshots/`，由 CI 用 `adb pull` 直接取走。
 *
 * 覆盖的状态（即产物文件名前缀）：
 * - `miuix_light` / `miuix_dark`：Miuix（color_mode 1 / 2，关莫奈）；
 * - `material_light` / `material_dark`：Material 3 Expressive（color_mode 4 / 5，开莫奈）；
 * - `coui_light` / `coui_dark`：COUI（ui_mode=coui、coui_library=suqi8，color_mode 1 / 2，关莫奈），
 *   每态额外产出 `*_about.png`；
 * - `coui_itos_light` / `coui_itos_dark`：COUI 的 Itos 实现库（coui_library=itos），
 *   同样每态额外产出 `*_about.png`。
 *
 * 八个状态 × {home,locks,lock_detail,unlock_records,settings} 与 COUI 额外 about，共 44 张；
 * 前四态 × {home,locks,settings} 的文件名与旧流程逐字一致，不破坏 README 现有引用。
 *
 * **为什么不导出到 `/sdcard/Download/`**：CI 不走 UTP（`connectedDebugAndroidTest` 跑完会卸载
 * APK，连带删掉 `/sdcard/Android/data/<pkg>/`），而是自己 `adb install` + `am instrument`，
 * 测试结束后 App 仍然装着，私有目录里的文件可以直接 pull。往 `/sdcard/Download/` 再 `cp`
 * 一份既需要 shell 权限、在分区上又常常失败（`/sdcard/Android/data` 与 `/sdcard/Download`
 * 属于不同挂载点），纯属多余，故已移除。
 *
 * 失败诊断：任何一步找不到控件都会 dump 当前窗口结构（`fail_<label>.xml`）与整屏截图
 * （`fail_<label>.png`），两者都在同一私有目录里，CI 失败时可以直接 pull 出来看。
 *
 * **运行前提**：必须用 `-Pdemo=true` 构建 debug 包与测试 APK。演示模式下 `SettingsPrefs`
 * 落进程内存沙盒，本测试的 `applyPrefs` 只改内存、不碰设备上的真实设置文件；
 * 非演示构建会在 `applyPrefs` 第一行 `check(BuildConfig.DEMO_MODE)` 直接失败。
 *
 * ```
 * ./gradlew :app:assembleDebug :app:assembleDebugAndroidTest -Pdemo=true
 * adb shell am instrument -w \
 *   -e class com.yunmei.vibe.ScreenshotTest \
 *   com.yunmei.vibe.test/androidx.test.runner.AndroidJUnitRunner
 * adb pull /sdcard/Android/data/com.yunmei.vibe/files/screenshots/. build/screenshots/
 * ```
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device: UiDevice by lazy { UiDevice.getInstance(instrumentation) }

    /** 应用私有外部目录：测试期间写这里，卸载后会被系统清掉。 */
    private val outputDir: File by lazy {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        File(base, "screenshots").apply {
            mkdirs()
            Log.i(TAG, "私有输出目录: ${absolutePath}（存在=${exists()}）")
        }
    }

    @Test
    fun captureAllStates() {
        wakeAndUnlock()

        // 状态值都来自真实的设置读取路径，不另造开关：
        // - miuix / material 四态沿用原值，文件名不变；
        // - COUI 深浅只由 color_mode 决定（ui_mode = "coui"）：
        //     color_mode = 1 (LIGHT) → CouiTheme.kt 的 toCouiColorSchemeMode() = Light
        //     color_mode = 2 (DARK)  → Dark
        //   applyPrefs 会把 miuix_monet 置 false，ThemeController.getAppSettings() 不会把
        //   1/2 归一化成莫奈档；Theme.kt 的 TemplateTheme when(uiMode) 再分派到 CouiTemplateTheme。
        // - COUI 两态在 home/locks/settings 之外多拍一张 about（从设置页「关于」入口进入）。
        val states = listOf(
            ShotState("miuix_light", uiMode = UiMode.Miuix.value, colorMode = ColorMode.LIGHT.value),
            ShotState("material_light", uiMode = UiMode.Material.value, colorMode = ColorMode.MONET_LIGHT.value),
            ShotState("miuix_dark", uiMode = UiMode.Miuix.value, colorMode = ColorMode.DARK.value),
            ShotState("material_dark", uiMode = UiMode.Material.value, colorMode = ColorMode.MONET_DARK.value),
            ShotState("coui_light", uiMode = UiMode.Coui.value, colorMode = ColorMode.LIGHT.value, captureAbout = true),
            ShotState("coui_dark", uiMode = UiMode.Coui.value, colorMode = ColorMode.DARK.value, captureAbout = true),
            ShotState("coui_itos_light", uiMode = UiMode.Coui.value, colorMode = ColorMode.LIGHT.value, captureAbout = true, couiLibrary = CouiLibrary.Itos.value),
            ShotState("coui_itos_dark", uiMode = UiMode.Coui.value, colorMode = ColorMode.DARK.value, captureAbout = true, couiLibrary = CouiLibrary.Itos.value),
        )

        states.forEach { state ->
            applyPrefs(state.uiMode, state.colorMode, state.couiLibrary)
            // 主题在 setContent 时一次性解析，必须换一个 Activity 实例才会生效。
            ActivityScenario.launch(MainActivity::class.java).use {
                device.waitForIdle()
                // 首次启动可能弹通知权限 / 崩溃上报之类的系统对话框，挡在底栏前面。
                dismissBlockingDialogs()
                // 打卡状态要等一次网络往返才落到 UI 上；等到角标出现再拍，
                // 否则首页那张图会缺「已打卡 / 未打卡」。
                waitForSignBadge()
                Thread.sleep(SETTLE_MS)

                capture(state, PAGE_HOME)
                clickBottomTab(tag = TAG_LOCKS, label = TAB_LOCKS, readyText = LOCKS_READY_TEXT)
                // 账号头像走 OkHttp 异步下载，1.2s 的常规等待经常拍成姓名首字。
                waitForAvatar()
                capture(state, PAGE_LOCKS)
                openLockDetailFromLocks()
                capture(state, PAGE_LOCK_DETAIL)
                returnToLocks()
                openUnlockRecordsFromLocks()
                capture(state, PAGE_UNLOCK_RECORDS)
                returnToLocks()
                clickBottomTab(tag = TAG_SETTINGS, label = TAB_SETTINGS, readyText = SETTINGS_READY_TEXT)
                capture(state, PAGE_SETTINGS)
                if (state.captureAbout) {
                    openAboutFromSettings()
                    capture(state, PAGE_ABOUT)
                }
            }
        }

        Log.i(TAG, "截图已写入 ${outputDir.absolutePath}，共 "
            + outputDir.listFiles { file -> file.isFile && file.name.endsWith(".png") }.orEmpty().size + " 张")
    }

    /**
     * 唤醒并解锁设备。
     *
     * 模拟器冷启后可能停在锁屏（`mDreamingLockscreen=true`），此时 UiAutomator 看不到
     * 任何应用控件，直接报「底栏标签不存在」。`wm dismiss-keyguard` 在无锁屏密码的
     * 模拟器上等价于上滑解锁；有密码的真机上它会失败，失败也不影响后续步骤。
     */
    private fun wakeAndUnlock() {
        runCatching { shell("input keyevent 224") }
        Thread.sleep(1_000L)
        runCatching { shell("wm dismiss-keyguard") }
        Thread.sleep(1_500L)
        Log.i(TAG, "唤醒后前台包名: " + runCatching { device.currentPackageName }.getOrNull())
    }

    /**
     * 关掉可能挡住界面的系统弹窗（权限申请、「已停止运行」等）。
     *
     * 只点与权限/确认有关的少数几个文案，且每一个都用 [runCatching] 包住：
     * 找不到就跳过，点错了也不会让整个截图任务失败。
     */
    private fun dismissBlockingDialogs() {
        val labels = listOf("允许", "始终允许", "仅在使用中允许", "允许所有", "确定", "知道了", "关闭应用")
        labels.forEach { label ->
            runCatching {
                val candidates = device.findObjects(By.text(label))
                if (candidates.isNotEmpty()) {
                    // 取最靠下的那个：系统权限对话框的按钮通常位于屏幕下半部。
                    val target = candidates.maxByOrNull { it.visibleBounds.top }
                    Log.i(TAG, "点击疑似系统弹窗按钮: $label @ ${target?.visibleBounds}")
                    target?.click()
                    device.waitForIdle()
                    Thread.sleep(600L)
                }
            }.onFailure { Log.w(TAG, "处理系统弹窗失败（$label）: ${it.message}") }
        }
    }

    /**
     * 等打卡角标（「已打卡」或「未打卡」）出现。
     *
     * 两者都没等到也不报错——学校没开打卡时整行本来就不显示，
     * 这种情况截图仍然有效，只是少一行状态。
     */
    private fun waitForSignBadge() {
        val signed = device.wait(Until.hasObject(By.text(TAB_SIGNED)), SIGN_BADGE_TIMEOUT_MS)
        if (!signed) device.wait(Until.hasObject(By.text(TAB_UNSIGNED)), SETTLE_MS * 2)
    }

    /**
     * 等门锁页的账号头像下载并渲染完成。
     *
     * 头像组件在下载成功后会带上 `contentDescription = 用户头像`，
     * 未完成时是 `用户头像加载中`（姓名首字）。等不到也不算失败——
     * 离线或 GitHub 抽风时截出来的首字兜底同样可接受，所以只等不报错。
     */
    private fun waitForAvatar() {
        device.wait(Until.hasObject(By.desc(AVATAR_LOADED)), AVATAR_TIMEOUT_MS)
        Thread.sleep(SETTLE_MS)
    }

    /**
     * 从设置页进入「关于」并确认已经切到关于页。
     *
     * 入口行三种主题都用 `R.string.settings_about`（「关于」）作标题；小屏 / 大字体下
     * 它可能在首屏之外，先让可滚动容器往下滚一次再找。点击后用关于页独有的入口
     * 「开放源代码许可」确认切换成功；不能用应用名「云莓氛围」，首页仍留在组合树里时
     * 这个文本在设置页也能被找到，会把设置页误判成关于页。
     *
     * 仅判断文本存在仍不够：导航过渡期间两个页面都在组合树里，设置页也可能残留
     * 可访问性节点。这里同时要求「开放源代码许可」对用户可见、设置页独有的
     * 「视觉与主题」不再对用户可见，避免在转场中把设置页（带点按 ripple）截成关于页。
     */
    private fun openAboutFromSettings() {
        var entry = findAboutEntry()
        if (entry == null) {
            val scrollable = device.findObject(By.scrollable(true))
            if (scrollable != null) {
                runCatching { scrollable.scroll(Direction.DOWN, 0.8f) }
            } else {
                device.swipe(
                    device.displayWidth / 2,
                    (device.displayHeight * 0.72).toInt(),
                    device.displayWidth / 2,
                    (device.displayHeight * 0.32).toInt(),
                    20,
                )
            }
            device.waitForIdle()
            Thread.sleep(SETTLE_MS / 2)
            entry = findAboutEntry()
        }
        if (entry == null) {
            dumpFailureArtifacts("about_entry")
            error("设置页找不到「$ABOUT_ENTRY_LABEL」入口")
        }
        Log.i(TAG, "点击设置项「$ABOUT_ENTRY_LABEL」: bounds=${entry.visibleBounds}")
        entry.click()
        device.waitForIdle()
        val deadline = SystemClock.uptimeMillis() + TAB_TIMEOUT_MS
        var onAboutPage = false
        while (SystemClock.uptimeMillis() < deadline) {
            if (hasVisibleText(ABOUT_READY_TEXT) && !hasVisibleText(SETTINGS_READY_TEXT)) {
                onAboutPage = true
                break
            }
            SystemClock.sleep(200)
        }
        if (!onAboutPage) {
            dumpFailureArtifacts("about_page")
            error("点击「$ABOUT_ENTRY_LABEL」后没有进入关于页（等不到「$ABOUT_READY_TEXT」）")
        }
        Thread.sleep(SETTLE_MS)
    }

    private fun findAboutEntry(): UiObject2? {
        if (!device.wait(Until.hasObject(By.text(ABOUT_ENTRY_LABEL)), TAB_TIMEOUT_MS)) return null
        return device.findObjects(By.text(ABOUT_ENTRY_LABEL)).maxByOrNull { it.visibleBounds.top }
    }

    /**
     * 从门锁页进入示例门锁详情。
     *
     * 四个引擎的门锁卡片都把详情入口放在 `Info` 图标按钮上（contentDescription 为
     * 「门锁」），标题本身不是点击入口；首页与门锁页又可能同时在组合树里，因此
     * 只取 `isVisibleToUser` 的节点。
     */
    private fun openLockDetailFromLocks() {
        val entry = waitForLockDetailEntry()
        if (entry == null) {
            dumpFailureArtifacts("lock_detail_entry")
            error("门锁页找不到门锁详情入口「$LOCK_DETAIL_ENTRY_DESC」")
        }
        entry.click()
        device.waitForIdle()
        if (!waitForVisibleText(LOCK_DETAIL_READY_TEXT, TAB_TIMEOUT_MS)) {
            dumpFailureArtifacts("lock_detail_page")
            error("点击门锁详情入口后没有进入门锁详情（等不到「$LOCK_DETAIL_READY_TEXT」）")
        }
        Thread.sleep(SETTLE_MS)
    }

    /**
     * 门锁卡的 Info 按钮与底栏「门锁」tab 的 contentDescription 相同。
     *
     * 只取位于内容区的可见节点（底栏在屏幕底部），并等门锁卡异步出现，避免
     * 在卡片还没渲染时误点当前 tab。
     */
    private fun waitForLockDetailEntry(): UiObject2? {
        val deadline = SystemClock.uptimeMillis() + TAB_TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            val entry = device.findObjects(By.desc(LOCK_DETAIL_ENTRY_DESC))
                .filter(::isVisibleToUser)
                .filter { it.visibleBounds.top < device.displayHeight * 3 / 4 }
                .minByOrNull { it.visibleBounds.top }
            if (entry != null) return entry
            SystemClock.sleep(200)
        }
        return null
    }

    /** 从门锁页顶部入口进入开门记录。 */
    private fun openUnlockRecordsFromLocks() {
        val entry = device.findObjects(By.desc(UNLOCK_RECORDS_ENTRY_DESC))
            .firstOrNull(::isVisibleToUser)
        if (entry == null) {
            dumpFailureArtifacts("unlock_records_entry")
            error("门锁页找不到开门记录入口「$UNLOCK_RECORDS_ENTRY_DESC」")
        }
        entry.click()
        device.waitForIdle()
        if (!waitForVisibleText(UNLOCK_RECORDS_READY_TEXT, TAB_TIMEOUT_MS)) {
            dumpFailureArtifacts("unlock_records_page")
            error("点击开门记录入口后没有进入记录页（等不到「$UNLOCK_RECORDS_READY_TEXT」）")
        }
        Thread.sleep(SETTLE_MS)
    }

    /** 从二级页返回门锁页，等门锁页的固定入口重新可见后再继续截图。 */
    private fun returnToLocks() {
        device.pressBack()
        device.waitForIdle()
        if (!waitForVisibleText(LOCKS_READY_TEXT, TAB_TIMEOUT_MS)) {
            dumpFailureArtifacts("return_locks")
            error("从二级页返回后没有回到门锁页（等不到「$LOCKS_READY_TEXT」）")
        }
        Thread.sleep(SETTLE_MS / 2)
    }

    private fun applyPrefs(uiMode: String, colorMode: Int, couiLibrary: String) {
        // 只用内存沙盒：非演示构建直接拒绝运行，绝不触碰真实设置文件。
        check(BuildConfig.DEMO_MODE) {
            "ScreenshotTest 只能在 -Pdemo=true 的 debug 构建上运行（当前 DEMO_MODE=false）"
        }
        SettingsPrefs.of(context).edit()
            // 启动自动检查更新会弹「发现新版本」对话框，把底栏整个盖住，截图必须关掉。
            .putBoolean(SettingsPrefs.CHECK_UPDATE, false)
            .putString(SettingsPrefs.UI_MODE, uiMode)
            .putString(SettingsPrefs.COUI_LIBRARY, couiLibrary)
            .putInt(SettingsPrefs.COLOR_MODE, colorMode)
            .putBoolean(SettingsPrefs.MIUIX_MONET, false)
            // 截图关 AMOLED：纯黑底会把卡片层次吃掉。
            .putBoolean(SettingsPrefs.AMOLED, false)
            .apply()
    }

    private fun capture(state: ShotState, page: String) {
        device.waitForIdle()
        val target = File(outputDir, "${state.prefix}_$page.png")
        Log.i(TAG, "Saved to: ${target.absolutePath}")
        device.takeScreenshot(target)
        // 状态栏里有时间/电量/运营商，README 里不需要这些噪声。
        cropStatusBar(target)
        BitmapFactory.decodeFile(target.absolutePath)?.let { shot ->
            Log.i(TAG, "尺寸: ${shot.width}x${shot.height} (${target.name})")
            shot.recycle()
        }
        Thread.sleep(SETTLE_MS / 2)
    }

    private fun cropStatusBar(file: File) {
        val full = BitmapFactory.decodeFile(file.absolutePath) ?: return
        try {
            val top = statusBarHeight()
            if (top <= 0 || top >= full.height) return
            val cropped = Bitmap.createBitmap(full, 0, top, full.width, full.height - top)
            FileOutputStream(file).use { out ->
                cropped.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (cropped !== full) cropped.recycle()
        } finally {
            full.recycle()
        }
    }

    private fun statusBarHeight(): Int {
        val id = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) context.resources.getDimensionPixelSize(id) else 0
    }

    /**
     * 点底栏。
     *
     * 三级兜底，越靠前越稳定：
     * 1. `By.res(tag)`——底栏节点设置了 `testTagsAsResourceId`，tag 会以 resource-id 暴露；
     * 2. `By.desc(label)`——底栏图标自带 `contentDescription`（与文案相同）；
     * 3. `By.text(label)`——最后才退回文本，同一屏可能有页面标题与底栏标签两个同名节点，
     *    取 `visibleBounds.top` 最大的那个（底栏在最下方）。
     *
     * 每级都先等 [TAB_TIMEOUT_MS]；全都拿不到才判失败，并在失败时 dump XML + 截图。
     */
    private fun clickBottomTab(tag: String, label: String, readyText: String) {
        val target = waitForTab(tag = tag, label = label) ?: run {
            dumpFailureArtifacts("tab_$tag")
            // 顺带把前台包名打出来：多半是被别的界面（锁屏 / 崩溃对话框 / 桌面）占住了。
            Log.e(TAG, "当前前台包名: " + runCatching { device.currentPackageName }.getOrNull())
            error("底栏标签不存在: $label（tag=$tag）")
        }
        Log.i(TAG, "点击底栏 $label: bounds=${target.visibleBounds}")
        target.click()
        device.waitForIdle()
        if (!waitForVisibleText(readyText, TAB_TIMEOUT_MS)) {
            dumpFailureArtifacts("tab_${tag}_content")
            error("点击底栏「$label」后没有出现预期页面内容「$readyText」")
        }
        Thread.sleep(SETTLE_MS)
    }

    /** 节点必须真的对用户可见，不能只是已组合 / 预加载在可访问性树里的隐藏文本。 */
    private fun isVisibleToUser(node: UiObject2): Boolean {
        val bounds = node.visibleBounds
        return bounds.width() > 0 && bounds.height() > 0 &&
            node.accessibilityNodeInfo.isVisibleToUser
    }

    private fun hasVisibleText(text: String): Boolean =
        device.findObjects(By.text(text)).any(::isVisibleToUser)

    private fun waitForVisibleText(text: String, timeoutMs: Long): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (hasVisibleText(text)) return true
            SystemClock.sleep(200)
        }
        return false
    }

    private fun waitForTab(tag: String, label: String): UiObject2? {
        if (device.wait(Until.hasObject(By.res(tag)), TAB_TIMEOUT_MS)) {
            device.findObject(By.res(tag))?.let { return it }
        }
        if (device.wait(Until.hasObject(By.desc(label)), TAB_TIMEOUT_MS)) {
            device.findObject(By.desc(label))?.let { return it }
        }
        device.wait(Until.hasObject(By.text(label)), TAB_TIMEOUT_MS)
        return device.findObjects(By.text(label)).maxByOrNull { it.visibleBounds.top }
    }

    /**
     * 失败现场取证：窗口结构 + 整屏截图。
     *
     * 只 dump XML 的话，看不出是被锁屏、权限对话框还是崩溃对话框挡住；补一张 PNG
     * 就能一眼判断，CI 失败时直接从 artifact 里拉下来看。
     */
    private fun dumpFailureArtifacts(prefix: String) {
        runCatching {
            val xml = File(outputDir, "fail_$prefix.xml")
            device.dumpWindowHierarchy(xml)
            Log.w(TAG, "已 dump 窗口结构: ${xml.absolutePath}（${xml.length()} B）")
        }.onFailure { Log.w(TAG, "dump 窗口结构失败: ${it.message}") }
        runCatching {
            val png = File(outputDir, "fail_$prefix.png")
            device.takeScreenshot(png)
            Log.w(TAG, "已保存失败截图: ${png.absolutePath}（${png.length()} B）")
        }.onFailure { Log.w(TAG, "失败截图保存失败: ${it.message}") }
    }

    /** 以 shell 身份执行命令并取回输出（UiAutomation 天然具备 shell 权限）。 */
    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .use { it.readBytes().toString(Charsets.UTF_8) }
    }

    private data class ShotState(
        val prefix: String,
        val uiMode: String,
        val colorMode: Int,
        /** 是否在设置页之后多进「关于」页拍一张（COUI 两态）。 */
        val captureAbout: Boolean = false,
        val couiLibrary: String = CouiLibrary.Suqi8.value,
    )

    private companion object {
        const val PAGE_HOME = "home"
        const val PAGE_LOCKS = "locks"
        const val PAGE_LOCK_DETAIL = "lock_detail"
        const val PAGE_UNLOCK_RECORDS = "unlock_records"
        const val PAGE_SETTINGS = "settings"
        const val PAGE_ABOUT = "about"

        /** 设置页里「关于」入口的标题（`R.string.settings_about`）。 */
        const val ABOUT_ENTRY_LABEL = "关于"

        /** 关于页独有的开源许可入口，用来确认页面确实从设置切到了关于。 */
        const val ABOUT_READY_TEXT = "开放源代码许可"

        const val TAB_LOCKS = "门锁"
        const val TAB_SETTINGS = "设置"

        /** 与 `BottomBarDestination*.testTag` 保持一致。 */
        const val TAG_LOCKS = "tab_locks"
        const val TAG_SETTINGS = "tab_settings"

        const val TAB_SIGNED = "已打卡"
        const val TAB_UNSIGNED = "未打卡"

        /** 各页独有的首屏文案，用来确认底栏点击已经真正切页，再落盘截图。 */
        const val LOCKS_READY_TEXT = "扫码添加门锁"
        const val LOCK_DETAIL_ENTRY_DESC = "门锁"
        /** 门锁详情第一组的第一项；demo 门锁不支持 AES，不能用「设置 AES 密钥」当就绪信号。 */
        const val LOCK_DETAIL_READY_TEXT = "设为默认"
        const val UNLOCK_RECORDS_ENTRY_DESC = "开门记录"
        const val UNLOCK_RECORDS_READY_TEXT = "以下数据从单位服务获取"
        const val SETTINGS_READY_TEXT = "视觉与主题"

        /** 等一次重组 + 淡入动画落定；截图对时序很敏感。 */
        const val SETTLE_MS = 1_200L

        /** 单个定位方式（res / desc / text）的最长等待。 */
        const val TAB_TIMEOUT_MS = 5_000L

        /** 等打卡角标出现的最长时间：冷启时门锁/打卡都是异步拉的。 */
        const val SIGN_BADGE_TIMEOUT_MS = 8_000L

        /** 头像下载超时：GitHub 走公网，慢一点也给它 8 秒。 */
        const val AVATAR_TIMEOUT_MS = 8_000L

        /** 与 [com.yunmei.vibe.ui.component.profile.AVATAR_LOADED_DESCRIPTION] 保持一致。 */
        const val AVATAR_LOADED = "用户头像"

        const val TAG = "ScreenshotTest"
    }
}
