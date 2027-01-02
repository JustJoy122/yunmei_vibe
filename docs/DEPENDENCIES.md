# 项目依赖

版本与 `gradle/libs.versions.toml` 保持一致；只列出当前实际编译进应用的条目（仅 androidTest 的测试依赖单独列在「测试」一节，不进入正式包）。

## 构建工具链

| 项目 | 版本 | 说明 |
| --- | --- | --- |
| [Android Gradle Plugin](https://developer.android.com/build) | 9.5.0 | `compileSdk` 37.1（`compileSdk = 37` + `compileSdkMinor = 1`）/ `targetSdk` 37 |
| [Kotlin Gradle Plugin](https://github.com/JetBrains/kotlin) | 2.4.20 | Compose Compiler、Serialization、Parcelize 插件同版本 |
| Gradle | 9.9.4 | 构建要求 JDK 21，详见 [开发文档](DEVELOPMENT.md#构建说明) |

## UI 与主题

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [Jetpack Compose BOM](https://developer.android.com/develop/ui/compose/bom) | 2026.08.00 | `ui` / `ui-graphics` / `material-icons-extended` 由 BOM 统一 |
| [Material 3](https://developer.android.com/develop/ui/compose/designsystems/material3) | 1.5.0-alpha26 | Material 3 Expressive 界面 |
| [Miuix](https://github.com/compose-miuix-ui/miuix) | 0.9.4 | `miuix-ui` / `miuix-icons` / `miuix-blur` / `miuix-preference` / `miuix-nav`（GitHub Packages） |
| COUI（`io.github.suqi8.coui.kmp`） | 2.3.0 | 实验性、可选；`coui-core` / `coui-ui` / `coui-icons` / `coui-blur` / `coui-preference`。与 Compose / Kotlin 编译链强绑定，由人工同步升级并做真机视觉回归（见 [开发文档](DEVELOPMENT.md#人工升级清单)） |
| [COUI-Kit](https://github.com/ItosEO/COUI-Kit)（`com.github.itoseo.coui-kit:coui`） | 17.0.2-alpha2 | 实验性、可选的第二套 COUI 实现 COUI-ItosEO 的组件库，仅在 COUI 主题选择「COUI-ItosEO」时生效；由 JitPack 解析，要求 API 31、AGP 9.1.0，最低系统版本因此提升至 Android 12（API 31）；由人工同步升级并做真机视觉回归 |
| [materialKolor](https://github.com/jordond/materialkolor) | 6.1.0 | Monet 动态取色与配色方案生成；引入 `material-kolor-material3`（含 core），与 COUI 2.3.0 传递的 `material-color-utilities` 6.1.0 对齐；由人工同步升级（见 [开发文档](DEVELOPMENT.md#人工升级清单)） |

## 导航与架构组件

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [NavigationEvent](https://developer.android.com/jetpack/androidx/releases/navigationevent) | 1.2.0 | 预测性返回手势运行时 |
| [Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) | 2.11.1 | `lifecycle-runtime-ktx` / `runtime-compose` / `viewmodel-compose` |
| [Activity Compose](https://developer.android.com/jetpack/androidx/releases/activity) | 1.13.1 | `ComponentActivity` 与 `setContent` |
| [Core KTX](https://developer.android.com/jetpack/androidx/releases/core) | 1.20.0 | AndroidX 基础扩展 |
| [DataStore Preferences](https://developer.android.com/jetpack/androidx/releases/datastore) | 1.3.0 | 功能开关与主题偏好 |
| AndroidX Concurrent Futures | 1.3.0 | 在 `app/build.gradle.kts` 主依赖中显式声明，对齐 `uiautomator` 2.4.1 传递引入的 `androidx.test:core` 1.7.0 对 `concurrent-futures` 的版本约束，确保主运行时与 androidTest 变体解析到同一版本，避免 `:app:debugAndroidTestRuntimeClasspath` 报「Conflicting requirements」 |

> `androidx.navigation3` 的版本目录条目与依赖引用均已删除，当前代码不引用；导航层由 `miuix-nav` 承担，预测性返回手势运行时由 `NavigationEvent` 提供。

## 数据与网络

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [Retrofit](https://github.com/square/retrofit) | 3.0.0 | `retrofit` + `converter-kotlinx-serialization` |
| [OkHttp](https://github.com/square/okhttp) | 5.5.1 | Retrofit 底层传输与头像图片加载 |
| [kotlinx-serialization](https://github.com/Kotlin/kotlinx.serialization) | 1.13.0 | JSON 解析与路由序列化 |
| [AndroidX Browser](https://developer.android.com/jetpack/androidx/releases/browser) | 1.10.0 | Custom Tabs 打开外部网页（服务协议 / 隐私政策等） |
| [kotlinx-coroutines](https://github.com/Kotlin/kotlinx.coroutines) | 1.11.0 | `kotlinx-coroutines-android` |

## 安全、存储与能力

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [Tink](https://github.com/tink-crypto/tink-java) | 1.24.0 | `Aead`（AES256_GCM）+ Android Keyset 加密账号与门锁数据，主密钥存 Android Keystore |
| [AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass) | 6.2 | 调用 `ApplicationInfo.setEnableOnBackInvokedCallback` |
| [ZXing Core](https://github.com/zxing/zxing) | 3.5.4 | 分享二维码的生成与静态图解码 |
| [Focus API](https://github.com/xzakota/HyperNotificationFocus) | 1.4 | 小米超级岛（澎湃 OS 焦点通知 V3）参数构建；由 Maven Central 提供（`settings.gradle.kts` 保留 JitPack 仓库配置，以防 FastBle 未来迁回 JitPack） |

## 蓝牙

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [FastBle](https://github.com/Jasonchenlijian/FastBle) | 2.3.4 | 本地 AAR（`app/libs/FastBleLib-2.3.4.aar`），提供扫描、连接、读写与通知回调；Dependabot 不跟踪，由人工升级；2.4.0 的差异与 CVE 情况待评估，当前不升级（见 [开发文档](DEVELOPMENT.md#技术债)） |

## 测试

仅 `androidTest` 变体使用，不进入正式包：

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| AndroidX Test Ext JUnit | 1.3.0 | `androidx.test.ext:junit`，Compose 测试规则 |
| AndroidX Test Runner | 1.7.0 | `androidx.test:runner`，`AndroidJUnitRunner` |
| [UiAutomator](https://developer.android.com/jetpack/androidx/releases/test-uiautomator) | 2.4.1 | 截图测试中点击底栏、切主题等跨进程操作 |
| Compose UI Test JUnit4 | 随 Compose BOM 2026.08.00 | `androidx.compose.ui:ui-test-junit4` |

## 许可页

| 依赖 | 版本 | 说明 |
| --- | --- | --- |
| [AboutLibraries](https://github.com/mikepenz/AboutLibraries) | 15.3.0 | `aboutlibraries-core` / `aboutlibraries-compose-m3`，驱动「开放源代码许可」页 |

## 设计参考与历史致谢

以下项目**不作为依赖引入**，仅在开发过程中作为 UI 或协议实现的参考：

- [KernelSU](https://github.com/tiann/KernelSU) 与 [KernelSU-Style-UI-Kit](https://github.com/chenaizhang/KernelSU-Style-UI-Kit)：Material / Miuix 组件形态与取色 Token 的对照实现。
- [InstallerX Revived](https://github.com/wxxsfxyzm/InstallerX-Revived)：跳板 Activity、通知渠道与预测性返回过渡的早期实现参考。
- [yunmei_unintelligent](https://github.com/zxy19/yunmei_unintelligent)：项目起步阶段的灵感来源；当前实现已完全重写。
- [@PhoenixTreeZh](https://github.com/PhoenixTreeZh) 的 [云莓 Lite](https://github.com/PhoenixTreeZh/yunmei-lite)：早期 BLE 协议的逆向分析参考；当前 BLE 模块独立实现。

> 各库对应的许可证类型（GPL-3.0 / MIT / Apache-2.0）已在应用内「设置 → 关于 → 开放源代码许可」页中展示。
