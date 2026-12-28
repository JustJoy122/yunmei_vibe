# COUI-ItosEO 独立引擎适配方案

> 状态：设计记录（2026-12-20）。本页记录目标、边界与取舍；当前实现细节与验证口径以源码、[开发文档](../DEVELOPMENT.md)和 PR 为准。目标：在 `feat/itos-coui-kit` 上把云莓的 COUI 主题扩展为两套互不混用的实现——默认的 suqi8/coui 与新增的 COUI-ItosEO（`com.itos.coui`，简称 Itos），并提供仅在选择 COUI 时可见的二级选择器。

## 1. 需求与边界

- 主题风格仍为 Material / Miuix / COUI 三值；只有 `UiMode.Coui` 读取 `couiLibrary`。
- `couiLibrary`：`suqi8`（默认）与 `itos`；旧实验值 `coui_kit` 统一归一为 `suqi8`，既有用户行为不变。
- Itos 模式使用 COUI-Kit 渲染，不得调用 suqi8 的组件、token、图标、弹层、消息宿主或模糊实现。
- Material / Miuix 页面与图标不动；不升级 Miuix、Compose BOM、material3、materialKolor、FastBle，Kotlin 2.5.0 继续暂缓；仅随 COUI-Kit 所需把 Kotlin 从 2.4.10 升到 2.4.20；不改版本号、不打 tag。
- 本方案保留 PR #31 已验证的基础设施：COUI-Kit 依赖坐标（JitPack `com.github.itoseo.coui-kit:coui:17.0.2-alpha2`）、JitPack 独占仓库、`compileSdk 37` + minor `1`、`minSdk 31`（Android 12，Kit 强制下限，禁止 overrideLibrary）、`CouiLibrary` 偏好链、选择器 UI、截图测试框架与文档骨架。
- 蓝本为 `ui-reference/KernelSU-ItosEO` 的“一次切换主题 + 并行实现 + 入口按引擎分派”模式；Kit 自身 API 以 `ui-reference/COUI-Kit/coui` 源码为准。

## 2. 运行时路由

新增 `ui/engine/CouiEngine.kt`：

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

- `MainActivity` 在根 `CompositionLocalProvider` 注入 `LocalCouiEngine provides CouiEngine.resolve(uiMode, uiState.couiLibrary)`。
- `TemplateTheme`、根壳、底栏、消息宿主、公共组件门面、弹窗、更新弹窗统一按 `LocalCouiEngine` 穷举分派。
- `LocalUiMode` 继续承载主题/Monet/系统栏；`CouiLibrary` 是持久化的用户输入，不作为 CompositionLocal 参与组件分支，组件只读 `LocalCouiEngine`。
- `CouiLibrary` 枚举值改为 `Suqi8("suqi8")`、`Itos("itos")`；读取时 `CouiLibrary.fromValue(...)` 归一，写入仅允许枚举值。选择器两项为「COUI-suqi8（默认）」「COUI-ItosEO」。

## 3. 独立引擎包与依赖方向

```
ui/engine/CouiEngine.kt                 路由与 CompositionLocal
ui/engine/coui/itos/
  ItosTheme.kt                          主题、语义 token、文字样式
  ItosIcons.kt                          云莓语义图标 → Material Rounded（经 Kit Icon 渲染）
  ItosComponents.kt                     Kit 基础控件与输入/设置行适配
  ItosTemplates.kt                      页面脚手架、内容边距、弹层
  ItosDialogs.kt                        Kit 普通确认弹窗、警告/步骤弹窗与输入组合
  ItosSheets.kt                         底部面板、菜单与底部消息面板
  ItosBottomBar.kt                      底栏（API 34+ Kit NavigationBar，API 31–33 M3 NavigationBar 降级）
  ItosMessageHost.kt                    全局提示宿主（M3 Snackbar + Kit 颜色）
  ItosUpdateDialog.kt                   更新弹窗
  pages/<screen>/...                    17 个 COUI 页面的 Itos 实现
```

