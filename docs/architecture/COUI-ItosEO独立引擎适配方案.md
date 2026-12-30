# COUI-ItosEO 独立引擎适配方案

> 状态：当前实现记录（2026-12-30，第四轮全量对照与收口后）。云莓的 COUI 主题有两条互不混用的渲染路径：默认的 COUI-suqi8 与基于 COUI-Kit（`com.itos.coui`）的 COUI-ItosEO。本文记录路由边界、主题与组件策略、页面覆盖和验收口径。

## 1. 需求与边界

- 主题风格仍为 Material / Miuix / COUI 三值；只有 `UiMode.Coui` 读取 `couiLibrary`。
- `couiLibrary` 只有两个有效值：`suqi8`（默认）与 `itos`。历史实验值 `coui_kit` 在读取时归一为 `suqi8`，写入只接受枚举值。
- 仅 `UiMode.Coui` 且选择 Itos 时走 COUI-ItosEO；Material / Miuix 页面、图标、主题与「COUI 开源库」选择项互不影响。
- Itos 路径只使用 `com.itos.coui.*`、Compose / Material3 基础组件与云莓业务结构；不引用 suqi8 的组件、token、图标、弹层、消息宿主或模糊实现。
- 依赖与工具链：COUI-Kit `17.0.2-alpha2`（JitPack 独占仓库 `com.github.itoseo.coui-kit:coui`）、`minSdk 31`（Android 12，Kit 强制下限，禁止 `overrideLibrary`）、`compileSdk 37` + `compileSdkMinor 1`、Kotlin `2.4.20`；不升级 Miuix、Compose BOM、material3、materialKolor、FastBle。
- 蓝本为 `ui-reference/KernelSU-ItosEO` 的“一次切换主题 + 并行实现 + 入口按引擎分派”模式；Kit 自身 API 以 `ui-reference/COUI-Kit/coui` 源码为准。参考工程没有的云莓特有页面与业务块，用 Kit 官方组件按同一风格组合。

## 2. 运行时路由

`ui/engine/CouiEngine.kt` 定义四引擎路由：

```kotlin
sealed interface CouiEngine {
    data object Material : CouiEngine
    data object Miuix : CouiEngine
    data object CouiSuqi8 : CouiEngine
    data object CouiItos : CouiEngine
    companion object { fun resolve(mode: UiMode, library: CouiLibrary): CouiEngine }
}
val LocalCouiEngine = staticCompositionLocalOf { CouiEngine.CouiSuqi8 }
```

- `MainActivity` 在根部注入 `LocalCouiEngine provides CouiEngine.resolve(uiMode, uiState.couiLibrary)`。
- `TemplateTheme`、根壳、底栏、消息宿主、公共组件门面、弹窗与更新弹窗按 `LocalCouiEngine` 穷举分派。
- `LocalUiMode` 继续承载主题 / Monet / 系统栏；`CouiLibrary` 是持久化偏好，组件只读 `LocalCouiEngine`。
- 选择器位于「设置 → 视觉与主题」，仅 COUI 主题显示，选项为「COUI-suqi8（默认）」与「COUI-ItosEO」。

## 3. 独立引擎包与依赖方向

```
ui/engine/CouiEngine.kt                 四引擎路由与 CompositionLocal
ui/engine/coui/itos/
  ItosTheme.kt                          主题、语义 token、文字样式；Kit CouiTheme 接入
  ItosIcons.kt                          云莓语义图标目录；来源含本地化的 suqi8 矢量、ItosEO Material 与 Kit CouiIcons
  ItosCouiVectors.kt                    从 suqi8 扩展图标本地化的 ImageVector（不引入 suqi8 包）
  ItosComponents.kt                     Kit 基础控件与输入 / 设置行适配
  ItosTemplates.kt                      页面骨架、内容 padding、顶栏折叠与退场宿主
  ItosDialogs.kt                        Kit 确认 / 列表 / 加载弹窗与输入组合
  ItosSheets.kt                         Kit 底部面板与菜单
  ItosBottomBar.kt                      API 34+ Kit NavigationBar，API 31–33 / 渲染器不可用回退 Kit 风格胶囊
  ItosMessageHost.kt                    M3 Snackbar + Kit 配色的全局提示宿主
  ItosUpdateDialog.kt                   更新弹窗
  pages/<screen>/...                    17 个 COUI 页面的 Itos 实现
```

