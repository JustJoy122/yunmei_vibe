# 应用内更新协议

这份文档规定「GitHub Release 要长什么样」，App 里的更新检查才能正确工作。
发版流程本身见 [RELEASE.md](RELEASE.md)，这里是它必须满足的**数据契约**。

## 为什么会有这份契约

App 不依赖任何自建更新服务器，而是直接读本仓库的 GitHub Release：

- **检查**：`/repos/JustJoy122/yunmei_vibe/releases/latest`（正式版）或
  `/releases?per_page=30`（测试版，只取 `prerelease` 或 `ci-` 前缀的 tag）。
- **下载**：Release 里 APK 资产的 `browser_download_url`。

Release 的正文与资产是唯一的传递渠道，所以它们的格式必须稳定。相关代码：

| 位置 | 作用 |
| --- | --- |
| `app/src/main/java/com/yunmei/vibe/ui/util/UpdateChecker.kt` | 解析 Release，产出 `LatestVersionInfo` |
| `app/src/main/java/com/yunmei/vibe/ui/util/ApkDownloader.kt` | 下载、校验、拉起安装器 |
| `.github/workflows/release.yml` | 正式版发版 |
| `.github/workflows/build-debug.yml` | 测试版发版 |

## 契约一：正文必须带 `versionCode`

正式版与测试版的 Release 正文里都要求这样一行：

```
- versionCode: 34
```

- 位置不限，正文任意一行的任意位置都能识别。
- 解析用的正则同时接受 `versionCode 34`、`versionCode: 34`、`versionCode：34`（全角冒号），
  大小写不敏感。
- 资产文件名里如果写了 `versionCode` 或 `vc` 也会被当作兜底来源
  （如 `YunmeiVibe-v0.5.1-vc34-release.apk`），但**不要依赖这条**，正文才是正式约定。

为什么不用 `versionName`：语义化版本会被用来做实验分支（`0.6.0-experimental`），
字符串比较不可靠；`versionCode` 单调递增，是唯一可靠的比较依据。

## 契约二：资产必须带摘要

发版必须同时提供两个文件：

| 资产名 | 内容格式 |
| --- | --- |
| `<APK 文件名>.sha256` | 单个 64 位十六进制摘要，允许附带文件名 |
| `SHA256SUMS.txt` | `sha256sum` 格式，每行 `<摘要>  <文件名>` |

例如：

```
dist/YunmeiVibe-v0.5.1-release.apk
dist/YunmeiVibe-v0.5.1-release.apk.sha256
dist/SHA256SUMS.txt
```

`.apk.sha256` 的**文件名必须与被下载的 APK 完全一致再加 `.sha256`**，
App 是按 APK 文件名去匹配它的（`UpdateChecker.kt` 里
`val expected = "$apkName.sha256"`）。改名了就会退到 `SHA256SUMS.txt`。

两个文件都要上传：单文件用于快速校验，`SHA256SUMS.txt` 用于兜底，
也是用户手动核对时最方便的形式。

## 缺失时的降级行为

App 不会因为这些缺失而报错，它会静默降级——所以发版时漏掉，通常没人发现。

| 缺失内容 | 降级结果 |
| --- | --- |
| 正文没有 `versionCode` | 改为比较 `versionName` 的点分段（`compareVersion`），遇到带后缀的版本号（如 `0.6.0-dev`）判定可能失真 |
| 没有 `<APK>.sha256` 资产 | 改读 `SHA256SUMS.txt` 里对应文件名那一行 |
| 两个摘要文件都没有 | **跳过 SHA-256 校验**，只校验文件大小、包名与 `versionCode`（`ApkDownloader.verify` 中 `expected.isNotBlank()` 为假时直接放行） |
| `SHA256SUMS.txt` 无法读取或内容为空 | 与上一行相同（读失败会被 `runCatching` 吞掉，只写一条 `Log.i`） |

跳过摘要意味着：镜像节点若返回被替换过的 APK，只能靠包名与 `versionCode` 拦住，
内容是否被篡改无法发现。所以「有摘要」是这个功能的安全前提，不是可选项。

## 发版自检清单

打完 tag、Release 生成之后，用下面两条命令确认契约生效：

```bash
# 1) 正文里必须有 versionCode
curl -s https://api.github.com/repos/JustJoy122/yunmei_vibe/releases/latest \
  | grep -o '"body": *"[^"]*versionCode[^"]*"' | head -1

# 2) 资产里必须有 .sha256 与 SHA256SUMS.txt
curl -s https://api.github.com/repos/JustJoy122/yunmei_vibe/releases/latest \
  | grep -o '"name": *"[^"]*"' | grep -E '\.apk|sha256'
```

预期输出应包含：

```
"name": "YunmeiVibe-v0.5.1-release.apk"
"name": "YunmeiVibe-v0.5.1-release.apk.sha256"
"name": "SHA256SUMS.txt"
```

## 工作流现状

`release.yml` 已经实现上述约定：

- 读取版本号步骤同时导出 `VERSION` 与 `VERSION_CODE`（从 `app/build.gradle.kts` grep）。
- 正文里写 `- versionCode: $VERSION_CODE`。
- 打包步骤生成 `dist/YunmeiVibe-v${VERSION}-release.apk.sha256`。
- `files:` 包含 `dist/*.apk`、`dist/*.apk.sha256`、`dist/SHA256SUMS.txt`。

`build-debug.yml` 同样写 `- versionCode: $VERSION_CODE`，并上传 `SHA256SUMS.txt`
（测试版不单独产出 `.apk.sha256`，走 `SHA256SUMS.txt` 兜底）。

> 注意：这套改动是在 `v0.5.0` 之后落地的。`v0.5.0` 及更早的 Release
> 正文没有 `versionCode`、资产没有 `.sha256`，因此对它们的更新检查会走降级路径。
> 从下一个 tag 起才完整生效。

## 修改这份契约时

改 `UpdateChecker` / `ApkDownloader` 里任何与字段名、正则、资产命名有关的逻辑，
必须同步改这份文档与两个 workflow；反过来也一样。三处不一致时，
App 端永远静默降级，不会有任何报错提示。