- Itos 包只 import `com.itos.coui.*`、Compose/Material3 基础组件与云莓业务结构；禁止 `io.github.suqi8`、Miuix 主题/组件。
- 页面层按 `LocalCouiEngine` 选择 `*Itos` 或既有 `*Coui`；Material/Miuix 分支不变。
- 现有 suqi8 文件不搬迁、不改行为，降低回归面；通用 `App*` 门面保留在 `component/common/`，按 `LocalCouiEngine` 分派到 suqi8 或 Itos 实现。`component/couikit` 已删除，Kit 实现位于 `ui/engine/coui/itos/`。
- 边界由静态检索复核，不另设计算脚本或 CI 门禁：Itos 目录 grep `io.github.suqi8` 应为空，`component/couikit` 与旧 `CouiKit` 命名应为空（迁移说明除外）。

## 4. 主题与语义 token

- 复用 `rememberAppThemeColors(appSettings)` 作为唯一配色来源（Material Monet/Miuix 共用同一源），映射到 Kit `CouiColorScheme`：accent=primary、onAccent=onPrimary、surface、container、onSurface、onSurfaceVariant、outlineVariant、background、card、menuSurface、checkboxAccent 等；不调用 suqi8 `CouiTemplateTheme`。
- 显式调用 Kit `CouiTheme(darkTheme = dark, colorScheme = mapped, typography = default)`，外层提供 `ProvideCouiMenuBackdrop` 作为窗口级采样源，保证 Kit `Dialog`/菜单/底栏材质有源。
- Kit 缺少的语义色（error / warning / success / link / secondary container / disabled 等）在宿主 `ItosColorScheme` 中从 `MaterialTheme.colorScheme.error/tertiary/primary/outline` 等派生，不写死 RGB。
- 文字样式 `ItosTextStyles` 由 `MaterialTheme.typography` 派生并映射 suqi8 页面使用的 displayM/headline/body/button/caption 档位；不读取 suqi8 token。
- 背景模糊：Itos 使用 Kit 官方 `ProvideCouiMenuBackdrop` + `CouiTheme` 提供的窗口采样源；各弹窗经 `CouiDialogDefaults.material(dark)` 取 Kit 材质，宿主不再向 Itos 页面注入 suqi8 `LayerBackdrop`/`LocalPopupMaterialBlur`。

## 5. 组件与缺口决策（对应研究 G1–G7）

- **G1 Snackbar**：Kit 无 Snackbar；Itos 模式使用 Material3 `SnackbarHost` + 自建 host state，颜色取 `MaterialTheme.colorScheme`/Kit token，不调用 suqi8 `CouiSnackbarHost`。全局 `UiMessageBus` 与页面 `messageHostEnabled` 保持一致。
- **G2 退场完成回调**：Itos 的通用弹窗不承诺 suqi8 的 `onDismissFinished` 时序；`AppConfirmDialog` 的 Itos 分支在确认时只执行一次业务动作并负责触发其 `onDismissFinished`，供 `ConfirmDialogHandle` 与「退场后再执行」的调用方使用。更新弹窗 `ItosUpdateDialog` 保留 `show` / `onDismissFinished` 签名。
- **G3 语义色**：见 §4，由宿主 `ItosColorScheme` 扩展，不写死 RGB。
- **G4 材质/模糊**：Itos 弹层在 API 33+ 使用 Kit `CouiDialogDefaults.material(dark)`，由 `ProvideCouiMenuBackdrop` + `CouiTheme` 提供窗口采样源；API < 33 `material = null` 自动无模糊回退；不使用 suqi8 `CouiBackdropHost`。页面背景在 Itos 下用 Kit 表面色或 Material 表面色，保证可读性。
- **G5 图标**：`ItosIcons` 暴露页面用到的全部语义图标名，映射到 `androidx.compose.material.icons.rounded.*`，由 Kit `Icon(imageVector = …)` 渲染；不引入 coui-icons 额外依赖（避免未确认坐标）。
- **G6 底栏/侧栏**：API 34+ 使用 Kit `NavigationBar`，由根壳用 `rememberCouiBackdrop()` 在正文唯一节点记录采样源、经 `ProvideCouiBackdrop` 提供给底栏；API 31–33 用 M3 `NavigationBar`（Material3 图标/文字与语义色）降级，不调用 suqi8 `CouiBottomBar`。横屏统一使用底部栏，不使用 suqi8 `CouiSideRail` 或宿主侧栏。
- **G7 输入弹窗**：Kit `InputDialog` 缺少密码可见切换/标签；Itos 使用 Kit `Dialog` + Kit `TextField`/`OutlinedTextField` 组合 `ItosInputDialog`，支持 `visualTransformation`/`keyboardOptions`。