- 页面层按 `LocalCouiEngine` 在 `*Itos` 与既有 `*Coui` 之间选择；Material / Miuix 分支不变。
- 现有 suqi8 文件不搬迁、不改行为。通用 `App*` 门面仍在 `ui/component/common/`，按 `LocalCouiEngine` 分派；原临时 `component/couikit` 目录已删除，Kit 实现全部收口到 `ui/engine/coui/itos/`。
- 边界由静态检索复核：Itos 目录不得出现 `io.github.suqi8` 的 import；`component/couikit` 与旧 `CouiKit` 命名只应存在于历史说明中。

## 4. 主题与语义 token

- 色源统一来自 `rememberAppThemeColors(appSettings)`（Material Monet 与 Miuix 共用同一源）。Itos 将它映射为 Kit `CouiColorScheme`（accent / onAccent / surface / container / card / menuSurface / outline 等），再交给 Kit `CouiTheme`。
- 主题结构对齐 ItosEO `Theme/CouiTheme.kt`：`MaterialExpressiveTheme(colorScheme, MotionScheme.expressive(), ItosShapes, ItosTypography)` 外层提供 Material 角色、形状 8 / 12 / 14 / 18 / 28dp 与文字；内部 `ProvideCouiMenuBackdrop` → 页面背景 → `CouiTheme(darkTheme, colorScheme, typography)`，窗口采样源支撑 Kit 对话框、菜单、顶栏与底栏材质。`YunMeiApp.onCreate` 在组合任何 Kit 组件前调用 `Coui.initialize(defaultStyle = CouiMaterial3Style())`，让未显式传主题的 Kit 弹层/菜单从宿主主题取色与字阶。
- Material 角色由 Coui 角色派生：`primary = accentOnSurface`、`onPrimary = onAccent`、`secondary = onSurfaceVariant`、`secondaryContainer = container`、`tertiary = accentOnSurface`，并补齐 `*Fixed*` 系列；表面 / 容器 / error 与参考 `withCouiSurfaces` 同构。Kit 缺少的 warning / success / link / disabled 等由 Material / Coui 角色派生，不写死 RGB。
- 标准控件文案走 Kit `Text(kind = CouiTextKind)`（`ItemTitle` / `ItemSummary` / `ItemValue` / `GroupTitle` / `GroupFooter` / `TopBar` / `Button` 等）；`ItosTextStyles`（displayM / headline / body / button / caption）与 `ItosText` 是页面迁移期的兼容门面，由 `MaterialTheme.typography` 派生，不作为 Kit 组件的字阶来源。页面用 `ItosTheme.colorScheme`、`ItosTheme.textStyles` 与 Kit 控件，不读取 suqi8 token。
- `ItosColorScheme` 在 Kit 角色上补齐语义槽：`labelPrimary`（onSurface）、`labelSecondary`（onSurfaceVariant）、`labelTertiary`（onSurface 50%）、`disabledContent`（onSurface 30%，禁用标题/摘要/图标）、`disabledButton`（onSurface 38%，禁用按钮/箭头）。共享行组件显式选择角色，不依赖 Kit `Text` 默认的 onSurface。
- 深色三档、AMOLED、Monet、种子色、色彩风格与页面缩放继续由现有偏好驱动；Itos 只消费解析后的颜色与主题状态。

## 5. 页面骨架、导航与提示

