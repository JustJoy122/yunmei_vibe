package com.yunmei.vibe.ui

import io.github.suqi8.coui.kmp.basic.Scaffold as CouiScaffold
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.background
import androidx.compose.runtime.mutableIntStateOf
import com.yunmei.vibe.data.repository.SettingsRepository
import com.yunmei.vibe.ui.navigation.PendingLockImport
import com.yunmei.vibe.ui.util.LatestVersionInfo
import com.yunmei.vibe.ui.util.NotificationDowngrade
import com.yunmei.vibe.ui.util.UpdateDownloadState
import top.yukonga.miuix.kmp.utils.PagerFlingTrackerConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.gestures.Orientation
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.animation.predictiveback.NoPredictiveBackTransition
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackAnimation
import com.yunmei.vibe.ui.animation.predictiveback.PredictiveBackExitDirection
import com.yunmei.vibe.ui.animation.predictiveback.installerNavTransition
import com.yunmei.vibe.ui.component.bottombar.BottomBar
import com.yunmei.vibe.ui.component.coui.CouiBackdropHost
import com.yunmei.vibe.ui.component.coui.CouiBottomBarState
import com.yunmei.vibe.ui.component.coui.LocalCouiBottomBarState
import com.yunmei.vibe.ui.component.coui.couiRecordBackdrop
import com.yunmei.vibe.ui.component.coui.rememberCouiMaterialBlurProvider
import io.github.suqi8.coui.kmp.blur.LayerBackdrop as CouiLayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPanelMaterialBlur
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import com.yunmei.vibe.ui.component.bottombar.MainPagerState
import com.yunmei.vibe.ui.component.bottombar.SideRail
import com.yunmei.vibe.ui.component.bottombar.rememberMainPagerState
import com.yunmei.vibe.ui.component.dialog.UpdateDialog
import com.yunmei.vibe.ui.component.message.GlobalMessageHost
import com.yunmei.vibe.ui.component.message.LocalGlobalMessageHostProvided
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosBottomBar
import com.yunmei.vibe.ui.engine.coui.itos.ItosMessageHost
import com.yunmei.vibe.ui.engine.coui.itos.ItosUpdateDialog
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.Navigator
import com.yunmei.vibe.ui.navigation.PendingRouteHolder
import com.yunmei.vibe.ui.navigation.Route
import com.yunmei.vibe.ui.navigation.rememberNavigator
import com.yunmei.vibe.ui.screen.about.AboutScreen
import com.yunmei.vibe.ui.screen.home.HomePager
import com.yunmei.vibe.ui.screen.license.LicenseScreen
import com.yunmei.vibe.ui.screen.locks.LocksPager
import com.yunmei.vibe.ui.screen.login.LoginScreen
import com.yunmei.vibe.ui.screen.changephone.ChangePhoneScreen
import com.yunmei.vibe.ui.screen.dormmembers.DormMembersScreen
import com.yunmei.vibe.ui.screen.lockdetail.LockDetailScreen
import com.yunmei.vibe.ui.screen.profile.ProfileScreen
import com.yunmei.vibe.ui.screen.resetpassword.ResetPasswordScreen
import com.yunmei.vibe.ui.screen.unlockrecords.UnlockRecordsScreen
import com.yunmei.vibe.ui.screen.settings.SettingPager
import com.yunmei.vibe.ui.screen.softwareupdate.SoftwareUpdateScreen
import com.yunmei.vibe.ui.screen.subsettings.CodeAndSignSettingsScreen
import com.yunmei.vibe.ui.screen.subsettings.UnlockSettingsScreen
import com.yunmei.vibe.ui.screen.subsettings.InteractionAndGesturesScreen
import com.yunmei.vibe.ui.screen.subsettings.VisualAndThemeScreen
import com.yunmei.vibe.ui.screen.subsettings.prewarmThemePaletteCache
import com.yunmei.vibe.ui.theme.LocalColorMode
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.theme.LocalUseProgressiveBlur
import com.yunmei.vibe.ui.theme.LocalEnableFloatingBottomBar
import com.yunmei.vibe.ui.theme.LocalEnableFloatingBottomBarBlur
import com.yunmei.vibe.ui.theme.TemplateTheme
import com.yunmei.vibe.ui.theme.ThemeController
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import com.yunmei.vibe.ui.util.rememberDeviceCornerRadius
import com.yunmei.vibe.ui.viewmodel.MainActivityViewModel
import com.yunmei.vibe.ui.viewmodel.MainPagerConfig
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : ComponentActivity() {

    /**
     * 应用「开屏（窗口）底色」主题，必须在 `super.onCreate()`（进而 `setContentView`）之前调用。
     *
     * 系统在进程启动前就已按清单主题绘制开屏窗口 / API 31+ 的 SplashScreen，那一帧只能跟随
     * **系统**深浅色（见 `res/values-night/themes.xml`）；这里再按**应用内**主题设置把应用窗口
     * 底色对齐到最终配色，保证系统开屏 → Compose 首帧之间无闪白、无跳色：
     *
     * - 应用内深色 + AMOLED 开关 → 纯黑（`Theme.YunmeiVibe.Amoled`）
     * - 应用内深色（未开 AMOLED）→ 深色 surface（`Theme.YunmeiVibe.Dark`）
     * - 应用内浅色 → 保持清单主题不变（浅色）
     *
     * `color_mode` / `amoled` 复用 [ThemeController.getAppSettings] 读取，与应用内配色逻辑同源。
     */
    private fun applyStartupTheme() {
        val appSettings = ThemeController.getAppSettings(this)
        val colorMode = appSettings.colorMode
        val systemNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val darkTheme = colorMode.isDark || (colorMode.isSystem && systemNight)
        if (!darkTheme) return
        // `DARK_AMOLED` 为历史遗留的合并模式，与独立的 amoled 开关等价处理。
        val amoled = appSettings.amoled || colorMode.isAmoled
        setTheme(if (amoled) R.style.Theme_YunmeiVibe_Amoled else R.style.Theme_YunmeiVibe_Dark)
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        applyStartupTheme()
        super.onCreate(savedInstanceState)

        // 用户从通知点进应用：取消结束态的延时降级，避免把正在看的通知再改写一次。
        if (intent?.action == NotificationDowngrade.ACTION_FROM_NOTIFICATION) {
            NotificationDowngrade.cancel()
        }

        setContent {
            val viewModel = viewModel<MainActivityViewModel>()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        // 深链导入（yunmeiui://lock_info/…）：冷启动由 onCreate 触发一次，热启动由 onNewIntent 递增计数触发。
        LaunchedEffect(linkImportTick.intValue) {
            if (PendingLockImport.raw.value != null) {
                viewModel.setSelectedMainPage(MainPagerConfig.PAGE_LOCKS)
            }
        }
            val selectedMainPage by viewModel.selectedMainPage.collectAsStateWithLifecycle()
            val appSettings = uiState.appSettings
            val uiMode = uiState.uiMode
            val couiEngine = CouiEngine.resolve(uiMode, uiState.couiLibrary)
            val darkMode = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && isSystemInDarkTheme())

            // 首帧渲染完成之后再预热主题设置的色板缓存（后台线程）：
            // 否则等到进入该二级页时才开始算，重计算会与页面进入动画抢 CPU 造成卡顿，
            // 并让色板出现"先占位、后换色"的观感。预热后进入页面直接命中缓存。
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos { }
                androidx.compose.runtime.withFrameNanos { }
                prewarmThemePaletteCache(
                    context = this@MainActivity,
                    isDark = darkMode,
                    paletteStyle = appSettings.paletteStyle,
                    colorSpec = appSettings.colorSpec,
                )
            }

            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                )
                window.isNavigationBarContrastEnforced = false
                onDispose { }
            }

            // 游客模式：启动一律直接进入主界面，登录页仅作为二级页面按需进入，
            // 不再强制"必须先登录且必须有门锁"。
            val navigator = rememberNavigator(Route.Main)
            // 若因主题相关操作或预测性返回开关发生过 Activity 重建，
            // 这里把用户送回原页面，而不是停在返回栈起点（Route.Main = 首页）。
            LaunchedEffect(Unit) {
                PendingRouteHolder.consume()?.let { route ->
                    if (navigator.current() != route) navigator.push(route)
                }
            }
            val systemDensity = LocalDensity.current
            val density = remember(systemDensity, uiState.pageScale) {
                Density(systemDensity.density * uiState.pageScale, systemDensity.fontScale)
            }

            CompositionLocalProvider(
                LocalNavigator provides navigator,
                LocalDensity provides density,
                LocalColorMode provides appSettings.colorMode.value,
                LocalEnableBlur provides uiState.enableBlur,
                LocalUseProgressiveBlur provides (uiState.blurStyle == SettingsRepository.BLUR_STYLE_PROGRESSIVE),
                LocalEnableFloatingBottomBar provides uiState.enableFloatingBottomBar,
                LocalEnableFloatingBottomBarBlur provides uiState.enableFloatingBottomBarBlur,
                LocalUiMode provides uiMode,
                LocalCouiEngine provides couiEngine,
                LocalSelectMainPage provides viewModel::setSelectedMainPage,
            ) {
                val currentSelectedPage by rememberUpdatedState(selectedMainPage)
                val mainScreenEntry = @Composable {
                    MainScreen(
                        initialPage = currentSelectedPage,
                        pagerInterceptionMode = uiState.pagerInterceptionMode,
                        onPageChanged = viewModel::setSelectedMainPage,
                        onAutoOpenRequested = viewModel::requestAutoOpen,
                        onUpdateCheckRequested = viewModel::checkUpdateOnStartup,
                        autoOpenTrigger = viewModel.autoOpenTrigger,
                    )
                }
                TemplateTheme(appSettings = appSettings, uiMode = uiMode) {
                    // 应用启动自检更新：check_update 开启且存在更高的正式 Release 时弹窗提示。
                    // Debug 包不会产生结果（见 ui/util/UpdateChecker.kt 的 BuildConfig.DEBUG 判断）。
                    val latestVersion by viewModel.latestVersion.collectAsStateWithLifecycle()
                    val updateDownloadState by viewModel.updateDownloadState.collectAsStateWithLifecycle()
                    // 从「安装未知应用」授权页返回时补装：已授权则继续，未授权则静默等待。
                    LifecycleResumeEffect(Unit) {
                        viewModel.retryPendingInstall()
                        onPauseOrDispose { }
                    }
                    // COUI：latestVersion 置空（稍后 / 跳过 / 安装成功）时不能立刻移除节点，
                    // 否则 OverlayDialog 的退场动画被截断。这里缓存最近一次非空更新信息与状态快照，
                    // 常驻组合 UpdateDialog，只把 show 改成 latestVersion != null。
                    var lastUpdateInfo by remember { mutableStateOf<LatestVersionInfo?>(null) }
                    var lastUpdateState by remember { mutableStateOf(updateDownloadState) }
                    if (latestVersion != null) {
                        lastUpdateInfo = latestVersion
                        lastUpdateState = updateDownloadState
                    }
                    val updateDialog: @Composable () -> Unit = {
                        if (uiMode == UiMode.Coui) {
                            val info = latestVersion ?: lastUpdateInfo
                            if (info != null) {
                                val onPrimary = {
                                    if (updateDownloadState is UpdateDownloadState.Ready) {
                                        viewModel.installReadyUpdate()
                                    } else {
                                        viewModel.startUpdateDownload()
                                    }
                                }
                                val onDismissFinished = {
                                    // 退场播完后清掉视觉快照；期间若已有新版本则不动。
                                    if (latestVersion == null) {
                                        lastUpdateInfo = null
                                        lastUpdateState = UpdateDownloadState.Idle
                                    }
                                }
                                val snapshotState =
                                    if (latestVersion != null) updateDownloadState else lastUpdateState
                                if (couiEngine == CouiEngine.CouiItos) {
                                    ItosUpdateDialog(
                                        info = info,
                                        state = snapshotState,
                                        onSkip = viewModel::skipCurrentVersion,
                                        onLater = viewModel::dismissUpdate,
                                        onPrimary = onPrimary,
                                        show = latestVersion != null,
                                        onDismissFinished = onDismissFinished,
                                    )
                                } else {
                                    UpdateDialog(
                                        info = info,
                                        state = snapshotState,
                                        onSkip = viewModel::skipCurrentVersion,
                                        onLater = viewModel::dismissUpdate,
                                        onPrimary = onPrimary,
                                        show = latestVersion != null,
                                        onDismissFinished = onDismissFinished,
                                    )
                                }
                            }
                        } else {
                            latestVersion?.let { info ->
                                UpdateDialog(
                                    info = info,
                                    state = updateDownloadState,
                                    onSkip = viewModel::skipCurrentVersion,
                                    onLater = viewModel::dismissUpdate,
                                    onPrimary = {
                                        if (updateDownloadState is UpdateDownloadState.Ready) {
                                            viewModel.installReadyUpdate()
                                        } else {
                                            viewModel.startUpdateDownload()
                                        }
                                    },
                                )
                            }
                        }
                    }
                    // 稳定化 NavDisplay 参数：主题热切换（莫奈开关等）时参数引用保持不变，
                    // NavDisplay 被 strong skipping 跳过，避免导航场景/手势状态 churn
                    // 导致的 stale 手势误派发（navigationevent b/375343407）。
                    val navOnBack = remember(navigator) {
                        {
                            // 返回键兜底：
                            // - 多级栈 → 正常出栈；
                            // - 只剩登录页（旧版本状态恢复等异常情况）→ 强清导航栈回到主界面
                            //   （等价于 FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK 跳转）；
                            // - 只剩主界面 → 交给系统默认行为（退出应用）。
                            when {
                                navigator.backStackSize() > 1 -> navigator.pop()
                                navigator.current() is Route.Login -> navigator.replaceAll(listOf(Route.Main))
                                else -> finish()
                            }
                        }
                    }
                    // 预测性返回：档位/方向来自设置；开关关闭 = InstallerX 上游的「无」档
                    // （不启用返回动画，并由下面 entry 内的 NavigationBackHandler 拦掉手势，页面不再跟随手指位移）。
                    val predictiveBackAnimation = if (uiState.predictiveBackEnabled) {
                        PredictiveBackAnimation.fromValueOrDefault(uiState.predictiveBackAnimation)
                    } else {
                        null
                    }
                    val predictiveBackExitDirection =
                        PredictiveBackExitDirection.fromValueOrDefault(uiState.predictiveBackExitDirection)
                    // 过渡与效果全部来自上游：档位由 installerNavTransition 原样分发，
                    // 「无」档由开关映射到 NoPredictiveBackTransition。
                    val navTransition = remember(predictiveBackAnimation, predictiveBackExitDirection) {
                        if (predictiveBackAnimation == null) {
                            NoPredictiveBackTransition
                        } else {
                            installerNavTransition(predictiveBackAnimation, predictiveBackExitDirection)
                        }
                    }
                    // 圆角裁剪与上游一致：AOSP / 缩放 / 经典整屏圆角，「无」/ Miuix 仅起始边圆角。
                    // 半径直接取上游的 rememberDeviceCornerRadius（API 31+ 读 RoundedCorner，
                    // 低版本回退系统 rounded_corner_radius_bottom / rounded_corner_radius 资源）；
                    // 设备读不到圆角时用上游兜底值 32.dp，保证「无」/ Miuix 档也不会丢失起始边裁剪。
                    val roundAllCorners = predictiveBackAnimation == PredictiveBackAnimation.AOSP ||
                        predictiveBackAnimation == PredictiveBackAnimation.SCALE ||
                        predictiveBackAnimation == PredictiveBackAnimation.CLASSIC
                    val navCornerRadius = rememberDeviceCornerRadius(defaultRadius = 32.dp)
                    // 底色跟随当前 UI 体系的动态配色（不写死 RGB）：Material 走 Monet 的 surfaceContainer，
                    // Miuix 走 MiuixTheme 的 surface。
                    val navBackdropColor = when (uiMode) {
                        UiMode.Material -> MaterialTheme.colorScheme.surfaceContainer
                        UiMode.Miuix -> MiuixTheme.colorScheme.surface
                        // COUI 页面底色取自当前引擎的主题，导航裁剪底色跟随它。
                        UiMode.Coui -> if (couiEngine == CouiEngine.CouiItos) {
                            com.itos.coui.theme.CouiTheme.colorScheme.background
                        } else {
                            COUITheme.colorScheme.background
                        }
                    }
                    val navEffects = remember(navCornerRadius, roundAllCorners, navBackdropColor) {
                        NavDisplayEffects(
                            enableCornerClip = true,
                            cornerClipRadius = navCornerRadius,
                            cornerClipMode = if (roundAllCorners) NavCornerClipMode.All else NavCornerClipMode.Leading,
                            dimAmount = 0.5f,
                            backdropColor = navBackdropColor,
                            blockInputDuringTransition = false,
                        )
                    }
                    // 横移返回手势：由偏好开关门控；手势识别在 miuix-nav 内部完成
                    // （与 KernelSU 一致：偏好值 → NavSwipeDirection → entry(swipeDismiss = …)）。
                    val swipeBackDirection = if (uiState.enableSwipeDismiss) {
                        when (LocalLayoutDirection.current) {
                            LayoutDirection.Rtl -> NavSwipeDirection.RightToLeft
                            LayoutDirection.Ltr -> NavSwipeDirection.LeftToRight
                        }
                    } else {
                        NavSwipeDirection.None
                    }
                    val interceptPredictiveBack =
                        predictiveBackAnimation == null && navigator.backStackSize() > 1

                    val navDisplay = @Composable {
                        NavDisplay(
                            backStack = navigator.backStack,
                            onBack = navOnBack,
                            transition = navTransition,
                            effects = navEffects,
                        ) {
                            entry<Route.Main> { mainScreenEntry() }
                            entry<Route.Login>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { LoginScreen() }
                            }
                            entry<Route.VisualAndTheme>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { VisualAndThemeScreen() }
                            }
                            entry<Route.SoftwareUpdate>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { SoftwareUpdateScreen() }
                            }
                            entry<Route.InteractionAndGestures>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { InteractionAndGesturesScreen() }
                            }
                            entry<Route.UnlockSettings>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { UnlockSettingsScreen() }
                            }
                            entry<Route.CodeAndSignSettings>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { CodeAndSignSettingsScreen() }
                            }
                            entry<Route.About>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { AboutScreen() }
                            }
                            entry<Route.OpenSourceLicense>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) { LicenseScreen() }
                            }
                            entry<Route.LockDetail>(swipeDismiss = swipeBackDirection) { route ->
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    LockDetailScreen(route.label)
                                }
                            }
                            // 这个页面的入口是门锁卡片左下角的小胶囊按钮，紧贴屏幕左侧；
                            // 开启横移返回后，点按时的轻微横向抖动会被当成返回手势，表现为
                            // 「一进页面就自动退回」。群组成员不是高频滑动返回的页面，单独关掉。
                            entry<Route.DormMembers>(swipeDismiss = NavSwipeDirection.None) { route ->
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    DormMembersScreen(route.label)
                                }
                            }
                            entry<Route.UnlockRecords>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    UnlockRecordsScreen()
                                }
                            }
                            entry<Route.Profile>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    ProfileScreen(
                                        onBack = navOnBack,
                                        onAddAccount = { navigator.push(Route.Login) },
                                        onResetPassword = { navigator.push(Route.ResetPassword) },
                                        onChangePhone = { navigator.push(Route.ChangePhone) },
                                        onAccountDestroyed = {
                                            navigator.replaceAll(listOf(Route.Login))
                                        },
                                    )
                                }
                            }
                            entry<Route.ResetPassword>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    ResetPasswordScreen()
                                }
                            }
                            entry<Route.ChangePhone>(swipeDismiss = swipeBackDirection) {
                                InstallerNavEntry(interceptPredictiveBack, navOnBack) {
                                    // 换绑成功后会话已被清空，直接回登录页重新认证，不做 pop。
                                    ChangePhoneScreen(onChanged = { navigator.replaceAll(listOf(Route.Login)) })
                                }
                            }
                        }
                    }

                    when (uiMode) {
                        // 外层 Scaffold 只负责铺底色：不应用它的 paddingValues、也不消费窗口 insets，
                        // 否则内层二级页的 Scaffold 拿到的 safeDrawing 会被扣成 0，标题栏会钻到状态栏下面。
                        UiMode.Material -> {
                            updateDialog()
                            androidx.compose.material3.Scaffold(
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            ) { navDisplay() }
                        }
                        UiMode.Miuix -> {
                            updateDialog()
                            Scaffold(
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            ) { navDisplay() }
                        }
                        // COUI：外层用官方 Scaffold 铺主题底色，并充当全应用的弹层宿主。
                        // 页面自己的 COUI Scaffold 只负责页内弹层；页面之外（rememberConfirmDialog
                        // 这类在模板外组合的确认框）需要渲染到根 Scaffold 的弹层列表里才能显示。
                        //
                        // 材质：弹层宿主在根 Scaffold 内部，只有根这一层也提供 [CouiBackdropHost]，
                        // 在页面模板之外组合的弹层（门锁详情的删除确认 / AES 密钥框、开锁设置的
                        // 三级危险警告、根级更新弹窗）才能拿到 LocalCouiBackdrop，进而启用
                        // couiDialogBlur / 透明底 / 材质描边；否则它们只能退化成纯色不透明面板。
                        // 录制的范围是 navDisplay 的全部内容（整页，不含弹层自身），由外层
                        // CouiBackdropHost 的 LayerBackdrop 承载。
                        UiMode.Coui -> if (couiEngine == CouiEngine.CouiItos) {
                            // Itos 引擎：根壳只负责铺底色并充当路由容器；全局消息宿主由
                            // MainScreen 自己的 M3 Scaffold 承载，更新弹窗走 ItosUpdateDialog。
                            androidx.compose.material3.Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    navDisplay()
                                    updateDialog()
                                }
                            }
                        } else CouiBackdropHost { backdrop ->
                            val materialBlurProvider = rememberCouiMaterialBlurProvider(backdrop)
                            CouiScaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = COUITheme.colorScheme.background,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .couiRecordBackdrop(backdrop),
                                ) {
                                    // COUI 2.3.0 材质模糊 provider：必须放在根 Scaffold 的 content 内，
                                    // 不能包住 CouiScaffold 调用——官方 Scaffold 以调用处能否读到
                                    // LocalPopupMaterialBlur 判断弹层宿主是否落在页面录制层内
                                    // （Scaffold.kt:120），包在外面会让所有列表弹窗退化成不透明。
                                    // 弹层宿主（popup host）在根 Scaffold 内部、录制 Box 之外，
                                    // 采样的是这里的 backdrop（navDisplay 的整页内容，不含弹层自身）。
                                    // 页面内的弹窗调用点也会被页面模板自己的 provider 覆盖。
                                    CompositionLocalProvider(
                                        LocalPopupMaterialBlur provides materialBlurProvider,
                                        LocalPanelMaterialBlur provides materialBlurProvider,
                                    ) {
                                        navDisplay()
                                        updateDialog()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // 同 onCreate：从通知点进来时取消结束态降级。
        if (intent.action == NotificationDowngrade.ACTION_FROM_NOTIFICATION) {
            NotificationDowngrade.cancel()
        }
        // 深链已由 AddLockLinkActivity 写入 PendingLockImport：这里只需触发一次重查（切页在组合内完成）。
        if (PendingLockImport.raw.value != null) linkImportTick.intValue++
    }

    /** 深链导入的"重查触发器"：递增即让组合内的 LaunchedEffect 重新检查 PendingLockImport。 */
    private val linkImportTick = mutableIntStateOf(0)
}

