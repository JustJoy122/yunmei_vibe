
<div align="center">
    
# <img src="docs/assets/yunmei-static-transparent.svg" width="28" height="28"/> 云莓氛围

[![星标数](https://img.shields.io/github/stars/JustJoy122/yunmei_vibe?style=for-the-badge&color=orange&label=Star)](https://github.com/JustJoy122/yunmei_vibe)
[![正式版](https://img.shields.io/github/v/release/JustJoy122/yunmei_vibe?label=正式版&color=purple&style=for-the-badge)](https://github.com/JustJoy122/yunmei_vibe/releases)
[![预览版](https://img.shields.io/github/v/release/JustJoy122/yunmei_vibe?include_prereleases&label=预览版&color=yellow&style=for-the-badge)](https://github.com/JustJoy122/yunmei_vibe/releases)
[![开源许可证](https://img.shields.io/github/license/JustJoy122/yunmei_vibe?label=开源许可证&style=for-the-badge)](https://github.com/JustJoy122/yunmei_vibe/blob/main/LICENSE.txt)
[![下载量](https://img.shields.io/github/downloads/JustJoy122/yunmei_vibe/total.svg?label=下载量&color=darkgreen&style=for-the-badge)](https://github.com/JustJoy122/yunmei_vibe/releases)
[![仓库大小](https://img.shields.io/github/repo-size/JustJoy122/yunmei_vibe?label=仓库大小&style=for-the-badge&color=3cb371)](https://github.com/JustJoy122/yunmei_vibe)
[![仓库语言](https://img.shields.io/github/languages/top/JustJoy122/yunmei_vibe?style=for-the-badge)](https://github.com/search?q=repo%3AJustJoy122%2Fyunmei_vibe++language%3AKotlin)
[![最低 Android 12](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&style=for-the-badge)](https://github.com/JustJoy122/yunmei_vibe#环境与硬件要求)<br/>
[<img alt="下载应用，请到 GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="180">](https://github.com/JustJoy122/yunmei_vibe/releases/latest/)

</div>

云莓氛围是一款：
- [DeepSeek API](https://platform.deepseek.com) 为燃料
- [Deepseek 网页端](https://chat.deepseek.com/) 任产品经理
- [DeepSeek Harness](https://www.deepseek.com/harness/) 掌勺
- [Miuix](https://github.com/compose-miuix-ui/miuix) / [Material 3 Expressive](https://developer.android.com/develop/ui/compose/designsystems/material3) / COUI（实验性、可选）三主题摆盘

的云莓智能第三方 Android 客户端。当前版本的 UI、架构与 BLE 通信协议均已完全重写，不再依赖任何早期实现。

> 可选主题：Material 3 Expressive / Miuix / COUI（实验性、可选）。

## 软件截图

左：Miuix（未开启莫奈取色）；右：Material 3 Expressive（已开启莫奈取色）。深浅色随 GitHub 主题自动切换。README 同时展示 Miuix / Material 两列（共 12 张）与下方 COUI（实验性、可选）两组：COUI-suqi8（默认）与 COUI-ItosEO（基于 COUI-Kit 的独立实现）各 8 张，均覆盖首页、门锁、设置、关于页的浅色 / 深色截图。自动截图流程还会为四个引擎生成浅色 / 深色的门锁详情与开门记录（Material / Miuix 另含首页、门锁、设置），完整 44 张都在 `docs/screenshots/`。

<p align="center"><i>以下截图由 GitHub Actions 自动生成，对应当前版本：<b><!--VER-->0.5.1-dev (75b8a66)<!--/VER--></b></i></p>
<!-- 上面这一行的版本号由 .github/workflows/screenshots.yml 自动替换：
     打 tag 触发时为 tag 名，手动触发时为「versionName-dev (短 commit)」。
     手动触发时在 Actions 页面选择要运行的工作流分支并填 ref（默认 main，只接受远程分支名）；截图会回写到 ref 对应的分支。
     手改 README 时请保留该行里的 VER 起止标记（形如 HTML 注释），否则自动替换会失效。 -->

<div align="center">

<table>
  <tr>
    <th align="center">Miuix</th>
    <th align="center">Material 3 Expressive</th>
  </tr>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/miuix_dark_home.png">
        <img src="docs/screenshots/miuix_light_home.png" width="360" alt="Miuix 主题首页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/material_dark_home.png">
        <img src="docs/screenshots/material_light_home.png" width="360" alt="Material 主题首页（莫奈取色）">
      </picture>
    </td>
  </tr>
</table>

<details>
<summary>查看更多软件截图……</summary>
<br>
<table>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/miuix_dark_locks.png">
        <img src="docs/screenshots/miuix_light_locks.png" width="360" alt="Miuix 门锁页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/material_dark_locks.png">
        <img src="docs/screenshots/material_light_locks.png" width="360" alt="Material 门锁页">
      </picture>
    </td>
  </tr>
</table>

<br>
<table>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/miuix_dark_settings.png">
        <img src="docs/screenshots/miuix_light_settings.png" width="360" alt="Miuix 设置页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/material_dark_settings.png">
        <img src="docs/screenshots/material_light_settings.png" width="360" alt="Material 设置页">
      </picture>
    </td>
  </tr>
</table>

<br>
<table>
  <tr>
    <th align="center" colspan="2">COUI（实验性、可选）</th>
  </tr>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_dark_home.png">
        <img src="docs/screenshots/coui_light_home.png" width="360" alt="COUI 主题首页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_dark_locks.png">
        <img src="docs/screenshots/coui_light_locks.png" width="360" alt="COUI 主题门锁页">
      </picture>
    </td>
  </tr>
</table>

<br>
<table>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_dark_settings.png">
        <img src="docs/screenshots/coui_light_settings.png" width="360" alt="COUI 主题设置页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_dark_about.png">
        <img src="docs/screenshots/coui_light_about.png" width="360" alt="COUI 主题关于页">
      </picture>
    </td>
  </tr>
</table>

<br>
<table>
  <tr>
    <th align="center" colspan="2">COUI-ItosEO（基于 COUI-Kit 的独立实现）</th>
  </tr>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_itos_dark_home.png">
        <img src="docs/screenshots/coui_itos_light_home.png" width="360" alt="COUI-ItosEO 首页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_itos_dark_locks.png">
        <img src="docs/screenshots/coui_itos_light_locks.png" width="360" alt="COUI-ItosEO 门锁页">
      </picture>
    </td>
  </tr>
</table>

<br>
<table>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_itos_dark_settings.png">
        <img src="docs/screenshots/coui_itos_light_settings.png" width="360" alt="COUI-ItosEO 设置页">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/coui_itos_dark_about.png">
        <img src="docs/screenshots/coui_itos_light_about.png" width="360" alt="COUI-ItosEO 关于页">
      </picture>
    </td>
  </tr>
</table>
</details>

</div>


## 功能特性

- [x] **三页信息架构**：首页（含开门操作）/ 门锁 / 设置。
- [x] **一键开门**：BLE 快速连接 / 扫描自动回退、进度环；按官方节奏 20 字节分片 + 100 ms 间隔写入，并以门锁回传帧判定成败。
- [x] **加密门锁**：支持 `D2D3` 封装的 AES 型号门锁（在门锁详情页填写 32 位十六进制密钥）。
- [x] **临时密码闭环**：能力表判定支持时，一帧同时写入 6 位临时密码（`A5`）与开门指令（`A7`），并把本次密码纳入开门记录。
- [x] **电量同步**：开锁回传的 `AA/AB` 电量与电压会写回本地并上报服务端；首页、门锁列表与详情页展示「电量 + 上次更新」。
- [x] **云端取码与打卡**：获取 6 位开门密码；定位打卡支持「每次询问 / 重新定位并保存 / 使用上次位置」三种方式。
- [x] **门锁管理**：列表（KernelSU 风格卡片）、设为默认、删除、详情、扫码 / 粘贴链接 / 深链添加、登录拉取。
- [x] **开门记录**：独立页面按账户拉取学校服务记录，内置「上传本软件记录」开关。
- [x] **群组成员**：独立页面展示同宿舍成员的头像、身份、宿舍、学院 / 班级与有效期，点击姓名可拨号或存入通讯录。
- [x] **账号管理**：登录、保存账号、切换账号。
- [x] **三主题与外观**：Material 3 Expressive / Miuix / COUI（实验性、可选）切换；COUI 下可选择「COUI 开源库」：COUI-suqi8（默认）或 COUI-ItosEO（基于 COUI-Kit 的独立组件引擎，页面、弹层、顶栏、底栏与全局提示均使用所选引擎渲染）；Monet 动态取色、AMOLED 纯黑、页面缩放、背景毛玻璃、悬浮底栏、液态玻璃等。
- [x] **兼容旧客户端**：分享二维码 / 链接双向解析。

## 开始使用

### 环境与硬件要求
- **操作系统**：Android 12 (API 31) 及以上版本。
- **蓝牙 (BLE)**：**必需**。开门功能依赖低功耗蓝牙与门锁通信，请确保手机支持 BLE 并在使用时保持开启。
- **定位服务**：**必需**。用于蓝牙扫描以及定位打卡功能。
- **相机**：*可选*。用于扫描分享二维码添加门锁。

> **源码构建（开发）前置**：JDK 21 与 Android SDK 37.1（平台包 `platforms;android-37.1`）；详见[开发文档的构建说明](docs/DEVELOPMENT.md#构建说明)。

### 网络与访问要求
- **云莓服务访问**：App 需连接至云莓智能服务端（`yunmeitech.com`）及您所在学校的服务器以完成登录、取码和打卡，请保持网络畅通。
- **GitHub 访问**：由于本项目的下载渠道和应用内更新检查依赖于 GitHub，部分网络环境下（如中国大陆）可能需要配置网络代理或加速工具才能正常访问 Releases 页面或接收更新提示。
- **更新包下载**：应用内更新已内置 GitHub 镜像加速与测速功能，国内用户下载更新包时会自动选择延迟最低的节点，无需额外配置代理。

### 下载与安装

- **正式版（推荐日常使用）**：
    前往 [最新正式版 Release](https://github.com/JustJoy122/yunmei_vibe/releases/latest) 页面，下载带有 `release` 标签的 `YunmeiVibe-vX.Y.Z-release.apk`。
- **测试版（体验最新功能）**：
    前往 [所有 Release 列表](https://github.com/JustJoy122/yunmei_vibe/releases) 页面，寻找带有 `Pre-release` 标签的最新版本（如 `ci-XXXXXXXX-XX`），下载对应的 APK。
- 下载 APK 后，在手机上点击安装（首次安装可能需要允许“安装未知来源应用”）。

### 账号登录与初始化
- **账号说明**：本软件是基于云莓智能官方平台的第三方客户端，**没有内置独立的账号体系**。您必须拥有所在单位分配的云莓智能账号才能使用。
- **登录流程**：打开 App 后，进入「门锁」页面的账号区域，输入账号与密码（密码在传输前会自动进行 MD5 加密，不会明文保存），即可登录并自动拉取您名下的门锁列表。


## 已知限制

- 在部分设备或系统版本上，通知的「实况 / 流体云」形态可能显示不完整（例如只显示百分比、或某些阶段没有文字）。
- 小米手机上的「超级岛」支持尚未经过真机验证，可能显示异常或回落到普通通知。
- 本版本最低支持 Android 12 (API 31)；Android 13（API 33）以下不支持「渐进」顶栏模糊，相关选项会按系统能力降级。
- 打卡的「选择定位方式」弹窗在 COUI 主题下沿用 Material 样式，未接入 COUI 官方底部弹层；该弹窗目前只能点击空白处或按返回键关闭，暂不支持下滑关闭。

## 相关文档

- [更新日志](CHANGELOG.md)：v0.1.0-v0.3.9为历史回填，v0.4.0 开始为 git tag
- [开发相关](docs/DEVELOPMENT.md)：技术栈、软件运行要求、构建说明、项目结构、兼容性
- [发布规范](docs/RELEASE.md)：版本号、签名、产物命名、更新日志、CI 发布与许可证说明
- [更新协议](docs/UPDATE_PROTOCOL.md)：Release 正文与资产必须满足的格式，以及缺失时 App 端的降级行为

## 致谢
- 感谢早期开源项目 [yunmei_unintelligent](https://github.com/zxy19/yunmei_unintelligent) 在项目起步阶段提供的灵感与启发。当前项目的 UI、架构及 BLE 通信协议均已完全重构。
- 感谢 [@PhoenixTreeZh](https://github.com/PhoenixTreeZh) 在早期针对官方 BLE 协议的逆向分析与测试验证。其探索为项目提供了重要参考，当前云莓的 BLE 模块（包括 A5 闭环、AES 支持等）已完全基于官方协议独立实现。
- 感谢 [KernelSU-Style-UI-Kit](https://github.com/chenaizhang/KernelSU-Style-UI-Kit) 、[KernelSU](https://github.com/tiann/KernelSU) 和 [InstallerX-Revived](https://github.com/wxxsfxyzm/InstallerX-Revived) 的前端框架，没有你们本项目的 UI 无以成型
- 本项目使用了 [这些第三方库和框架](./docs/DEPENDENCIES.md)

## 相关活跃项目

- [云莓 Lite](https://github.com/PhoenixTreeZh/yunmei-lite) - 独立逆向开发的开源极简客户端。本项目早期曾参考其协议分析结论，当前 BLE 实现已独立完成。
- [CloessyHarmony](https://github.com/Hannyueh/CloessyHarmony) - 基于云莓 Lite 核心逻辑开发的鸿蒙原生客户端版本。

## 立场声明 / Statement

- 项目作者反对 Anthropic 限制公众开展 LLM 预训练研究的政策，尤其是对自身研究给予豁免的做法。
- 项目作者不授权 Anthropic 及其关联方将本项目代码用于训练、评估或其他用途。
- 本声明是社区立场的表达，不构成许可证的附加条款，不改变本项目在 GPL-3.0 下的任何权利与义务；GPL-3.0 继续完整有效。

## 隐私处理

我们不会处理您的任何数据。您的个人信息（账号密码，位置等）将直接发送给云莓智能或存储于 SharedPreferences 中

<div align="center">

**如果这个项目对您有帮助，请点亮 Star ⭐**
<a href="https://www.star-history.com/?repos=justjoy122%2Fyunmei_vibe&type=timeline&releases=&legend=bottom-right">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=justjoy122/yunmei_vibe&type=date&theme=dark&legend=bottom-right" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=justjoy122/yunmei_vibe&type=date&legend=bottom-right" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=justjoy122/yunmei_vibe&type=date&legend=bottom-right" />
 </picture>
</a>

</div>

<details>
<summary>查看声明</summary>

- 本项目基于 [GNU General Public License v3.0](LICENSE.txt) 获得许可，并使用该许可证开源
- 本项目代码使用人工智能技术辅助生成，根据中华人民共和国[《人工智能生成合成内容标识办法》](https://www.cac.gov.cn/2025-03/14/c_1743654684782215.htm)及 [GB 45438-2025《网络安全技术 人工智能生成合成内容标识方法》](https://openstd.samr.gov.cn/bzgk/std/newGbInfo?hcno=F32EA2A561F1886CD8D606513512D547)的规定，特此进行显式标识，代码内容仅供参考
- 本项目并非任何设备制造商、软件开发者、教育科研机构、品牌方或服务提供商的官方项目
- 除非相关页面另有明确说明，本项目未获得任何相关主体的赞助、授权、委托运营或官方认可，与其不存在代理、隶属、合资、雇佣、合作伙伴关系或其他形式的从属、关联关系。本项目发布的内容亦不代表相关品牌方、厂商或服务提供商的立场
- Android、DeepSeek、云莓智能，以及本项目提及的其他品牌名称、产品名称、服务名称、商标、标识与图形，均可能为其各自权利人所有的商标或注册商标
- 本项目对上述名称、商标及标识的使用，仅限于对相关产品或服务进行识别、介绍、说明或提供兼容性信息，不表示本项目拥有相关商标权，也不意味着相关权利人对本项目提供任何形式的认可、授权、赞助或背书
- 本项目与 GitHub, Inc. 、Google Inc. 、Microsoft Corp. 、杭州深度求索人工智能基础技术研究有限公司以及杭州云莓科技有限公司等实体、机构、企业、组织或个人没有从属关系

</details>