- `ItosScreenTemplate` / `ItosLazyScreenTemplate` 对齐 ItosEO 的 `ManagerPageScaffold` / `ExpressiveScaffold` / `ManagerTopAppBar`：M3 `Scaffold` 只做布局与 insets；顶栏用 Kit `LargeTopAppBar`（ExitUntilCollapsed 大标题）与 `exitUntilCollapsedScrollBehavior`；内容通过 `LocalItosPageContentPadding` 取内边距。顶栏返回键按 ItosEO `TopBarBackButton` 使用 22dp `ic_itos_back` 矢量，API 34+ 走 Kit `TopAppBarButton` 的材质/轮廓光/阴影；不可用时回退为 48dp 触控区、40dp 圆形 `container` 反馈底与 `couiButtonFeedback`。滚动统一接 Kit 原生行为：非懒加载页用 `Modifier.couiVerticalScroll(rememberScrollState())`，`ItosLazyScreenTemplate` 与宿舍成员列表的 `LazyColumn` 用 `rememberCouiOverscrollEffect()`，不再使用平台默认 `verticalScroll`。
- 页面正文用 `rememberCouiBackdrop` 录制，`couiBackdrop` 与 `ProvideCouiBackdrop` 同时提供给顶栏、正文、底栏操作区与页面内浮层；顶栏采样排除自身，不出现自采样。
- 底栏：`ItosBottomBar` 在 API 34+ 使用 Kit `NavigationBar`（默认三槽 `CouiFloatingRenderer()`）与 Kit 形状 / 颜色；API 31–33 或渲染器初始化失败时，回退到自绘 Kit 风格胶囊行（`CouiCapsuleShape`、`couiButtonFeedback`、Kit 语义色与 `CouiTheme.typography.label`），不使用 M3 `NavigationBar`。底栏三个入口为首页 / 门锁 / 设置；首页选中/未选复用 ItosEO 的 `manager_coui_home` / `manager_coui_home_outline` 矢量（`ic_itos_home(_outline)`），设置选中/未选为 `CouiIcons.Filled.Setting` / `Outlined.Setting`，门锁使用单态 `CouiIcons.Filled.Lock`，选中由胶囊底与 Kit 选中着色表达。
- 全局提示：Kit 无 Snackbar；Itos 宿主在 M3 `Scaffold` 的 `snackbarHost` 槽中放 `ItosMessageHost`（M3 `SnackbarHost` + Kit 配色）。有底栏时由 Scaffold 自动把消息摆到底栏之上；无底栏页面补 `navigationBarsPadding()`。根壳声明全局宿主时页面不再重复挂载。

## 6. 组件、弹层与缺口决策