/**
 * 上游 InstallerX `ui/navigation/InstallerNavContainer.kt` 中 InstallerNavEntry 的原样照搬：
 * 「无」档（本项目 = 预测性返回开关关闭）时用 navigationevent 的 NavigationBackHandler 吃掉返回手势，
 * 页面不跟随手指位移、也不播系统预测性返回动画。
 */
@Composable
private fun InstallerNavEntry(
    interceptPredictiveBack: Boolean,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = interceptPredictiveBack,
        onBackCompleted = onBack,
    )
    content()
}

val LocalMainPagerState = staticCompositionLocalOf<MainPagerState> { error("LocalMainPagerState not provided") }

/**
 * 由主界面之外的页面（首页 Banner、深链导入等）请求切换底栏页。
 *
 * 底栏三个页面是同级 Pager 而不是路由栈，「切页」必须走 ViewModel 的 selectedMainPage，
 * 再让 `MainScreen` 观测到变化后驱动 Pager；直接拿 MainPagerState 滚动在跨屏重建后容易失联。
 */
val LocalSelectMainPage = staticCompositionLocalOf<(Int) -> Unit> { {} }

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainScreen(
    initialPage: Int = 0,
    pagerInterceptionMode: Int = 1,
    onPageChanged: (Int) -> Unit = {},
    onAutoOpenRequested: () -> Unit = {},
    onUpdateCheckRequested: () -> Unit = {},
    autoOpenTrigger: kotlinx.coroutines.flow.StateFlow<Long> = kotlinx.coroutines.flow.MutableStateFlow(0L),
) {
    val navController = LocalNavigator.current
    val enableBlur = LocalEnableBlur.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { MainPagerConfig.PAGE_COUNT })
    val mainPagerState = rememberMainPagerState(pagerState)
    // 外部入口（首页 Banner、深链导入）改写 ViewModel 的 selectedMainPage 后，
    // MainScreen 以新的 initialPage 重组：这里把 Pager 跟过去。只在两者不一致时动作，
    // 用户滑动与底栏点击仍走各自原有的路径，不会互相覆盖。
    LaunchedEffect(initialPage) {
        val target = MainPagerConfig.coercePage(initialPage)
        if (mainPagerState.pagerState.currentPage != target) {
            mainPagerState.animateToPage(target)
        }
    }
    // 页面切换手势：跨轴拦截（CrossAxisInterceptor）档需要按 miuix 官方示例配套调整 pager
    // （见 ui-reference/miuix-0.9.4/example/shared/src/commonMain/kotlin/AppContent.kt:758-768）
    val interceptPagerGestures = PagerInterceptionMode.entries.getOrElse(pagerInterceptionMode) {
        PagerInterceptionMode.Native
    } == PagerInterceptionMode.CrossAxisInterceptor
    // 原生连接：非跨轴档时交回 Compose 默认实现
    val nativePagerConnection = PagerDefaults.pageNestedScrollConnection(mainPagerState.pagerState, Orientation.Horizontal)
    // 跨轴拦截档由 PagerGestureNestedScrollConnection 接管，故关闭 pager 自身的滚动
    // userScrollEnabled 原本恒为 true（没有任何地方把它置 false），这里直接内联成常量语义。
    val pagerScrollEnabled = !interceptPagerGestures
    // TapToHalt（iOS 风格）分支要求 flingTracker != null，否则该档等价于不做任何处理：
    // 这里显式 remember 并传入，避免落到“未传 tracker 的重载”而静默失效。
    val pagerFlingTracker = remember { PagerFlingTrackerConnection() }
    val uiMode = LocalUiMode.current
    val couiEngine = LocalCouiEngine.current
    val surfaceColor = when (uiMode) {
        UiMode.Material -> MaterialTheme.colorScheme.surface // Blur is not used in Material, this is just a placeholder
        UiMode.Miuix -> MiuixTheme.colorScheme.surface
        UiMode.Coui -> if (couiEngine == CouiEngine.CouiItos) {
            MaterialTheme.colorScheme.background
        } else {
            COUITheme.colorScheme.background
        }
    }
    val blurBackdrop = rememberBlurBackdrop(enableBlur)

    val backdrop = rememberLayerBackdrop {
        drawRect(surfaceColor)
        drawContent()
    }

    val settledPage = mainPagerState.pagerState.settledPage
    LaunchedEffect(settledPage) {
        onPageChanged(settledPage)
    }

    val currentPage = mainPagerState.pagerState.currentPage
    LaunchedEffect(currentPage) {
        mainPagerState.syncPage()
    }

    // 自动开门：每次进入主界面检查一次，同一进程内只触发一次（由 MainActivityViewModel 消费标记保证）。
    // 启动自检更新：同一进程内也只触发一次，受设置页「检查更新」开关控制。
    LaunchedEffect(Unit) {
        onAutoOpenRequested()
        onUpdateCheckRequested()
    }

    // 自动开门触发后，把 Pager 切回「首页」，由 HomePager 消费触发值执行开门。
    val autoTrigger by autoOpenTrigger.collectAsStateWithLifecycle()
    LaunchedEffect(autoTrigger) {
        if (autoTrigger > 0 && mainPagerState.selectedPage != MainPagerConfig.PAGE_HOME) {
            mainPagerState.animateToPage(MainPagerConfig.PAGE_HOME)
        }
    }

    MainScreenBackHandler(mainPagerState, navController)

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val useNavigationRail = isLandscape &&
        !(uiMode == UiMode.Coui && couiEngine == CouiEngine.CouiItos) &&
        !(uiMode == UiMode.Miuix && enableFloatingBottomBar)

    CompositionLocalProvider(
        LocalMainPagerState provides mainPagerState,
        // 主外壳各主题分支的 Scaffold 都挂了 GlobalMessageHost，
        // 标记后嵌套的 COUI 页面模板不再挂第二个宿主，防止争抢 UiMessageBus。
        LocalGlobalMessageHostProvided provides true,
    ) {
        val contentReady = true
        val pagerContent = @Composable { bottomInnerPadding: Dp, couiBackdrop: CouiLayerBackdrop? ->
            Box(modifier = if (blurBackdrop != null) Modifier.layerBackdrop(blurBackdrop) else Modifier) {
                HorizontalPager(
                    // 页面切换手势三档：Native / CrossAxisInterceptor / TapToHalt（miuix 的 PagerInterceptionMode）
                    // 与「横移返回手势」（miuix-nav 的 NavSwipeDirection）及「预测性返回」互不干扰
                    modifier = Modifier
                        .pagerGestureOverride(
                            pagerState = mainPagerState.pagerState,
                            mode = pagerInterceptionMode,
                            flingTracker = pagerFlingTracker,
                            enabled = true,
                        )
                        .couiRecordBackdrop(couiBackdrop)
                        .then(if (enableFloatingBottomBar && enableFloatingBottomBarBlur) Modifier.layerBackdrop(backdrop) else Modifier),
                    state = mainPagerState.pagerState,
                    beyondViewportPageCount = if (contentReady) 1 else 0,
                    userScrollEnabled = pagerScrollEnabled,
                    pageNestedScrollConnection = if (interceptPagerGestures) PagerGestureNestedScrollConnection else nativePagerConnection,
                ) { page ->
                    val isCurrentPage = page == settledPage
                    when (page) {
                        MainPagerConfig.PAGE_HOME -> if (isCurrentPage || contentReady) HomePager(navController, bottomInnerPadding, isCurrentPage, autoOpenTrigger)
                        MainPagerConfig.PAGE_LOCKS -> if (isCurrentPage || contentReady) LocksPager(navController, bottomInnerPadding, isCurrentPage)
                        MainPagerConfig.PAGE_SETTINGS -> if (isCurrentPage || contentReady) SettingPager(navController, bottomInnerPadding)
                    }
                }
            }
        }

        if (useNavigationRail) {
            val startInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Start)
            val navBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    snackbarHost = { GlobalMessageHost() },
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row {
                        SideRail(
                            blurBackdrop = blurBackdrop,
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding, null)
                        }
                    }
                }

                UiMode.Miuix -> Scaffold(
                    snackbarHost = { GlobalMessageHost() },
                ) { _ ->
                    Row {
                        SideRail(
                            blurBackdrop = blurBackdrop,
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding, null)
                        }
                    }
                }

                UiMode.Coui -> if (couiEngine == CouiEngine.CouiItos) {
                    androidx.compose.material3.Scaffold(
                        snackbarHost = { ItosMessageHost() },
                        containerColor = MaterialTheme.colorScheme.background,
                    ) { _ ->
                        Row {
                            SideRail(
                                blurBackdrop = blurBackdrop,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .consumeWindowInsets(startInsets)
                            ) {
                                pagerContent(navBarBottomPadding, null)
                            }
                        }
                    }
                } else CouiScaffold(
                    snackbarHost = { GlobalMessageHost() },
                    containerColor = COUITheme.colorScheme.background,
                ) { _ ->
                    Row {
                        SideRail(
                            blurBackdrop = blurBackdrop,
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding, null)
                        }
                    }
                }
            }
        } else {
            val bottomBar = @Composable { couiBackdrop: CouiLayerBackdrop? ->
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BottomBar(
                        blurBackdrop = blurBackdrop,
                        backdrop = backdrop,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        couiBackdrop = couiBackdrop,
                    )
                }
            }

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    snackbarHost = { GlobalMessageHost() },
                    bottomBar = { bottomBar(null) },
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding(), null)
                }

                // COUI：外壳录一份「不含底栏」的页面层交给浮动底栏采样（凝光 + 背景模糊），
                // 同时把底栏可见性下发给页面，面板打开时底栏让位，避免面板被底栏压住。
                UiMode.Coui -> if (couiEngine == CouiEngine.CouiItos) {
                    // Itos 引擎：M3 Scaffold + ItosBottomBar + ItosMessageHost，绝不落到 suqi8 的
                    // CouiBackdropHost / CouiScaffold / GlobalMessageHost。
                    androidx.compose.material3.Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { ItosMessageHost() },
                        bottomBar = { ItosBottomBar() },
                        containerColor = MaterialTheme.colorScheme.background,
                    ) { innerPadding ->
                        pagerContent(innerPadding.calculateBottomPadding(), null)
                    }
                } else CouiBackdropHost { couiBackdrop ->
                    val couiBottomBarState = remember { CouiBottomBarState() }
                    // 弹层打开时底栏让位，Scaffold 的 innerPadding.bottom 会从底栏高度塌成系统栏 inset。
                    // 这里只把底部 inset 往大里记（底栏可见时是底栏高度，隐藏时是系统栏 inset），
                    // 页面始终用这个缓存值，底部留白不随弹层开关变化；
                    // 否则列表底部 padding 突然变小，滚动位置会被 anchor 调整而跳动。
                    val pageBottomPadding = remember { mutableStateOf(0.dp) }
                    CompositionLocalProvider(LocalCouiBottomBarState provides couiBottomBarState) {
                        CouiScaffold(
                            snackbarHost = { GlobalMessageHost() },
                            bottomBar = { if (!couiBottomBarState.hidden) bottomBar(couiBackdrop) },
                            containerColor = COUITheme.colorScheme.background,
                        ) { innerPadding ->
                            val innerBottomPadding = innerPadding.calculateBottomPadding()
                            if (innerBottomPadding > pageBottomPadding.value) {
                                pageBottomPadding.value = innerBottomPadding
                            }
                            pagerContent(pageBottomPadding.value, couiBackdrop)
                        }
                    }
                }

                else -> Scaffold(
                    snackbarHost = { GlobalMessageHost() },
                    bottomBar = { bottomBar(null) },
                ) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding(), null)
                }
            }
        }
    }
}

@Composable
private fun MainScreenBackHandler(
    mainState: MainPagerState,
    navController: Navigator,
) {
    val isPagerBackHandlerEnabled by remember {
        derivedStateOf {
            navController.current() is Route.Main && navController.backStackSize() == 1 && mainState.selectedPage != 0
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = {
            mainState.animateToPage(0)
        }
    )
}
