# 开发相关

## 技术栈

### 语言与 UI

| 类别 | 技术 | 版本 |
| --- | --- | --- |
| 语言 | Kotlin | 2.4.20 |
| UI | Jetpack Compose (BOM) | 2026.08.00 |
| UI | Material 3 | 1.5.0-alpha26 |
| UI | Miuix（`top.yukonga.miuix.kmp`） | 0.9.4 |
| UI | COUI（`io.github.suqi8.coui.kmp`；模块 `coui-core` / `coui-ui` / `coui-icons` / `coui-blur` / `coui-preference`；实验性、可选） | 2.3.0 |
| UI（可选 COUI 实现） | [COUI-ItosEO](https://github.com/ItosEO/COUI-Kit)（基于 COUI-Kit，`com.github.itoseo.coui-kit:coui` / `coui-icons` / `coui-material3`；通过 JitPack 解析的 alpha 版） | 17.0.2-alpha2 |
| 取色 | materialKolor（Monet 动态取色，`material-kolor-material3`） | 6.1.0 |
| 导航 | miuix-nav（`top.yukonga.miuix.kmp:miuix-nav-android`） / NavigationEvent | 0.9.4 / 1.2.0 |
| 架构组件 | AndroidX Lifecycle / Activity Compose / Core KTX | 2.11.1 / 1.13.1 / 1.20.0 |
| 测试 | androidx.test `ext:junit` / `runner` | 1.3.0 / 1.7.0 |

### 数据与网络

| 类别 | 技术 | 版本 |
| --- | --- | --- |
| 网络 | Retrofit + OkHttp + kotlinx-serialization | 3.0.0 / 5.5.1 / 1.13.0 |
| 并发 | kotlinx-coroutines | 1.11.0 |
| 加密存储 | Tink（AEAD + Android Keystore） | 1.24.0 |
| 偏好存储 | DataStore Preferences | 1.3.0 |
| 蓝牙 | FastBleLib（本地 AAR） | 2.3.4 |
| 二维码 | ZXing Core（静态图解码 + 二维码生成） | 3.5.4 |
| 系统反射 | HiddenApiBypass | 6.2 |

### 构建工具链

| 项目 | 版本 |
| --- | --- |
| Gradle | 9.9.4 |
| Android Gradle Plugin (AGP) | 9.5.0 |
| JDK | 21（构建要求） |

### 其它依赖版本

- `androidx.concurrent:concurrent-futures` 1.3.0：在 `app/build.gradle.kts` 主依赖中显式声明，确保主运行时与 androidTest 变体解析到同一版本（`uiautomator` 2.4.1 传递引入的 `androidx.test:core` 1.7.0 对它有版本约束）。
- `focus-api` 1.4：Maven Central 已提供该版本；`settings.gradle.kts` 保留 JitPack 仓库配置（以防 FastBle 未来迁回 JitPack）。
- `navigation3`：版本目录条目与依赖引用均已删除，导航层只使用 `miuix-nav` 与 `androidx.navigationevent`。

## 软件运行要求

### 系统要求

| 项目 | 值 | 说明 |
| --- | --- | --- |
| 最低系统版本（`minSdk`） | **API 31（Android 12）** | COUI-ItosEO 使用的 COUI-Kit 最低要求 API 31，低于该版本无法安装 |
| 目标系统版本（`targetSdk`） | **API 37** | 应用以该版本的行为运行 |
| 编译版本（`compileSdk`） | **API 37** | 构建时使用的 SDK 版本 |

### 硬件要求

| 硬件 | 是否必需 | 用途 |
| --- | --- | --- |
| 蓝牙 BLE | 必需 | 连接门锁、开门 |
| 相机 | 可选 | 扫码添加门锁 |

### 权限说明

| 权限 | 用途 |
| --- | --- |
| 网络（`INTERNET` / `ACCESS_NETWORK_STATE`） | 登录、拉取门锁、取码、打卡 |
| 定位（`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`） | BLE 扫描、定位打卡 |
| 蓝牙（`BLUETOOTH_SCAN` / `BLUETOOTH_CONNECT`） | Android 12+ 运行时蓝牙授权 |
| 相机（`CAMERA`） | 扫码添加门锁 |

## 构建说明

### 环境准备

- **JDK 21**：构建要求（`app/build.gradle.kts` 的 `compileOptions` / `jvmTarget` 为 Java 21，CI 工作流使用 JDK 21）。
- **Android SDK 37.1**（平台包 `platforms;android-37.1`；`compileSdk = 37` 且 `compileSdkMinor = 1`，工作流安装同名平台包）。

> [!NOTE]
> **JDK 工具链说明**：本机 Android Studio 自带 JBR 为 OpenJDK 25.0.4，且 `gradle/gradle-daemon-jvm.properties` 声明 `toolchainVersion=25`；CI 使用 setup-java 21。两处口径的差异尚未统一。本机构建需把 `JAVA_HOME` 指向可用 JDK（例如 Android Studio 的 JBR，见下方命令）。

### 构建命令

Git Bash：

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew assembleDebug
```

Windows PowerShell：

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

产物输出至 `app/build/outputs/apk/debug/app-debug.apk`。

> 提交前建议先跑 `./gradlew lintDebug assembleDebug` 校验。

### 演示构建与数据隔离

- 演示构建只用于界面截图 / 本地演示，必须显式传 `-Pdemo=true`（仅 debug 变体生效）：
  `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest -Pdemo=true`。
  演示包产物为 `app/build-demo/outputs/apk/debug/app-debug-demo.apk`，演示构建使用独立的 `app/build-demo` 目录（BuildConfig 与 androidTest APK 也在其中），不会清理或覆盖普通 `app/build` 下的 `app/build/outputs/apk/debug/app-debug.apk`。
- `DEMO_MODE=true` 时，`SecureStore`、`SessionStore`、`AccountStore`、`LockStore`、`SettingsPrefs` 与 `AppPreferences`（DataStore）全部改用进程内存实现：不初始化 Tink，不读写设备上的真实账号、门锁、会话、设置与位置缓存。演示数据来自 debug 源集的 `DemoGate`，Mock 网络拦截器只在 `DEBUG && DEMO_MODE` 时挂载。
- 普通 debug / release 构建不启用演示数据。CI 的 build-debug / codeql / release 显式传 `-Pdemo=false` 并校验生成的 `BuildConfig`；screenshots 工作流显式传 `-Pdemo=true`、校验 `app/build-demo` 中生成的 `DEMO_MODE = true`，安装 `app/build-demo/outputs/apk/debug/app-debug-demo.apk`，并在安装后执行 `pm clear`。
- `ScreenshotTest` 在非演示构建会直接校验失败，不会改动真实设置。
- 旧版演示包可能把示例记录写进真实加密存储。普通 debug 包启动时运行 `DemoDataCleaner`，只清理完全匹配旧示例标记的账号、会话、学校、门锁与档案；字段不完全匹配的记录保持原样并记入日志。release 包不自动清理。

### 版本基线说明

版本基线：**AGP 9.5.0 / Kotlin 2.4.20 / compileSdk 37.1 / minSdk 31**。

> lint 基线条目数：`app/lint-baseline.xml` 当前共 **24 条** `<issue>`（2026-12-20 按该文件计数）；最近 lint 报告以构建产物 `app/build/reports/lint-results-debug.*` 为准，本文档不声明构建结果。

UI 依赖组合（compose-bom 2026.08.00 → Compose 1.12.0 稳定版、material3 1.5.0-alpha26、
miuix 0.9.4 正式版、COUI 2.3.0（实验性、可选）、materialKolor 6.1.0、NavigationEvent 1.2.0）以 `gradle/libs.versions.toml` 为准；
构建与真机表现以实际运行结果为准。

> [!WARNING]
> 不要回退到 compose-bom 2026.05.01：其解析出的 Compose 1.12.0-alpha03 预发布版与 miuix 存在二进制不兼容，会导致启动白屏闪退

## Git 与 CI 工作流
### GitHub Packages 令牌

官方 Miuix 组件（`top.yukonga.miuix.kmp:*`：`miuix-ui` / `miuix-icons` / `miuix-blur` / `miuix-preference` / `miuix-nav`）从 GitHub Packages 拉取，仓库声明见 `settings.gradle.kts` 的 `GitHubPackagesMiuix`（`https://maven.pkg.github.com/compose-miuix-ui/miuix`）。

凭据取值顺序：

1. Gradle 属性 `gpr.user` / `gpr.key`，建议写入本机 `%USERPROFILE%\.gradle\gradle.properties`，不要写进项目；
2. 环境变量 `GITHUB_ACTOR` / `GITHUB_TOKEN`，供 CI 使用；令牌需具备 `read:packages` 权限。

令牌失效时的表现：

- `Received status code 401 from server: Unauthorized`：凭据缺失、拼写错误或令牌已过期/被撤销；
- `Received status code 403 from server: Forbidden`：令牌有效但缺少 `read:packages` 权限，或账号无权访问该包；
- 伴随 `Could not resolve top.yukonga.miuix.kmp:...:0.9.4`（依赖已锁正式版，此处只可能是凭据/网络类问题）；
- 本机 Gradle 缓存完整时可能暂时构建成功，清理缓存后必然复现；
- 若出现证书类错误（如 `PKIX path building failed`）或连接被拒（`Connection refused`），属于本机网络/代理问题，与令牌无关。

重新配置步骤：

1. 新建具备 `read:packages` 的令牌；
2. 本机写入 `gpr.user` / `gpr.key`；
3. CI 注入 `GITHUB_TOKEN`，`release.yml` 已声明 `permissions: packages: read`；
4. 持续报错时执行 `./gradlew --refresh-dependencies :app:assembleDebug`，必要时清理 `~/.gradle/caches/modules-2/files-2.1/top.yukonga.miuix.kmp` 与对应 `metadata-*` 目录；
5. 用 `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` 或 `:app:assembleRelease` 验证不再出现 401/403。


本项目采用「**本地不构建、Push 后由 GitHub Actions 自动构建**」的流程：日常提交由 CI 产出 Debug APK，
只有**手动打 Tag** 才会触发正式发布。

> [!IMPORTANT]
> **代理协作约束（`AGENTS.md`）**：代理只做本地 commit，严禁 `git push`、打 Tag、分支合并；分支、合并与 Tag 由上游裁决。本节及下文的 `git push`、推 Tag、发布动作是**维护者人工发布步骤**，代理不执行。

### 日常开发

```bash
git add -A
git commit -m "fix: ..."
git push          # 推送 main 即触发 Build Debug
```

| 项目 | 说明 |
| --- | --- |
| 触发条件 | push 到 `main`（仅改 `**.md` 与 `docs/**` 时不触发）；PR 到 `main`（由工作流内的路径过滤判断是否需要构建）；`workflow_dispatch` 手动 |
| 工作流 | `.github/workflows/build-debug.yml` |
| 构建 | 配置 JDK 21 + Gradle 缓存（`gradle/actions/setup-gradle`）→ `./gradlew --no-daemon assembleDebug -PbuildStamp=<run_number>`，并单独执行 `./gradlew --no-daemon :app:lintDebug` |
| 产物 | Actions 页 Artifacts：`YunmeiVibe-debug-ci<YYYYMMDD>-run<N>`（APK + `SHA256SUMS.txt`，保留 7 天） |
| 失败日志 | 失败时额外上传 `build-logs-run<N>`：`errors-summary.txt`（聚合核心报错）、`gradle-build.log`、`**/build/reports/**`、Gradle daemon 日志 |
| Debug 更新渠道 | 仅 `push main` 且构建成功后自动发布 Pre-release（PR 只校验、不发布），tag 为 `ci-YYYYMMDD-<run_number>`（如 `ci-20260912-14`），带 `prerelease` + `latest=false`；**历史标签全部保留**，可回溯任意一次构建 |
| 更新检查 | Debug 包读 `/releases` 列表中 run_number 最大的 `ci-*`，与本地 `BuildConfig.BUILD_STAMP`（CI 由 `-PbuildStamp` 注入，本地构建为 `0`）比较，**远端更大才提示更新**；同一天多次构建也能正确收到提示 |

失败排查：下载 `build-logs-run<N>` → 先看 `errors-summary.txt`（已聚合 `e:` / `FAILURE:` /
`* What went wrong` / `Caused by:` / `Execution failed for task` 等关键行），需要上下文时再查 `gradle-build.log`。

### 发布正式版本

> **代理注意**：本节 `git tag` / `git push origin vX.Y.Z` 均为**维护者人工发布步骤**；按仓库 `AGENTS.md`，代理不执行 push、打 Tag 或分支合并。

正式版本**只由用户手动打 Tag** 触发，CI 不会自动打 Tag、也不会按分支发布：

```bash
git tag v0.4.3
git push origin v0.4.3    # 只推单个 tag → 触发 Release 工作流
```

`.github/workflows/release.yml` 的触发条件只有 `v*` Tag 与 `workflow_dispatch`，不含任何 `branches:`。

### 禁止事项

- ❌ **`git push --tags`**：会一次性推送本地全部 Tag，可能误触发 Release 工作流并发布半成品；
  请始终使用 `git push origin vX.Y.Z` 只推单个 Tag。
- ❌ 给 `release.yml` 添加 `branches:` 触发条件：日常 push 必须永远不会产出正式 Release。
- ❌ 改了 `versionCode` / `versionName` 却忘记补 `CHANGELOG.md` 对应版本段：Release 说明由 CI 从
  `CHANGELOG.md` 抽取，缺失时会提示"未找到对应条目"。

### 工作流一览

| 工作流 | 触发 | 职责 / 产物 |
| --- | --- | --- |
| `build-debug.yml` | push `main`（忽略 `**.md`、`docs/**`）、PR 到 `main`、`workflow_dispatch` 手动 | `assembleDebug` + `lintDebug`；main push 成功发布 Pre-release `ci-YYYYMMDD-<run_number>`，PR 只校验不发布 |
| `release.yml` | Tag `v*`、`workflow_dispatch` 手动 | Debug / Release APK + `SHA256SUMS.txt` → 正式 Release；不运行 lint |
| `codeql.yml` | push / PR 到 `main`、每周定时（cron） | CodeQL 代码扫描（java-kotlin，手动构建模式） |
| `screenshots.yml` | Tag `v*`、`workflow_dispatch` 手动（必须填写远程分支 `ref`） | 模拟器运行截图测试，自动更新 `docs/screenshots` 与 `README.md`：`ref` 决定检出源码与截图回写目标（Tag 触发固定 `main`）；配置 `SCREENSHOTS_PAT` 时直接推回该分支，否则推 `chore/screenshots-<run_number>` 分支并开 PR 到该分支；产物为四引擎浅色 / 深色共 44 张（Material / Miuix 各 10 张，COUI-suqi8 与 COUI-ItosEO 各 12 张，覆盖首页、门锁、门锁详情、开门记录、设置，COUI 另有关于页）；构建包含 COUI 时缺任何一张即失败 |
| `dependabot-automerge.yml` | `pull_request`（Dependabot PR） | 按白名单规则自动 `gh pr merge --auto --squash`：白名单依赖的 minor / patch 更新，以及任何 patch 更新 |

> 手动触发自动截图（`workflow_dispatch`）必须显式填写 `ref`，没有默认值；`ref` 同时决定检出的源码和截图回写目标。GitHub 的 “Use workflow from” 只决定执行哪条分支上的工作流文件，不会填写 `ref`：请两边选同一分支，或用 `gh workflow run screenshots.yml --ref <branch> -f ref=<branch>`。只有 `v*` Tag 触发才会自动固定为 `main`。

> `.github/dependabot.yml` 是依赖升级配置文件（不是工作流）：每周检查 Gradle 依赖；其中 Miuix、COUI、COUI-Kit、materialKolor、Compose BOM / material3、Kotlin、AGP 被列为**人工升级**，其余依赖照常由 Dependabot 跟进；FastBle 是本地 AAR，不在 Dependabot 检查范围，同样由人升级。构建工具链的传递依赖（buildscript / 插件 classpath，不入包）被 ignore 以减少版本更新 PR 噪音；ignore 只影响版本更新 PR，不消除安全告警本身。

## 项目结构

```
app/src/main/java/com/yunmei/vibe/
├── YunMeiApp.kt             # Application：崩溃捕获、AppContainer、快捷方式同步
├── core/di/AppContainer.kt  # 轻量手动依赖容器
├── data/
│   ├── network/             # Retrofit 接口（login / userschool / getuserlock / locktype / lockpassword /
│   │                        #   lockrecord / dormuser / student / sign）
│   ├── model/               # 数据模型（Lock、DormMember、UnlockRecord、UnlockRecordItem、登录与打卡 DTO）
│   ├── repository/          # YunMeiRepository（鉴权、会话、业务聚合）、UnlockRecordReporter（开门记录上报）
│   ├── ble/                 # UnlockManager（开门状态机与进度回调）、AesFrameCodec（D2D3 AES 帧）、
│   │                        #   UnlockCooldown（8 秒开门冷却）
│   ├── local/               # SecureStore（EncryptedSharedPreferences）/ AccountStore / LockStore
│   ├── location/            # LocationManager 封装（打卡定位）
│   ├── qrcode/              # ZXing 二维码编解码
│   ├── preferences/         # DataStore 偏好与 SharedPreferences 设置
│   ├── security/Md5.kt      # 与服务端约定一致的 MD5
│   └── backup/              # 备份与还原（口令加密的备份文件）
└── ui/
    ├── MainActivity.kt      # 主导航容器（miuix-nav 返回栈 + tab Pager + 预测性返回过渡）
    ├── theme/               # TemplateTheme 与 UiMode（Miuix / Material / COUI 实验性）、主题实现（MiuixTheme / MaterialTheme / CouiTheme）、语义色
    ├── engine/              # CouiEngine 四渲染引擎路由（Material / Miuix / CouiSuqi8 / CouiItos）；coui/itos/ 为基于 COUI-Kit 的独立 COUI 实现
    ├── component/           # 组件（common/ 统一外壳、coui/ COUI 中间件、dialog/、material/、miuix/、liquid/、bottombar/、backup/ 等）
    ├── navigation/          # Route 定义（@Serializable）与 Navigator，构建在 miuix-nav 之上
    ├── animation/           # 预测性返回过渡
    ├── util/                # 权限、日志、模糊、角标等工具；跳板基类 TrampolineActivity.kt、前台通知工具 ForegroundNotification.kt
    ├── viewmodel/           # MainActivityViewModel、SettingsViewModel 等
    ├── sign/                # 打卡：快捷方式、跳板（含 SignSettingsTrampolineActivity.kt）、定位方式弹窗、通知、前台服务
    ├── unlock/              # 开门：快捷方式、令牌校验、通知、前台服务、小米超级岛
    └── screen/              # 各页面（home / locks / settings / subsettings / login / lockdetail /
                             #   dormmembers / unlockrecords / profile / changephone / resetpassword /
                             #   softwareupdate / about / license）
                             #   · subsettings/ = 二级设置页（外观与主题 VisualAndTheme / 交互与手势 /
                             #     开锁 / 取码与打卡）
                             #   · lockdetail/ = 门锁详情 + LockDetailViewModel.kt
                             #   · dormmembers/ = 群组成员（头像、身份、宿舍、学院班级、有效期）
                             #   · unlockrecords/ = 开门记录（列表 + 来源提示 + 上传开关）
```

页面遵循 `Screen + UiState/Actions + ViewModel` 的分层，视图层按主题提供 Miuix / Material / COUI（实验性、可选）实现；跨页共享状态由 ViewModel 与 CompositionLocal（`LocalUiMode`、`LocalEnableBlur` 等）承担。

## 架构

- **导航**：使用 `miuix-nav`（`top.yukonga.miuix.kmp:miuix-nav-android`）提供返回栈与预测性返回过渡；路由是 `@Serializable` 的类型安全定义（`ui/navigation/Routes.kt`）。Activity 重建后由 `PendingRouteHolder` 恢复所在页面。
- **主题**：`UiMode`（Miuix / Material / COUI 实验性、可选，默认 Miuix）经 `LocalUiMode` 与 `TemplateTheme` 分派；Miuix 与 COUI 共用同一个「莫奈取色」开关（`miuix_monet`）。切换主题会重建 `content` 子树，因此导航器由 `MainActivity` 持有，位于主题之外。COUI 的深色模式档位由设置项控制（自动 / 增强 / 适中 / 柔和，见「COUI 深色三档」），仅深色模式下生效，选择持久化保存。COUI 下「外观与主题」额外提供实验性「COUI 开源库」选择：`COUI-suqi8`（默认）或 `COUI-ItosEO`，由 `SettingsPrefs.COUI_LIBRARY` / `CouiLibrary` 持久化，仅 `UiMode.Coui` 生效；`Material` 与 `Miuix` 页面及其图标不受此选择影响。`CouiEngine` 将当前主题与开源库解析为 `Material` / `Miuix` / `CouiSuqi8` / `CouiItos` 四个渲染引擎；`COUI-ItosEO` 使用基于 COUI-Kit 的独立实现（`ui/engine/coui/itos/`），页面、弹层、顶栏、底栏、图标、配色、更新弹窗与全局提示均由 Itos 引擎渲染，不调用 suqi8 的组件、token、弹层或消息宿主。旧的实验值 `coui_kit` 读取时回退为 `suqi8`。
- **弹窗**：弹层与选项行按主题分派；`ui/component/common/` 提供跨主题的统一弹层 / 列表外壳，`ui/component/coui/` 集中 COUI 的弹层中间件（`CouiDialog` / `CouiActionSheet` 等，部分弹层常驻挂载并显式传入显示状态）。旧式选项行 `NavigationItemWidget`（`ui/component/setting/NavigationItemWidget.kt`）仍用于 `AboutMaterial` 与打卡定位弹窗等；打卡定位弹窗是 Compose 原生 `Dialog`（无默认宽度约束）+ 全屏 Box 底部对齐 + 顶部视觉把手。COUI 主题下该弹窗沿用 Material/else 皮肤，未接入 COUI 官方底部弹层。
- **通知**：开门与打卡各持固定通知 ID（1001 / 1002）与独立渠道；进行中、失败与结束状态统一使用实况渠道；实况短文本用 `setShortCriticalText`，小米超级岛用 `MiIslandNotification.extras(...)` 的短文本槽位。
- **快捷方式与跳板**：动态快捷方式（开门 / 打卡）与通知动作都经带令牌校验的透明跳板 Activity 启动前台服务，跳板在前台调用 `startForegroundService`。

## 与 [yunmei_unintelligent](https://github.com/zxy19/yunmei_unintelligent) 的兼容性

- 分享协议：`https://yunmeiui.xypp.cc/#/lock_info/<Base64>`（9 段 `|` 格式）可双向解析，
  支持 `addlock/`、`lock_id/`、`lock_info/`、`lockInfo/` 前缀与 4 段旧格式。
- 开门帧（`data/ble/UnlockManager.kt`）：默认一帧同时携带临时密码与开门指令
  `0xD0 | 总长 | secret | 0xA5 | 6位ASCII密码 | "ID01" | 0xA7`；型号能力表显示不支持密码时降级为
  `0xD0 | 总长 | secret | 0xA7`，并在 5 秒无回传时自动降级重试一次。AES 型号按官方外层封装
  `0xD2 0xD3 | 总长 | 密文hex`（AES/CBC/PKCS5Padding，密钥由用户在门锁详情页填写）。
  notify 特征 = 写特征 UUID 替换 `6E400002 → 6E400003`；电量按 `0xAA`（直接百分比）
  与 `0xAB`（`round(100*(ab-40)/24)`，优先）解析；扫描模式开门成功后写回真实 MAC。
- 接口：`https://base.yunmeitech.com/` + 学校 `serverUrl`，鉴权头
  `x-requested-with / token_data / token_userId / tokenUserId`，密码一律 MD5。
- 本地存储：加密文件沿用 `yunmei_secure`（AES256_SIV/GCM），功能开关存 DataStore
  （键语义与原 `storage` SharedPreferences 一致）。

## 开发约定

### 通知实况与渠道纪律

- **同一通知全程使用同一 ID、同一渠道**：开门固定 `UNLOCK_NOTIFICATION_ID = 1001`、打卡固定 `SIGN_NOTIFICATION_ID = 1002`；进行中、失败、结束都留在各自的 `*_live_channel`。
- **禁止中途换渠道**：渠道是通知身份的一部分，"同 ID 换渠道"会被系统视为另一条通知，已提升的实况（流体云）随即消失。进行中、失败与结束状态都使用实况渠道。
- `*_progress_channel` / `*_result_channel` 仅用于 `ensureChannel()` 建渠道，不作为发送渠道；添加状态时使用实况渠道。
- 实况相关属性每帧都要带上：`setOngoing(true)`（进行中与失败态）、`setOnlyAlertOnce(true)`（进行中）、以及 `EXTRA_REQUEST_PROMOTED_ONGOING = true`（androidx 的 `setRequestPromotedOngoing` 在本工程解析不到，统一用 extra 写法）。
- 等待用户操作时，实况短文本用 `setShortCriticalText(getString(R.string.notification_short_text_pending))`（"待处理"）；超级岛走 `MiIslandNotification.extras(..., shortText = ...)`。

### 跳板 Activity 模式

- 凡是由**通知动作**或**快捷方式**触发的后台动作（开门、打卡、重试、完成），一律用 `PendingIntent.getActivity` 打开一个无 UI 的跳板 Activity，再由跳板在前台 `ContextCompat.startForegroundService(...)`，然后立即 `finish()`。
- 原因：Android 12+ 禁止应用在后台启动前台服务，`PendingIntent.getForegroundService` 会被系统拒绝且不报错，表现为"点了没反应"。
- 跳板列表：`ui/sign/SignTrampolineActivity`、`ui/unlock/UnlockTrampolineActivity`；后者与快捷方式跳板一样做令牌校验（`UnlockShortcut.EXTRA_TOKEN`）。
- 需要运行时权限的动作（如打卡的定位权限、开门的蓝牙权限）在**跳板里**申请：用 `shouldShowRequestPermissionRationale` 区分"可再次请求"与"已被永久拒绝"，后者引导到应用详情设置页；被拒则发失败通知，不启动服务。

### COUI 深色三档

- 入口：设置 → 外观与主题 → 深色模式档位（COUI 主题页）。
- 选项：自动（跟随系统，默认，`darkStyle = null`）/ 增强（`Enhanced`，纯黑底）/ 适中（`Medium`，L*8）/ 柔和（`Gentle`，L*20）。
- 仅深色模式生效；浅色模式不受档位影响。选择持久化保存，重进应用后保持；非法值回退自动。
- AMOLED 开关保持现状、独立于深色档位，不与三档联动；两者叠加的语义待真机确认。

### 打卡定位弹窗的取舍

- 当前实现：`ui/sign/SignLocationActivity` 的 `SignLocationDialog` = Compose 原生 `Dialog`（`usePlatformDefaultWidth = false`）+ 全屏 `Box` 底部对齐 + 顶部 32dp×4dp 视觉把手；选项行使用移植自 InstallerX 的 `NavigationItemWidget`。内部内容只有 Miuix 与 Material/else 两路，COUI 主题当前沿用 Material 皮肤，未接入 COUI 官方底部弹层。
- **弹窗容器选择**：使用 Compose 原生 `Dialog` 可保证选项点击行为稳定；改用 `ModalBottomSheet` / `BottomSheetDialog` 前需要先在三主题下分别验证点击行为。
- 因此该弹窗**没有下滑关闭手势**，只支持点击外部或返回键关闭（`onDismissRequest`）。

## 待办与技术债

### 人工升级清单

以下依赖与 Compose / Kotlin / compileSdk 编译链强绑定或不在 Maven 仓库，统一由人工一次性同步 `gradle/libs.versions.toml`（或本地 AAR）并跑完整构建 + 真机验证，`.github/dependabot.yml` 不对其自动提 PR：

| 依赖 | 当前版本 | 人工升级原因 / 约束 |
| --- | --- | --- |
| Miuix（`top.yukonga.miuix.kmp:*`） | 0.9.4 | 与 Compose BOM / material3、Kotlin、AGP 强绑定；patch 也可能改 API |
| COUI（`io.github.suqi8.coui.kmp:*`） | 2.3.0 | 与 Compose / Kotlin 编译链强绑定；视觉校准需真机回归 |
| materialKolor（`com.materialkolor:material-kolor-material3`） | 6.1.0 | 与 COUI 传递依赖的 `material-color-utilities` 6.1.0 对齐；使用 `material3` 坐标、`PaletteStyle` 非枚举 API 与默认 SPEC_2025 口径；Material 主题使用 6.1.0 全部风格与标准，Miuix/COUI 仅暴露双方支持的共同子集并自动归一化共享偏好，人工升级需完整构建与真机回归 |
| Compose BOM（`androidx.compose:compose-bom`） | 2026.08.00 | 需先升 compileSdk 37.1 并迁移 Material3 废弃 API（见「技术债」），暂不自动追随 |
| Material 3（`androidx.compose.material3:*`） | 1.5.0-alpha26 | 与 Compose BOM、Compose 编译器绑定，随 BOM 人工评估 |
| Kotlin（`org.jetbrains.kotlin:*`） | 2.4.20 | 与 Compose 编译器插件（同版本）及 AGP 强绑定 |
| AGP（`com.android.tools.build:gradle`） | 9.5.0 | 与 Gradle、Kotlin、compileSdk 强绑定 |
| FastBle（FastBleLib 本地 AAR） | 2.3.4 | 本地 AAR 不在 Maven 仓库、Dependabot 不跟踪；仅 `data/ble/UnlockManager.kt` 使用，2.4.0 评估见「技术债」 |

### 未在真机验证

- **小米超级岛**：`ui/unlock/MiIslandNotification.kt` 的整条路径（设备判定、`miui.focus.param` 渲染、短文本槽位）未在小米机型上验证；打卡侧的超级岛 extras 已接入（`ui/sign/SignNotifications.kt` 的 progress 分支复用同一套 `MiIslandNotification.extras`），同样待真机验证。
- **通知实况结束态**：见下方「已知问题」，结束状态仍会回落为普通通知。
- **开门通知的「重试」**：在部分 ROM 上"通知动作启动 Activity"可能被拦截；「完成」按钮行为正常。
- **COUI 相关改动**（2026-12-14～2026-12-19）：当前无连接设备（`adb devices` 为空），以下改动暂无书面真机验证记录，待有真机补验：
  1. COUI 弹层退场与常驻挂载、退场期间交互锁定（许可 / 更新 / 备份还原 / 删锁 / 注销与危险开关步进等）；
  2. 首页三主题操作卡片合并与分隔线；
  3. COUI 图标线条化（含门锁成员入口 `Contacts` / 无账号入口 `ContactsCircle`）；
  4. 关于页 Hero 布局与行高；
  5. 设置页底部留白，以及列表不因弹层开关而下沉；
  6. 首页 Banner：当前为 Miuix 样式、16dp 边距；配色设计仍待定。
  按仓库 `AGENTS.md` 约定，UI 改动需浅色、深色各验证一次；待有真机后补齐。
- **COUI-ItosEO 独立引擎（2026-12-30 第四轮全量对照与收口后，待真机）**：当前无连接设备，仅有本地构建、lint 与 CI 截图；以下场景需浅色、深色各验证一次：
  1. 四个渲染引擎 Material / Miuix / COUI-suqi8 / COUI-ItosEO 的首页、门锁列表、门锁详情、设置及二级页、关于、个人资料、登录 / 换绑 / 重置密码、群组成员、开门记录、软件更新、开源许可均正常渲染；Material 与 Miuix 页面及其图标不受「COUI 开源库」选择影响。
  2. COUI 主题下「外观与主题」才显示「COUI 开源库」选择器；默认 COUI-suqi8；切换 suqi8 ↔ Itos 立即生效，杀进程重启保持；旧值 `coui_kit` 升级后回退 COUI-suqi8；切回 suqi8 无回归。
  3. Itos 下确认 / 删除 / 注销三级警告 / 更新 / 开源许可 / 备份还原 / 扫码与粘贴菜单 / 头像选择 / 发送日志面板 / 单位与门锁弹窗 / 群组电话菜单 / 输入与下拉 / 底栏 / 全局提示：材质、文字位置、退场动画与单次执行正常，不卡死。
  4. API 31–33 与 API 34+ 各一台：底栏降级路径、浮动底栏、模糊 / 毛玻璃回退、系统手势条间距。
  5. Itos 下深色三档、AMOLED、Monet、种子色、色彩风格与页面缩放，以及与其它主题来回切换后的持久化。
  6. 设置页四个分组小标题、门锁详情三组标题、授权/记录卡片标题与所有入口、文案逐项与 COUI-suqi8 等价；图标按 `handoff/itos-round4/closure.md` 与 `audit-*.md` 逐项核对（含底栏首页/门锁/设置、首页 Banner 三态、显示密码、复制/粘贴、分享、下载、上传、触感与错误/成功态）；suqi8 扩展矢量已在云莓本地化（Contacts、Notes、Unlock、Download、Split、Theme、Layers、ScreenCapture 等），保留的 ItosEO Material / Kit 来源与仍无来源的缺口均显式登记，不冒充已映射。
  7. 演示构建（`-Pdemo=true`）使用独立 `app/build-demo` 目录，输出 `app/build-demo/outputs/apk/debug/app-debug-demo.apk`；普通 `assembleDebug` 的 `app/build/outputs/apk/debug/app-debug.apk` 不被清理或替换。演示包冷启动、切页、修改设置、增删示例门锁 / 账号并杀进程重启：真实账号、会话、设置与位置缓存不被写入或覆盖；普通 debug 与 release 不出现演示数据；普通 debug 启动时旧版演示遗留示例记录被保守清理，不匹配记录保留。
  8. 第四轮细节：底栏首页选中/未选为实心/线性成对图标，门锁为单态 Lock 加胶囊选中，设置成对；首页状态卡就绪/有锁未设默认/未就绪三态图标、形状与内容色对齐 ItosEO；门锁详情三组间距不重复、操作行使用 Kit Secondary 40dp 按钮、默认标签用 `labelSmallEmphasized` 与 onPrimary，AES 密钥弹窗为 Kit 输入弹窗；设置/登录/重置密码行标题、摘要、图标与箭头在正常/禁用态下角色正确，开关卡与输入卡分隔线起点分别为 16dp/56dp；刷新、信息、文件、主题/网格/图层、音量/列表/滑杆、单色更新图标按 suqi8 语义；解锁记录、成员、保存日志、账号入口与输入显示密码图标与 suqi8 一致；`AppCard` 裁剪组间距并为首末行补圆角安全间距；深色三档为 Kit 图标分段控件；滑块为标题/摘要/数值 + 滑轨卡片，支持独立卡片与 `embedded` 行内形态，不再弹数值输入框；全局提示多条消息不串色；破坏性确认文字取 Itos 语义 error，警告容器与正文取 Itos 语义色或同值 token 推导。
- **四引擎颜色角色统一（2027-01-02，待真机）**：当前无连接设备，仅有本地构建、lint 与 CI 截图；以下场景需浅色、深色各验证一次：
  1. 同卡片内标题用主文字色、摘要用次要文字色、图标/箭头用对应层级色、徽章/标签用正确容器与内容色；Miuix 固定底栏、悬浮底栏与侧栏按选中态切换实心/线性图标，悬浮底栏未选态按库默认降低亮度，颜色随主题、种子色与莫奈变化。
  2. Material / Miuix / COUI 页面背景、卡片容器、卡片内层、次级浅色容器（secondaryContainer / primaryContainer / surfaceContainer 等）与主色强调（primary / onPrimary）层级可区分；次要与说明文字统一使用 `onSurfaceVariant` 等语义角色，不再混用 `outline`、纯白、纯黑或写死 RGB；Miuix 映射的 `onSurfaceSecondary` / `onSurfaceContainerHigh` 在 AMOLED 与深色档位下可读。
  3. COUI 首页状态卡就绪 / 有锁未设默认 / 未就绪三态容器、内容色、图标（含未安装 Warning 图标）与 ItosEO 对齐，无多余尾箭头；已打卡徽章为 `primary@15%` 淡底 + `primary` 字，未打卡与禁用态正确；Material / Miuix 既有共享 Banner 不变。
  4. 门锁卡片操作按钮保持第四轮的 COUI-Kit `CouiButtonStyle.Secondary` 40dp 圆形玻璃按钮，表面与轮廓光由 Kit 材质绘制；图标使用 suqi8 语义的 `labelPrimary`（详情 / 成员）与 `error`（删除），尺寸、圆角、点击热区与按压反馈正常；此形态与 suqi8 透明 `IconButton` 的差异作为既定取舍保留。
  5. COUI 底栏三 tab：Home / Settings 选中与未选为实心/线性成对图标，Locks 为单态 Lock；API34+ 选中 `onSurface`、未选 `onSurfaceVariant` 且显示 Kit 选中胶囊；API31–33 fallback 同色、胶囊用 `onSurface` 深色 15% / 浅色 8%，两条路径观感一致（Kit 胶囊颜色不可配，需真机确认浅色对比度）。Material 与 Miuix 底栏图标配对、着色与选中态正常。
  6. 解锁记录顶栏入口与条目图标按 suqi8 语义（入口 Notes，条目图标、上传与空态）核对，Itos 与 suqi8 均无多余或缺失图标；COUI 警告、错误与禁用色在设置、关于、更新、预览、门锁详情、开源许可与弹窗中一致；递归扫描无新增写死 RGB（装饰性高光/阴影与矢量占位除外）。
  7. 自动截图 workflow 生成四引擎深浅共 44 张（含门锁详情与开门记录），`verify-screenshots.sh` 全部通过，README 展示的 32 张与完整 44 张口径一致。
- **COUI 2.3.0 视觉与交互回归（已升级到 2.3.0，待真机）**：2.3.0 的字体、深色三档与面板模糊等行为需逐项确认；下列各项浅色、深色各验证一次（深色项在「增强 / 适中 / 柔和」三档下各看一次）：

| 页面 | 操作 | 预期现象 |
| --- | --- | --- |
| 首页、设置、关于页 | 浏览标题、正文、列表行与数字 | 文本按 COUI 文本样式使用系统可变字体，字重与 ColorOS 一致，无截断或基线错位；系统主题字体生效 |
| 设置 → 外观与主题 → 深色模式档位 | 深色下依次切换自动 / 增强 / 适中 / 柔和，再切回浅色重复切换 | 深色下背景、卡片、分割线随档位变化（增强纯黑底、适中 L*8、柔和 L*20）；自动在 ColorOS 上跟随系统三档设置，其他系统按增强；重进应用后保持选择；浅色模式下切换档位不改变任何表现 |
| 设置 → 外观与主题（深色） | 分别开关 AMOLED、切换深色三档 | AMOLED 开关保持现状，不随三档联动或改写档位；两者叠加时页底是否应为纯黑待真机确认后拍板 |
| 首页、设置、门锁列表等页面的浮动底栏、顶栏按钮、搜索栏 | 滚动列表，查看阴影与材质光效 | 阴影与 caustic 光未被父级 clip 裁切，不遮挡重要内容；浮动底栏、工具栏、顶栏按钮与搜索栏四周留出空间 |
| 任意 COUI 页面底部浮动导航栏 | 查看与系统手势导航条的间距 | 距系统导航条 8dp，外层 Scaffold 没有重复加底部 inset 造成双重留白 |
| 门锁列表、设置等横向滚动行 / 纵向列表 | 滚动到边界，观察相邻元素 | 溢出内容最多可见到容器外 30dp，不出现边缘露出或覆盖相邻元素 |
| AppDropdown 及库自带下拉、弹窗 | 打开下拉菜单与库自带的列表 / 输入 / 确认弹窗 | 经 MaterialBlurProvider 桥接后获得玻璃模糊，不自采样、不双重模糊；项目自有的 CouiAlertDialog / CouiInputDialog / CouiListDialog / CouiActionSheet / CouiOverlayLoadingDialog 保持原有中间件材质 |
| 首页、门锁页的扫码 / 更多菜单等 overlayContent 浮层 | 打开这些浮层 | 位于自身 backdrop 录制内容内的模糊消费者被跳过，不出现采样到自身的叠影或异常模糊 |
| 底部有浮动工具栏的 COUI 页面 | 触发 Snackbar | 停在 bottom-docked floating toolbar 上方，不与其重叠、不被裁切 |
| MainActivity 及各页（Android 17 / ColorOS 17） | 触发预测性返回手势（含子级 drag 手势） | 返回进度动画连续、可恢复；子级拖拽优先于 back swipe 仲裁 |

### 已知问题

- **流体云结束态回落**：通知在成功或失败的结束状态会从流体云回落为普通通知；进行中与失败阶段保持实况。

### 已知风险与妥协


- **打卡定位弹窗未使用标准 ModalBottomSheet**：原因见上文「打卡定位弹窗的取舍」；若要换容器，必须安排一次真机点击验证。（注：项目其它位置已使用 Material3 `ModalBottomSheet`，见 `ui/component/material/ActionMenuBottomSheet.kt`。）
- **`miuix-blur` 在 API < 33 未做物理隔离（当前为运行时守卫）**：实测（2026-12-19 工作树）全项目共有 **18 个文件、48 条 `top.yukonga.miuix.kmp.blur.*` 引用**，主要分布为 `ui/component/FloatingBottomBar.kt`（10）、`ui/util/BlurExt.kt`（8）、`ui/screen/about/AboutMiuix.kt`（7），其余 15 个文件各 1–2 条（含每次启动必经的 `ui/MainActivity.kt`、`ui/component/miuix/effect/{BgEffectBackground,BgEffectPainter,ColorBlendToken}.kt`、`ui/component/liquid/{Lens,Vibrancy,CombinedBackdrop}.kt`、`ui/component/bottombar/{BottomBar,BottomBarMiuix,NavigationRailMiuix}.kt`、`ui/screen/{home,locks,settings,subsettings,license}` 的 Miuix 实现）。依赖自身清单声明 `minSdkVersion="33"`，本项目以 `app/src/main/AndroidManifest.xml` 的 `<uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur, com.xzakota.hyper.notification.focus" />` 放行。
  当前安全边界依靠**四层运行时守卫**：`ui/component/miuix/effect/BgEffectBackground.kt` 首行 `if (!isRuntimeShaderSupported())` 直接走无效果分支、`ui/component/liquid/Lens.kt` 的 `if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return`、`ui/util/BlurExt.kt` 的 `fun rememberBlurBackdrop(enableBlur) { if (!enableBlur || !isRenderEffectSupported()) return null }`、以及 `data/repository/SettingsRepositoryImpl.kt` 在 <33 时把 `enableBlur` / `enableFloatingBottomBarBlur` 强制为 `false`。因此**低版本不崩溃、相关代码路径不执行**，但相关类仍会在类加载/校验层被引用（类都在 APK 内，可正常解析）。
  后续方向：**M1（分阶段抽 gateway）**——引入 `ui/component/miuix/effect/MiuixBlurGateway.kt`，对外只暴露本应用所需能力、内部包在 `@RequiresApi(33)` 的 `private object Impl` 中，先迁移已被 `enableBlur` 守卫的页面调用点（行为不变）；`ui/component/FloatingBottomBar.kt` 与 `ui/component/liquid/*` 因类型本身即 miuix-blur 类型（`Backdrop` / `LayerBackdrop` / `BackdropEffectScope` / `RuntimeShader`）而**无法干净迁移**。**M3（字面隔离）**——把模糊/玻璃能力下沉到 `minSdk = 33` 的独立模块（其余模块 `compileOnly` + 服务接口装配），可达成"低版本不触达该类"的字面目标，属大版本目标。
- **miuix 依赖与 GitHub Packages 令牌**：依赖版本固定为正式版 `0.9.4`（`gradle/libs.versions.toml` 中 `miuix = "0.9.4"`），不存在快照不可复现的问题；依赖走 GitHub Packages，需要有效令牌（令牌失效时的表现与配置步骤见上文「GitHub Packages 令牌」，依赖清单见 `docs/DEPENDENCIES.md`）。

### 技术债

- **Miuix 0.9.4 与 material-color-utilities 6.1.0 的兼容层**：COUI 2.3.0 传递依赖 `material-color-utilities:6.1.0`，而 Miuix 0.9.4 的 `ThemeController.colorsFromSeed` 仍引用旧的 `com.materialkolor.scheme.DynamicScheme`，在 Monet 分支（含 `platformDynamicColors` 的系统调色板与低版本回退）会触发 `NoClassDefFoundError`。`ui/theme/MiuixTheme.kt` 与 `ui/screen/subsettings/VisualAndThemeMiuix.kt` 的预览已绕开 `ThemeController` 的 Monet 分支：手选强调色或开启莫奈时由 `material-kolor-material3` 生成明暗两套 MD3 配色并映射覆盖，ThemeController 只走 System / Light / Dark 静态分支。另外，materialKolor 6.1.0 新增的 `PaletteStyle.Cmf` 与 `SpecVersion.SPEC_2026` 在 Miuix/COUI 中没有对应枚举：`ui/theme/Theme.kt` 的 `miuixCouiPaletteStyles` / `miuixCouiColorSpecs` 只保留共同子集，Miuix/COUI 的下拉只展示该子集，主题渲染、预览与色块对已保存的非支持值统一回退（色彩风格→TonalSpot，色彩标准→SPEC_2021）；Material 页保留 6.1.0 全部选项。升级 Miuix/COUI 后核对列举并更新这两个子集，若它们已支持 6.1.0 新值可再评估移出白名单。
- **跳板 Activity**：5 个跳板（`ui/sign/SignShortcutActivity`、`ui/sign/SignTrampolineActivity`、`ui/sign/SignSettingsTrampolineActivity`、`ui/unlock/UnlockShortcutActivity`、`ui/unlock/UnlockTrampolineActivity`）统一继承公共基类 `ui/util/TrampolineActivity.kt`（令牌校验、通知权限判定、蓝牙权限判定、前台启动服务 + finish、启动系统页 + finish）；剩余差异仅各跳板自己的 action 常量与权限补齐流程。
- **占位通知**：`ui/sign/SignService` 与 `ui/unlock/UnlockService` 共用 `ui/util/ForegroundNotification.kt` 的 `ForegroundPlaceholder.startThenRemove(...)`（占位通知 → startForeground → 移除前台通知；`stopSelf` 仍在调用方，时序不变）。
- **备份格式版本**：备份与还原在三主题设置页均经 `BackupRestoreEntry()` 提供入口；`BackupEnvelope.CURRENT_SCHEMA_VERSION` 为 2。旧版（schemaVersion 1）备份仍可读取，缺失字段按默认值补齐；当前仅拒绝 `schemaVersion` 高于当前版本的备份文件，**尚无版本迁移逻辑，迁移策略待定**。
- **孤儿偏好键**：旧版本写入的 `record_object` 键可能仍残留在 DataStore 中（代码已无引用），无害但未清理。
- **Compose BOM 升级待办（已评估，暂不升级）**：当前 `gradle/libs.versions.toml` 的 `composeBom = "2026.08.00"`；`2026.11.01+`（含 `2026.12.00`）暂缓升级，升级到 `2026.11.01+` 的前置条件有两条——①`app/build.gradle.kts` 的 `compileSdk` 需为 37.1（当前 `compileSdk = 37`、`compileSdkMinor = 1`，已满足），否则 `:app:checkDebugAarMetadata` 会因 compose 1.13.0 系列（`foundation` / `animation` / `foundation-layout` / `ui` / `ui-tooling*(-data)` 六个库）报 `requires ... compile against version 37.1 or later` 而失败；②Material3 从 `1.5.0-alpha26` 升到 `1.5.0` 后 `DropdownMenuItem` 的 `selected` / `shapes` 参数移入新组件 `SelectableDropdownMenuItem`，需改 `ui/component/material/SegmentedList.kt`（import + 调用处，共 2 行）；同时会出现一批 `TextField` / `Slider` 的废弃 API 警告（`VisualTransformation`、`BasicTextField(value=…)`、`Slider(value=…)`），分布在 `SegmentedList.kt`、`ui/component/miuix/EditText.kt`、`ui/screen/login/{LoginMaterial,LoginMiuix}.kt`、`ui/screen/resetpassword/{ResetPasswordMaterial,ResetPasswordMiuix}.kt`、`ui/screen/subsettings/VisualAndThemeMaterial.kt` 等 8 个文件，可另行迁移。
- **依赖升级评估与暂缓（当前结论）**：
  - **FastBle 2.4.0（评估项，当前不升级）**：2.4.0 仅发布于 JitPack，项目自 2021 年后无更新；当前只有 `data/ble/UnlockManager.kt` 使用 FastBle（2.3.4，本地 AAR）。2.4.0 与 2.3.4 的差异及 CVE 情况待评估，评估完成前不升级。
  - **可评估但不执行的 patch 升级**：Kotlin 2.4.21、AGP 9.5.3、Gradle 9.9.4 均为 patch 版本，需人工同步并完整构建 + 真机验证；本期不执行。
  - **暂缓不动**：Miuix 0.9.5-rc06（rc 预发布）、Compose BOM 2026.12.00、material3 1.5.0、Kotlin 2.5.0、FastBle 2.4.0。

## 说明

- 门锁/账号存储为 JSON 序列化（旧客户端升级不迁移旧格式数据，分享二维码互通）。
- 模板库的 markdown 正文渲染采用纯文本实现（本应用弹窗不使用 Markdown），
  其余组件均为模板库原文件（仅包名迁移）。
- `ui/component/miuix/EditText.kt` 提供可选 `visualTransformation` 参数（默认与原版一致），
  用于登录页密码遮罩。

## 架构决策记录

- [yunmei_UI重构路线图.md](architecture/yunmei_UI重构路线图.md) —— 多主题重构的分阶段执行步骤（阶段 0～5、各阶段工作量与验收口径）。
- [多主题架构技术调研报告.md](architecture/多主题架构技术调研报告.md) —— 四个参考项目的范式对比、云莓现状量化、候选方案（Token 与契约注入）以及成本估算，是选型依据。
- [COUI-ItosEO独立引擎适配方案.md](architecture/COUI-ItosEO独立引擎适配方案.md) —— 第二套 COUI 实现（COUI-Kit）的路由、主题、组件缺口与页面覆盖的设计记录；当前实现口径以本文档与源码为准。