- **卡片与分组**：页面组使用 Kit `Group` / `Item` / `Divider`；有图标行用 56dp `startIndent`，纯文本链接组用默认 16dp。`AppCard` 保留跨主题门面，Itos 分支用 Kit `Group` + 分隔线。
- **常用控件**：`ItosButton` 把 `ItosButtonColors` 显式映射到 Kit `CouiButtonColors`；`AppDropdown` 使用 Kit `Item` + `couiMenuAnchor` + Kit `Menu`，尾随值为 End 对齐、单行省略，展开与选中都触发 VirtualKey 触感；`AppSlider` 使用 Kit `Slider` 并保留 keyPoints 吸附，默认是独立 Tonal 卡片，`embedded = true` 时嵌入 Kit 风格列表行，不再弹出数值输入对话框；`AppSettingItem` 的 Itos 分支由整行唯一 `toggleable(Role.Switch)` 持有 Switch 语义与点击，开关通过共享 `MutableInteractionSource` 和 `onCheckedChange = null` 只负责外观与拖动，点击按应用震动策略触发一次触感、拖动由 Kit Switch 触发。文本输入使用 Kit `TextField`；Kit 当前没有 `isError`，该项登记为缺口。
- **弹窗**：`AppConfirmDialog` / `SteppedWarningDialog` / `ItosAlertDialog` / `ItosListDialog` 在 Itos 下走 Kit `Dialog` 与 `CouiDialogDefaults.material(dark)`；`ItosAlertDialog` / `ItosListDialog` 的 `customContent` 不得再套垂直 `verticalScroll`，因为 Kit `Dialog` 的 content 槽已经提供受屏高约束的滚动区。退场期间只执行一次确认业务；更新弹窗 `ItosUpdateDialog` 保留 `show` / `onDismissFinished`，曾显示过才在退场后触发回调。
- **底部面板与菜单**：`ItosActionSheet` / `ItosSendLogSheet` 使用 Kit `BottomSheet`；Kit 面板要求正文自带滚动时传 `scrollableContent=false`。扫码 / 粘贴菜单、头像选择菜单、群组电话菜单、备份还原与发送日志面板在 Itos 页面都走对应的 Kit 分支。
- **步骤警告与备份密码弹窗**：`SteppedWarningDialog` 的 Itos 分支与 `BackupRestoreSection` 的 Itos 密码弹窗都把内容放进 Kit `Dialog` 的滚动槽，标题 / 正文 / 按钮条位置与内边距按 Kit 对话框规范，不额外叠加滚动或自绘容器。
- **图标**：`ItosIcons` 是统一语义目录，来源优先级为：云莓对应语义在 suqi8 COUI 中有图标时以 suqi8 为准，suqi8 扩展矢量本地化为 `ItosCouiVectors` / `ItosExtendedIcons`（含 Contacts、Notes、Unlock、Download、Split、Theme、Layers、ScreenCapture 等）→ suqi8 用 Material 或没有对应图标时保留 ItosEO 实际使用的 Material / `manager_coui_*` 矢量（底栏 Home 为 `ic_itos_home(_outline)`，Working / Report / Update / About 等为 `ic_itos_*`）→ 两者都没有的云莓产品语义才查 COUI-Kit `CouiIcons`，仍无来源的保留 Material 并登记。页面与 `App*` 中间件的 Itos 分支不得直接引用 `Icons.*`；Kit 下载的 `coui-icons` 与 `coui-material3` 均与 `coui` 同版本 `17.0.2-alpha2`。逐项来源与缺口见 `handoff/itos-round4/audit-common.md` 及 `closure.md`。
- **进度与 API 门控**：Kit 进度条 `@RequiresApi(33)`，API 33+ 用 Kit `ProgressBar`，API 31–32 用 M3 `LinearProgressIndicator` / Circular 适配；底栏按 API 34 门控，低于 34 走 Kit 风格胶囊回退。API 31–33 的降级路径不影响其它主题。
- **第四轮对齐后的通用规则**（逐项证据见 `handoff/itos-round4/closure.md` 与各 `audit-*.md`）：
  - `AppCard` 的 Itos 分支按 ItosEO `CouiListGroup` 裁剪 Kit `Group` 自带的左右 16dp 外边距与顶部 12/16dp 间距，改为组件自带的 16dp 页边距与 13dp 底部间距；首末可见行通过 `LocalItosListEdges` 补 2dp 圆角安全间距，`AppSettingItem` / `AppSettingRow` / `AppDropdown` 读取该补偿，`SettingsItos` 另提供 `LocalItosListIconScale = 0.95f`。
  - 首页状态卡使用 `ItosIcons.Working`（ItosEO `manager_coui_working`）、`ItosIcons.Block`（有锁但未设默认）、`MaterialTheme.shapes.large` 与 `contentColorFor(containerColor)`，不显示额外尾部箭头；语义色与三态业务保持 suqi8 等价。
  - `AppSettingItem`、`AppSettingRow`、`AppDropdown` 的 Itos 分支显式区分标题 `labelPrimary`、摘要 `labelSecondary`、图标与箭头 `labelPrimary` / `disabledContent`，尾随值按 `labelSecondary`；行组件尊重 `enabled`，禁用时不再只变行反馈而文字仍高亮。`AppSettingRow` 的 `trailing` 默认 `ItosIcons.Next`，无进入语义传 `null`，发送日志等传 `ItosIcons.Popup`。`AppSettingItem` 的开关走整行唯一 `toggleable` 与 Kit 列表反馈；`AppDropdown` 使用 `ItosIcons.Popup`、尾随值 `fillMaxWidth(0.42f)`、Kit 菜单最小宽 192dp 与 `hoverLocked = expanded`；`AppSlider` 使用 `AppearanceSliderCard` 结构（标题/摘要/数值行 + 滑轨行），`showTickMarks = steps > 0`，支持独立卡片与 `embedded` 行内形态。
  - `ItosMarkPreference` 将 `endActions` 放在单选框前；`AppStatusTag` 的 Itos 分支使用 Kit `CouiShape(6dp)` + `labelSmallEmphasized`；`ItosMessageHost` 将 tone 随每条消息保存，避免多消息串色。
  - `AppConfirmDialog` 的 Itos 富文本走项目既有 `MarkdownContent`（当前为纯文本实现）；Kit `Dialog` 已提供正文滚动槽，Itos 分支传 `scrollable = false` 关闭内层滚动，避免双层滚动与无限高度约束；`ItosDialogs` 的 AES 输入弹窗使用 Kit `Dialog` + `ItosInputPreference`/Kit 输入，删除 Material3 `AlertDialog` 分支；破坏性确认的文字取 `ItosTheme.colorScheme.error`；`ItosSheets` 的保存日志使用与 suqi8 一致的 `ItosIcons.Download`，加载文案走字符串资源。
  - 设置页四个分组标题、门锁详情三组标题与所有入口/文案保留，入口图标按 suqi8 语义对齐（刷新、信息、文件、网格/主题/图层、音量/列表/滑杆、单色更新图标等）；登录与重置密码卡片的输入行用 56dp 分隔线起点，开关卡保留 16dp；门锁详情操作行用 Kit `CouiButtonStyle.Secondary` 的 40dp 按钮，成员/解锁记录/保存日志/账号入口使用 suqi8 语义图标（Contacts、Notes、Download、ChevronForward），默认标签用 `labelSmallEmphasized` 与 onPrimary；警告容器与正文使用 Itos 语义色或同值 token 推导。仍保留的 Material 来源（如 ThemeSystem / ThemeLight、Block、Swipe、个别产品语义）均逐项登记，不冒充已映射。