## 6. 页面覆盖（17 个入口）

`AboutScreenCoui`、`SettingsCoui`、`CodeAndSignSettingsCoui`、`InteractionAndGesturesCoui`、`UnlockSettingsCoui`、`VisualAndThemeCoui`、`SoftwareUpdateCoui`、`HomeCoui`、`LocksCoui`、`LockDetailCoui`、`ProfileCoui`、`LoginCoui`、`ChangePhoneCoui`、`ResetPasswordCoui`、`DormMembersCoui`、`OpenSourceLicensePageCoui`、`UnlockRecordsCoui` 全部在 `ui/engine/coui/itos/pages` 下有独立实现，入口按引擎分派。页面业务逻辑/状态/导航保持原样，只替换视觉层与弹层调用为 Itos 适配层。

## 7. 实施批次

1. **P0 路由与偏好**：`CouiEngine`、`CouiLibrary`、归一化读取、单测、选择器文案与值。
2. **P1 主题/根壳/宿主**：`ItosTheme`、`Theme.kt`、`MainActivity` 根主题/底栏/全局消息/更新弹窗、背景采样源、清理 `CouiKit*`。
3. **P2 组件底座**：`ItosIcons`、`ItosTextStyles`、基础控件、模板、`App*` 门面 Itos 分支、弹窗/面板/步骤警告/备份还原等中间件。
4. **P3 页面**：17 页按 4 批实现并编译。
5. **P4 验证与交付**：全量构建、lint、边界静态检索、截图测试 `coui_itos_*` 8 张、文档/CHANGELOG/DEVELOPMENT/PR 描述重写，推送分支并等待 CI 全绿；不合并。

## 8. 验收

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest -Pdemo=true :app:lintDebug
git grep -n "^import io.github.suqi8" -- app/src/main/java/com/yunmei/vibe/ui/engine/coui/itos   # 空
git grep -n "CouiKit\|coui_kit" -- app docs README.md CHANGELOG.md                               # 空或仅迁移说明
```

- 截图测试必须使用 `-Pdemo=true` 的 debug 构建：演示模式下 `SecureStore` / `SettingsPrefs` / `AppPreferences`（DataStore）都只写进程内存沙盒，`ScreenshotTest.applyPrefs` 只改内存偏好；非演示构建会在测试入口被拒绝。普通 debug / release 构建不开启 demo。
- lint 不新增（`app/lint-baseline.xml` 当前 24 条既有基线之外不得新增 error/新类型）。
- 截图流程生成 `coui_itos_light_{home,locks,settings,about}` 与 `coui_itos_dark_{home,locks,settings,about}` 共 8 张，全部成功（与 `coui_light_*` / `coui_dark_*` 的 8 张 suqi8 截图并列，共 16 张）。
- 真机验证清单（无设备，交付时注明未真机执行）：
  - 浅色/深色各一次：Material、Miuix、COUI-suqi8、COUI-ItosEO 四引擎首页/设置/关于/锁页渲染；COUI 设置页仅 COUI 时显示二级选择器，切换后立即生效、重启保持；旧偏好 `coui_kit` 回退 suqi8。
  - Itos 模式浅/深：打开/关闭确认弹窗、删除门锁二次确认、注销三级警告、更新弹窗、选源/扫码/粘贴/头像/发送日志/备份还原/单位与门锁/群组电话菜单，观察材质、文字位置、退场动画与全局提示；三处危险操作不卡死且只执行一次。
  - 切回 suqi8、Material、Miuix 无回归。

## 9. 风险与未决

- Kit 17.0.2-alpha2 为 alpha；未做真机视觉验证，只做编译/lint/截图测试。
- minSdk 26→31 是产品可见变化，需在 CHANGELOG/README 明确 Android 12 起。
- 无 `coui-icons`/`coui-material3` 额外依赖，图标使用项目已有 Material Icons Extended 经 Kit Icon 渲染；后续若引入官方图标库可替换 `ItosIcons` 映射。
- suqi8 与 Itos 页面是两套文件，后续业务改动需同步两份页面（可接受成本，换取零混用）。
