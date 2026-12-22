# 发布规范（Release Process）

本文档定义 YunmeiVibe 工程（应用显示名「云莓氛围」）的标准化发布流程，涵盖版本号、构建变体、
签名、产物命名、更新日志、GitHub Actions 自动化与许可证合规。

## 目录

1. [版本号规范](#1-版本号规范)
2. [构建变体（Debug / Release）](#2-构建变体debug--release)
3. [签名配置](#3-签名配置)
4. [构建命令](#4-构建命令)
5. [产物命名规则](#5-产物命名规则)
6. [更新日志规范](#6-更新日志规范)
7. [GitHub Actions 自动化](#7-github-actions-自动化)
8. [许可证与上游合规](#8-许可证与上游合规)
9. [发布检查清单](#9-发布检查清单)

## 1. 版本号规范

采用语义化版本 **SemVer**：`主版本.次版本.修订号`（`MAJOR.MINOR.PATCH`）。

| 段 | 含义 |
| --- | --- |
| MAJOR | 不兼容的 API / 协议 / 界面重大变更 |
| MINOR | 向后兼容的新功能 |
| PATCH | 向后兼容的 Bug 修复 |

对应到 Gradle（`app/build.gradle.kts`）：

- `versionName`：语义化版本，当前为 `0.5.1`。
- `versionCode` 为单调递增整数，当前值为 `34`。

**发布前必须**同步修改 `versionName` 与 `versionCode`，并打上 `v{versionName}` 标签
（例如 `v0.4.0`），GitHub Actions 会在标签推送后自动构建并发布。

## 2. 构建变体（Debug / Release）

| 变体 | 用途 | 签名 | 产物 |
| --- | --- | --- | --- |
| `debug` | 开发、内部调试 | SDK 自带的 debug keystore 自动签名 | `app-debug.apk` |
| `release` | 对外分发、上架 | 需手动配置 release 签名（见下） | `app-release.apk` |

说明：

- `debug` 无需任何额外配置即可安装运行。
- `release` 变体在存在 `keystore.properties` 时产出**已签名**的 `app-release.apk`；缺少该文件时产物为未签名包。
  本项目已在 `app/build.gradle.kts` 中支持从 `keystore.properties` 或环境变量读取签名。

## 3. 签名配置

### 3.1 生成密钥（一次性）

```bash
keytool -genkeypair -v \
  -keystore release.keystore \
  -alias yunmei \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

> 请妥善备份 `release.keystore` 与口令。**丢失后无法对已发布版本做增量升级。**

### 3.2 本地签名（`keystore.properties`）

在项目根目录创建 `keystore.properties`（已加入 `.gitignore`，**切勿提交**）：

```properties
storeFile=release.keystore
storePassword=你的store密码
keyAlias=yunmei
keyPassword=你的key密码
```

`storeFile` 支持相对项目根目录的路径。

### 3.3 CI 签名（环境变量）

`app/build.gradle.kts` 在缺少 `keystore.properties` 时回退读取环境变量：

| 环境变量 | 说明 |
| --- | --- |
| `RELEASE_KEYSTORE_FILE` | keystore 文件路径 |
| `RELEASE_KEYSTORE_PASSWORD` | store 密码 |
| `RELEASE_KEY_ALIAS` | 别名 |
| `RELEASE_KEY_PASSWORD` | key 密码 |

GitHub Actions 侧需要 4 个 secret，见第 7.2 节；本地开发不需要配置它们。

## 4. 构建命令

构建需要 **JDK 21** 与 **Android SDK 37**（平台包 `platforms;android-37.0`）；环境与硬件要求见 [README.md](../README.md#环境与硬件要求)，源码构建说明见 [开发文档](DEVELOPMENT.md#构建说明)。

```bash
# Debug 变体
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk

# Release 变体（已配置签名时）
./gradlew assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk

# 可选：上架 Google Play 用 AAB
./gradlew bundleRelease
# 产物：app/build/outputs/bundle/release/app-release.aab
```

提交前建议先跑校验：

```bash
./gradlew lintDebug assembleDebug
```

## 5. 产物命名规则

统一命名为：

```
YunmeiVibe-v{versionName}-{variant}.apk
```

| 示例 | 说明 |
| --- | --- |
| `YunmeiVibe-v0.4.0-debug.apk` | Debug 变体 |
| `YunmeiVibe-v0.4.0-release.apk` | Release 变体 |

额外约定：

- 每次 Release 同时提供两个 APK 的 **SHA256 校验和**（GitHub Actions 会自动生成 `SHA256SUMS.txt`）。
- 版本号信息以 APK 内的 `versionName` / `versionCode` 为准，文件名只做易读标识。

## 6. 更新日志规范

- 提交信息遵循 **Conventional Commits**：
  `feat:`（新功能）、`fix:`（修复）、`chore:`（杂项）、`docs:`（文档）、`refactor:`（重构）、`perf:`（性能）。
- 更新日志维护在 `CHANGELOG.md`，格式遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)。
- 每个版本条目需附 GitHub 版本对比链接 `https://github.com/JustJoy122/yunmei_vibe/compare/v{上一个版本号}...v{当前版本号}`（首个版本除外），
  并在文件末尾维护 `[x.y.z]: ...` 链接定义，保证 Markdown 渲染时版本号可点击。
- 每次发布将 `[Unreleased]` 段内容归入对应版本号，并注明日期与 `versionCode`。
- 发布说明应面向用户，按 **Added / Changed / Fixed / Removed / Security** 分类。

## 7. GitHub Actions 自动化

本项目共有 5 个工作流，职责严格分离：

| 工作流 | 触发 | 用途 |
| --- | --- | --- |
| `.github/workflows/release.yml` | 推送 `v*` **Tag**、手动（`workflow_dispatch`） | 正式发布（Debug + Release APK + `SHA256SUMS.txt`）；不运行 lint |
| `.github/workflows/build-debug.yml` | push `main`（忽略 `**.md`、`docs/**`）、PR 到 `main`、手动（`workflow_dispatch`） | 日常 Debug 构建 + `lintDebug`；仅 `push main` 成功后发布 `ci-YYYYMMDD-<run_number>` Pre-release（Debug 更新渠道，历史全部保留），PR 只校验不发布 |
| `.github/workflows/codeql.yml` | push / PR 到 `main`、每周定时（cron） | CodeQL 代码扫描（`java-kotlin`，手动构建模式） |
| `.github/workflows/screenshots.yml` | Tag `v*`、手动（`workflow_dispatch`） | 模拟器运行截图测试，自动更新 `docs/screenshots` 与 `README.md`：配置 `SCREENSHOTS_PAT` 时直接推 `main`，否则推 `chore/screenshots-<run_number>` 分支并开 PR 到 `main`；产物包含 Miuix / Material 两列截图；构建包含 COUI 时同时校验并提交 8 张 COUI 浅色 / 深色截图 |
| `.github/workflows/dependabot-automerge.yml` | `pull_request`（Dependabot PR） | 按白名单规则自动 `gh pr merge --auto --squash`：白名单依赖的 minor / patch 更新，以及任何 patch 更新 |

> `.github/dependabot.yml` 是依赖升级配置文件（不是工作流）：每周检查 Gradle 依赖；其中 Miuix、Compose BOM / material3、Kotlin、AGP 等列为**人工升级**，其余依赖照常由 Dependabot 跟进。

> [!IMPORTANT] 硬性约束
> `release.yml` **只允许监听 Tag，绝不监听分支**，保证日常 push 永远不会产出正式 Release。
> 日常开发流程、失败日志提取方式与禁止事项见 [开发相关](DEVELOPMENT.md) 的「Git 与 CI 工作流」。

> [!NOTE]
> **代理协作约束（`AGENTS.md`）**：代理只做本地 commit，严禁 `git push`、打 Tag、分支合并。本文中的推 Tag、手动触发 Release、上传 Release 等均为**维护者人工发布步骤**，代理不执行。

### 7.1 触发方式（release.yml）

- **自动**：推送 `v*` 标签（如 `v0.4.0`）即触发。
- **手动**：仓库 Actions 页 → *Release* → *Run workflow*。

### 7.2 需要配置的 Secrets

在仓库 *Settings → Secrets and variables → Actions* 中添加：

| Secret | 内容 |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | `release.keystore` 的 Base64 编码 |
| `RELEASE_KEYSTORE_PASSWORD` | store 密码 |
| `RELEASE_KEY_ALIAS` | 别名（如 `yunmei`） |
| `RELEASE_KEY_PASSWORD` | key 密码 |

生成 Base64（PowerShell）：

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.keystore"))
```

生成 Base64（Git Bash）：

```bash
base64 -w0 release.keystore
```

### 7.3 流程说明

1. 检出代码，配置 JDK 21 与 Gradle 缓存；
2. 接受 Android SDK 许可并安装 `platforms;android-37.0`、`build-tools;36.0.0`；
3. 从 secret 解码 keystore；
4. 构建 `assembleDebug` 与 `assembleRelease`；
5. 按命名规则重命名两个 APK，并生成 `SHA256SUMS.txt`；
6. 通过 `softprops/action-gh-release` 创建 Release 并上传产物。
7. 从 `CHANGELOG.md` 按 `versionName` 提取本版条目，并在 Release 说明开头写入北京时间（GMT+8）的发布时间。
8. 工作流声明 `permissions: contents: write` 与 `packages: read`，并通过 `GITHUB_TOKEN` 读取 GitHub Packages 上的 Miuix 依赖。

> 推送标签前请确认 `versionName` 已与标签一致，且签名相关 secret 已配置完成。

## 8. 许可证与上游合规

### 8.1 项目许可证

本项目自有代码采用 **GPLNC-1.0（GPLv3-Derived Copyleft + NO CLAUDE License，PerryLink edition，2026-12-21 修订）**，SPDX 标识为 `LicenseRef-PerryLink-GPLNC-1.0`。完整条款与版权声明见仓库根目录 [LICENSE.txt](../LICENSE.txt)，第三方通知见 [NOTICE](../NOTICE)。

GPLNC-1.0 属于 source-available（源码可用）许可证，是基于 GNU GPLv3 的 No Claude 变体，**不是 OSI 或 FSF 认可的开源许可证**。Anthropic, PBC 及其关联方不是被许可人；使用者在用 Claude、Claude Code 或任何 Anthropic 产品/服务处理本作品时受第 13(c) 条限制。除上述排除方外，许可证仍允许商业使用。

### 8.2 上游代码与第三方依赖

本项目参考、复用或提取了以下上游项目的部分代码或设计，这些部分继续适用其原有许可证，不因本项目自有代码采用 GPLNC-1.0 而重新标注：

| 来源 | 许可证 | 用途 / 说明 |
| --- | --- | --- |
| `yunmei_unintelligent-master` | MIT | 后端 / BLE 协议（1:1 移植）；保留 MIT 版权与许可声明 |
| `KernelSU-Style-UI-Kit-main` | GPL-3.0 | UI 组件模板、更新检查等；相关上游代码保留 GPL-3.0 声明（如 `UpdateChecker.kt` 保留 `GPL-3.0-only` SPDX 头） |
| `ui-reference/InstallerX-Revived-main` | GPL-3.0 | 关于页 / 状态卡 / 渐变背景 / 许可页容器等；直接复用的源文件保留原 `GPL-3.0-only` SPDX 头与版权声明 |
| Kotlin、Compose 等第三方依赖 | 各自许可证 | 依赖清单与许可证全文由应用内开放源代码许可页（AboutLibraries）展示 |

仓库内 `gradlew` / `gradlew.bat` 属于 Gradle Wrapper，保留其 Apache-2.0 许可；应用内 `app/config/licenses/` 与 `app/config/libraries/` 是第三方依赖许可清单，不是本项目许可证声明，也不随项目许可证变更。

### 8.3 发布合规注意

- 源自 InstallerX Revived 等上游的 GPL-3.0 文件必须保留原许可证与版权声明；不得将既有 GPL-3.0 代码重新标注为 GPLNC-1.0。
- GPLNC-1.0 原文明确其与 GNU GPL/AGPL/MPL 等许可证不兼容。仓库目前仍包含直接复用的 GPL-3.0 源代码（包括 InstallerX Revived 提取文件和源自 KernelSU-Style-UI-Kit 的更新检查实现，后者保留 `GPL-3.0-only` SPDX 头）；在取得上游权利人明确许可，或移除/独立重写全部 GPL-3.0 复用代码并通过来源审计之前，**不得合并为统一的 GPLNC-1.0 许可或发布**。
- 另有部分文件注释说明直接复用或对齐上游实现但未加 SPDX 头（如 `MainActivity.kt`、`GlobalMessageHost.kt`、`HomeMaterial.kt`、`HomeStatusBannerMiuix.kt`、`AboutMaterial.kt`），来源审计时应一并核清并补齐归属。
- 发布前确认根目录存在 `LICENSE.txt` 与 `NOTICE`，且 README、许可证文件与发布说明口径一致。

> 以上为工程层面的许可证说明，不构成法律意见；如需法律确定性请咨询法务。

## 9. 发布检查清单

- [ ] `app/build.gradle.kts` 中 `versionCode` 已递增、`versionName` 为本次发布版本
- [ ] `CHANGELOG.md` 包含本次发布的用户可见变更
- [ ] 本地 `./gradlew lintDebug assembleDebug` 通过
- [ ] 本地 `./gradlew assembleRelease` 通过并产出已签名 APK
- [ ] 已打标签 `v{versionName}` 并推送
- [ ] GitHub Actions Release 构建成功，两个 APK + `SHA256SUMS.txt` 已上传
- [ ] 仓库已包含 `LICENSE.txt`（GPLNC-1.0）与 `NOTICE`，并保留上游与第三方许可声明