## 7. 页面覆盖（17 个入口）

`AboutScreenCoui`、`SettingsCoui`、`CodeAndSignSettingsCoui`、`InteractionAndGesturesCoui`、`UnlockSettingsCoui`、`VisualAndThemeCoui`、`SoftwareUpdateCoui`、`HomeCoui`、`LocksCoui`、`LockDetailCoui`、`ProfileCoui`、`LoginCoui`、`ChangePhoneCoui`、`ResetPasswordCoui`、`DormMembersCoui`、`OpenSourceLicensePageCoui`、`UnlockRecordsCoui` 全部在 `ui/engine/coui/itos/pages` 下有对应的 Itos 实现，入口按 `LocalCouiEngine` 分派。

页面业务逻辑、状态、导航与既有 Material / Miuix / suqi8 分支保持原样，只替换视觉层与弹层调用为 Itos 适配层。Itos 首页状态卡、门锁卡、门锁详情信息行、关于 Hero、开源许可详情等参考工程没有的块，均用 Kit `Group` / `Item` / `Divider` / `Dialog` 按参考的风格规则组合。

第四轮逐页逐组件对照表（17 页 + 公共组件、图标映射、缺口与核销证据）维护在 `D:\Documents\DSH\Yunmei\handoff\itos-round4\`；审计输入为 `audit-common.md` / `audit-home-locks.md` / `audit-settings.md` / `audit-account.md`，最终核销与不改项见 `closure.md`。设置页的分组标题与入口是云莓用户可见结构，按 suqi8 等价要求保留；ItosEO 没有对应页面的云莓业务块采用 COUI-Kit 官方组件按相同风格组合，不直接引入 suqi8 实现。

## 8. 演示数据隔离

`-Pdemo=true` 的 debug 构建只允许演示数据写入进程内存沙盒：`SecureStore`、`SessionStore` 与 `AppPreferences`（DataStore）在演示模式下使用内存存储；`ScreenshotTest` 只在演示后台读演示数据，非演示构建在测试入口被拒绝。普通 debug / release 构建不启用演示模式、不注入示例数据；CI 的 debug / release / CodeQL 构建都显式关闭演示模式。应用启动时仅对旧版本遗留的示例条目做保守清理（只删除完全匹配示例标记的账号、会话、资料、学校会话与示例锁），不删除不明条目。演示构建使用独立 `app/build-demo` 目录，普通构建保持 `app/build`，两者不共享 APK 输出、BuildConfig 与报告目录。截图工作流使用 `-Pdemo=true` 且每个测试清空应用数据后再运行。

## 9. 验证与验收

- 本地构建（2026-12-30 第四轮，最终结果见 `handoff/itos-round4/closure.md`）：`:app:assembleDebug :app:lintDebug` 与 `:app:assembleDebug :app:assembleDebugAndroidTest -Pdemo=true`（JDK 21 / Android Studio JBR，本地 Gradle 9.9.3）；lint 以 `app/lint-baseline.xml` 为基线，无新增 error 或警告（仅既有 Kotlin/GradleDependency 警告与 stale baseline 提示）。普通 debug 包为 `app/build/outputs/apk/debug/app-debug.apk`；`-Pdemo=true` 使用独立构建目录 `app/build-demo`，演示包为 `app/build-demo/outputs/apk/debug/app-debug-demo.apk`，不会清理或覆盖普通包；两者 SHA-256 不同，BuildConfig 分别为 `DEMO_MODE = false` / `true`。
- 静态检查：Itos 目录 `git grep -n "^import io.github.suqi8"` 与 `^import .*[Mm]iuix` 为空（设置页使用 `ui.theme` 的中性别名读取共享色板白名单）；suqi8/Miuix 代码不引用 `com.itos.coui`；`CouiKit` / `LocalCouiLibrary` / `component/couikit` 不再有代码引用（历史注释与迁移说明可解释旧值）。
- 截图：`screenshots.yml` 在 `-Pdemo=true` 下生成 Miuix / Material / COUI-suqi8 / COUI-ItosEO 的浅色与深色截图；COUI 两组各 8 张（首页、门锁、设置、关于）。第四轮 workflow 运行与 8 张 Itos 截图的更新结果记录在 `handoff/itos-round4/closure.md`。
- 真机验证清单（当前无连接设备，交付时注明未真机执行）：
  - 四个引擎的首页、门锁列表、门锁详情、设置及二级页、关于、个人资料、登录 / 换绑 / 重置密码、群组成员、开门记录、软件更新、开源许可浅 / 深各一次；Material / Miuix 页面及其图标不受开源库选择影响。
  - 仅 COUI 显示二级选择器；默认 suqi8，切换 suqi8 ↔ Itos 立即生效、杀进程重启保持；旧值 `coui_kit` 回退 suqi8；切回 suqi8 无回归。
  - Itos 下确认 / 删除 / 注销三级警告 / 更新 / 开源许可 / 备份还原 / 扫码与粘贴菜单 / 头像选择 / 发送日志面板 / 单位与门锁弹窗 / 群组电话菜单 / 输入与下拉 / 底栏 / 全局提示：材质、文字位置、退场动画与单次执行正常，不卡死。
  - API 31–33 与 API 34+ 各一台：底栏、进度条降级，浮动底栏、模糊 / 毛玻璃回退、系统手势条间距。
  - Itos 下深色三档、AMOLED、Monet、种子色、色彩风格、页面缩放及与其它主题来回切换后的持久化。
  - 演示构建：`-Pdemo=true` 启动、切页、重启后真实账号 / 会话 / 偏好不被写入或覆盖；普通 debug / release 不出现演示数据；旧遗留示例条目清理后真实数据保留。

## 10. 风险与未决

- COUI-Kit `17.0.2-alpha2` 为 alpha；无真机视觉记录，当前只有编译、lint 与 CI 截图证据（第四轮截图结果见 `handoff/itos-round4/closure.md` 与 PR #34 检查记录）。
- `minSdk 26 → 31` 是产品可见变化，CHANGELOG / README 已注明 Android 12 起；Android 8–11 无法安装或升级。
- 在 `coui` 之外同时引入同版本 `coui-icons`（Kit 官方图标）与 `coui-material3`（`CouiMaterial3Style` 主题桥）。`ItosIcons` 以 suqi8 语义优先：其扩展矢量在云莓内本地化为 Compose `ImageVector`，不引用 suqi8 包；suqi8 与 ItosEO 都用 Material 的通用语义保留 ItosEO 来源，两者都没有的产品语义才用 Kit `CouiIcons`。第四轮逐项登记与不改项见 `handoff/itos-round4/audit-common.md`、`audit-home-locks.md`、`audit-settings.md`、`audit-account.md` 与 `closure.md`。
- Kit 根壳默认没有 Snackbar，当前用 M3 `SnackbarHost` + Kit 配色；Kit 无 `TextField.isError`，表单错误提示沿用文本 / 其他视觉表达。
- suqi8 与 Itos 页面是两套文件，后续业务改动需同步两份页面（换取零混用）。
