# Changelog - 云莓氛围

所有值得注意的项目变更都会记录在此文件中。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

每个版本条目均附 GitHub 版本对比链接（`v{上一个版本号}...v{当前版本号}`），
并在文件末尾维护链接定义，使版本号在 Markdown 渲染时可点击。

---

## [Unreleased]

### 添加

- COUI 主题新增实验性「COUI 开源库」选择项：默认继续使用 COUI-suqi8；可切换为 COUI-ItosEO（基于 COUI-Kit 的独立组件引擎），切换后 COUI 页面、弹层、顶栏、底栏与全局提示均由所选引擎渲染。选择仅对 COUI 生效，Material 与 Miuix 不受影响；旧实验值 `coui_kit` 读取时自动回退为 COUI-suqi8。
- 实验性 COUI 主题（可选第三套 ColorOS 风格界面）：可在「设置 → 视觉与主题 → 界面风格」中切换。主题覆盖首页、门锁列表、门锁详情、群组成员、登录、开门记录、个人资料、换绑手机号、账号安全、设置及其二级页、关于、软件更新、开源许可等页面，应用统一承载卡片、偏好行、下拉、滑块、顶栏、底栏、弹层、底部面板与操作提示；深浅模式、莫奈取色开关、种子色、色彩风格与 AMOLED 设置均按当前选项生效。COUI 下的用户可见结果：关于页采用新的 Hero 布局，应用名、版本与「查看源代码」胶囊按钮合并展示；开源许可独立成页，分组列出各开源库并可查看许可证全文与项目链接；首页开门卡片带开门结果动画，状态卡使用语义色与官方标签，门锁成员与账号入口使用线条图标；设置页备份与还原行与其它设置行对齐，弹层开关时列表底部留白保持稳定；弹层退场时保留完整内容，退场期间不接受重复点击，删除、覆盖、注销等操作在退场后执行；AES 密钥弹窗每次重新打开都会重置为当前密钥，复制门锁链接使用应用内提示条。COUI-ItosEO 下底栏、首页状态卡、卡片与列表间距、偏好行、下拉、滑块、警告、禁用态、设置与账号页入口及图标均按 COUI-Kit/ItosEO 参考与 COUI-suqi8 语义对齐，用户可见内容与 COUI-suqi8 等价；图标统一使用线条语义，无可用对应来源的少量产品图标保留并登记，不用随意图标冒充映射。

### 更改

- **最低系统版本调整为 Android 12（API 31）**：COUI-ItosEO 使用的 COUI-Kit 要求 API 31；Android 8–11 设备将无法安装或升级本版本，该变更影响所有主题。
- 首页操作卡片：三个主题下各自合并成组——Miuix 与 COUI 合并为单张卡组，Material 合并为单列分段组；开门、打卡、取码之间使用统一分隔线，锁状态卡仍独立于卡组之外。
- 操作提示：开门与蓝牙相关提示、备份与还原结果、保存日志、门锁列表消息改为应用内提示条，成功与失败各有配色。
- COUI 主题升级至 2.3.0，并新增深色模式档位设置（自动 / 增强 / 适中 / 柔和，仅深色生效，默认跟随系统）。
- 依赖更新：materialKolor 6.1.0（改用 `material-kolor-material3`）、core-ktx 1.20.0、lifecycle 2.11.1、activity-compose 1.13.1、concurrent-futures 1.3.0、androidx.test ext:junit 1.3.0 / runner 1.7.0；Material 主题新增 6.1.0 支持的色彩风格与色彩标准（如 Cmf、SPEC_2026），Miuix 与 COUI 只展示它们实际支持的共同选项，分享的偏好值会自动回退。

### 修复

- 统一 Material、Miuix、COUI-suqi8 与 COUI-ItosEO 的颜色角色：次要与说明文字改用语义色，Miuix 底栏与侧栏按选中态切换实心/线性图标、悬浮底栏未选态按库默认降低亮度；COUI 首页状态卡与打卡徽章、底栏、门锁详情、软件更新进度及设置预览改用主题语义色，深浅色、莫奈/种子色与 AMOLED 下表现更一致。
- 演示 / 截图构建改用全内存沙盒，不再把示例账号、门锁、会话与设置写入真实存储，并使用独立的 `app/build-demo` 目录，不会清理或覆盖普通 debug APK；普通 debug 与 release 构建不会启用演示数据，普通 debug 启动时会保守清理旧演示版本遗留的完整示例记录，字段不完全匹配的条目保持不动。
- 删除账号时一并清理该账号的档案缓存，避免多账号并存时残留已删除账号的缓存数据。
- 软件更新检查与镜像测速在快速切换通道或退出后，旧任务的结果可能覆盖新状态；现已取消旧任务并丢弃过期结果。
- 页面缩放设置超出 80%–110% 范围时，界面比例可能异常；现已限制到安全范围。
- COUI 顶栏滚动时的辉光偏移可能不及时跟随；现改为随滚动状态读取。

## [0.5.1] - 2026-12-07

**Full changelog**: [v0.5.0...v0.5.1](https://github.com/JustJoy122/yunmei_vibe/compare/v0.5.0...v0.5.1)

### 添加

- 软件更新二级页：检查更新、按版本分组的更新日志、正式版 / 测试版通道切换、启动自动检查开关、「跳过此版本」；支持应用内下载、进度显示、SHA-256 校验，校验通过后拉起系统安装器。
- 下载镜像：内置 10 条 GitHub 加速前缀与直连，自动 / 手动切换；进入页面并发测速（HEAD 失败退回 Range 请求，单源 1500ms 超时），按延迟升序展示，结果缓存 30 分钟。
- 实况通知扩展到 vivo 原子岛与 OPPO 流体云：厂商能力可用时挂载对应参数，不可用时静默退回原有通知，不影响主流程。
- 系统选择器：相册与文件选择统一改用 Photo Picker 与 SAF，不再依赖存储权限。
- 触感反馈统一为 `AppHaptics`（TAP / TOGGLE / SUCCESS / ERROR / LONG_PRESS 五类），振幅随「震动强度」缩放；新增长按反馈。
- 跨主题中间件：`AppCard`、`AppTopBar`、`AppDropdown`、`AppSlider`、`AppSettingItem`、`AppTextField`、`AppWarningCard`、`AppConfirmDialog`、`AppStatusTag`、`AppAvatarPickerMenu`、`AppColorTokens`，页面按「组件内部分派、页面不再写 when」的方式接入。
- 自动截图工作流增强：底栏按钮加 `testTag` 并暴露为资源 id，查找改为 `By.res → By.desc → By.text` 三级兜底，失败时同时输出界面层级与截图。

### 更改

- 设置页改为「一级分类 + 二级配置」：「视觉与主题」「交互与手势」两个二级页承接原「外观与个性化」的全部条目，一级页只保留入口。
- 「视觉与主题」页按参考项目重排：取色与深色模式改为无卡片背景的顶层行，其后是「界面风格 / AMOLED / 色彩风格 / 色彩标准」卡片组与「界面材质与尺寸」卡片组。
- 触感与返回逻辑收拢：新增 `Navigator.safePop()`，9 处返回入口统一走「仅在 RESUMED 时出栈」，转场动画期间不再重复回退。
- 更新检查改为优先比较 `versionCode`（正文标注或资产名均可解析），缺失时回退版本名比较；Release 同时产出 `SHA256SUMS.txt` 与 `<apk>.sha256`。
- 依赖更新：uiautomator 2.4.1（解决 `concurrent-futures` 版本约束冲突）、datastore 1.3.0、Gradle Wrapper 9.9.3。

### 修复

- 更新检查读取 `SHA256SUMS.txt` 时固定读 64KB，会在小文件上抛 `EOFException` 并静默失败，改为整读并限制上限。
- `versionCode` 解析兼容 `versionCode 33`、`versionCode: 33`、全角冒号等写法。
- 关闭莫奈取色时，首页「门锁就绪」横幅的固定品牌绿散落在页面内，已集中到 `AppBannerColors`。

### 移除

- 零调用点的 `AppSwitch.kt`，以及 `lint-baseline.xml` 中 12 条已失效的 `UnusedResources` 记录、13 条失去引用的字符串。

## [0.5.0] - 2026-11-27

**Full changelog**: [v0.4.9...v0.5.0](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.9...v0.5.0)

### 添加
- 控制中心磁贴：新增「开门」「打卡」两个快捷设置磁贴，与桌面快捷方式共用同一套跳板 Activity 与前台服务，兼容 Android 14 对磁贴启动 Activity 的限制。
- 安全存储迁移到 Tink：账号与门锁数据改用 Tink AEAD（`AES256_GCM`，主密钥存 Android Keystore），旧版加密数据首次启动时一次性迁移，备份规则排除密钥相关文件。
- 个人中心页：展示学号、姓名、手机号，以及学籍（学院 / 专业 / 班级 / 年级）与住宿信息（校区 / 楼栋 / 宿舍 / 床位）；支持多账号切换与删除。
- 头像更换：个人中心头像角标可拍照或从相册选择，自动居中裁方压缩后上传到服务端。
- 账号安全：新增「重设密码」（短信验证码 + 60 秒倒计时 + 密码强度校验）、「换绑手机号」与「注销账号」；换绑与注销成功后回到登录页。
- 多级危险确认：新增可复用的阶梯式警告弹窗（内容淡入过渡），「自动开门 / 开门后自动退出」的互斥冲突与「注销账号」均改为逐级加重的确认，最后一级使用红色强警告文案。
- 通知结束态：任务结束后通知不再被系统回收重建，而是先降级为可滑动的普通通知；成功任务 10 秒后自动清除，点击通知进入应用会取消待执行的清除。
- 登录会话持久化：重启应用后自动恢复登录态与学校域 token，会话过期时静默续期并重试一次，不再直接退到登录页。
- 打卡卡片重做：新增「已打卡 / 未打卡」状态徽章，第二行按状态显示打卡时间或打卡时段，禁用态整体降透明。
- 应用图标动态取色：新增 `values-v31` 动态色定义，图标背景与前景在 Android 12+ 跟随系统强调色。
- 截图自动化：新增 Debug 演示数据与网络 Mock、androidTest 截图用例以及 GitHub Actions 工作流，自动生成 README 用图（4 种主题组合 × 3 个页面）。
- 关于页：新增「官方服务条款」（服务协议 / 隐私政策，用 Custom Tabs 打开）与备案号展示。

### 更改
- 架构：抽离 `UnlockFlow`，统一「首页直接开锁」与「快捷方式 / 磁贴经前台服务」两条链路的前置校验（蓝牙开关、默认门锁、蓝牙权限、门锁可用性、8 秒冷却、密钥刷新），消除两份实现不一致的风险。
- 首页、门锁列表、门锁详情、设置页按 KernelSU 取色 Token 统一：页面 `surfaceContainer`、卡片 `surfaceBright`、说明文字 `onSurfaceVariant`，卡片与状态标签风格一致。
- Miuix 输入框改为标题与内容左对齐（原为值右对齐），登录与账号相关表单风格统一。
- 账号入口从设置页迁至门锁页，门锁页新增「我的账号」卡片（头像 + 姓名 + 学号）；个人中心新增「账号安全」分组。
- 个人档案与群组成员名单改为「缓存优先 + 静默刷新」（SWR）：先显示本地缓存再回源，刷新失败时保留列表并提示「已展示本地记录」。
- 依赖升级：Tink 1.24.0、materialKolor 5.0.1、AboutLibraries 15.3.0、AndroidX Browser 1.10.0、kotlinx-serialization 1.13.0、NavigationEvent 1.2.0、Gradle Wrapper 9.9.2。
- CI：Pull Request 增加 lint 检查与改动路径过滤（纯文档改动跳过构建），Maven 依赖源补充阿里云镜像，截图工作流支持手动触发与 tag 触发并自动回写 README。
- 外部链接统一走 Chrome Custom Tabs：关于页「查看源代码」、服务协议 / 隐私政策，以及开源许可弹窗内各库的主页与许可证链接，不再调用系统浏览器或 Compose 的 `UriHandler`。
- 文档同步：README 截图区改为深浅色自适应模板，`DEPENDENCIES.md` 与 `DEVELOPMENT.md` 更新依赖版本与项目结构。

### 修复
- 个人中心头像不显示：网络请求移出主线程。
- 底栏切页动画改用 spring 动画，切换更跟手（不再按像素距离算时长）。
- 弹窗不响应返回键：为 Material 对话框与底部弹窗补充导航事件桥接，返回键只关闭弹窗而不再退出页面。
- 通知相关 Lint 报错与磁贴低版本 API 废弃告警。
- AMOLED 模式下卡片仍为深灰：补齐 `surfaceBright` 并让 Miuix 色板在 AMOLED 下压黑。
- 首页单位名称显示为编号：优先使用服务端下发的单位名，本地映射表仅作兜底。

### 移除
- NFC 权限与 `uses-feature` 声明（官方应用不具备 NFC 能力，属历史遗留）。
- `security-crypto` 依赖与旧加密库兼容代码：旧格式数据不再读取，`yunmei_secure.xml` 原样保留但不再使用。
- 未使用的搜索与筛选组件（`SuperSearchBar`、`FilterNumber`、`BaseFieldFilter`、`MenuPositionProvider`、`SearchStatus`）、废弃文案与调试日志。
- 根目录旧整屏示例图，截图统一由 CI 生成到 `docs/screenshots/`。

## [0.4.9] - 2026-11-09

**Full changelog**: [v0.4.8...v0.4.9](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.8...v0.4.9)

### 添加
- AES 加密门锁：门锁详情页新增「设置 AES 密钥」（32 位十六进制），开锁时按官方 `D2D3` 外层封装（AES/CBC/PKCS5Padding）加密发送，回传帧解密后按普通帧判定结果。
- `A5` 临时密码闭环：拉取型号能力表（`pwdSupport` / `pwdLength` / `aesSupport`），支持时一帧同时写入 6 位临时密码与开门指令，并把本次密码纳入开门记录。
- 开门记录页：按账户拉取单位服务记录（`lockrecord/getrecordbyschool`），内置「上传本软件记录」开关与数据来源提示。
- 群组成员页：展示同宿舍成员头像、身份、宿舍、学院 / 班级与有效期；点击姓名可拨号或存入通讯录，数据来自 `dormuser/getbyloginuser` 与 `student/getbydormloginuser`。
- 电量与更新时间同步：`getuserlock` 的 `lockElectricity` / `updateTime` 落库，首页、门锁列表与详情页展示；开锁回传的 `AA/AB` 电量与电压写回本地并随记录上报。
- 开门冷却：成功开门后 8 秒内再次开门直接提示，不发起蓝牙连接。
- 顶栏模糊样式：新增「高斯 / 渐进」两档（渐进需要 API 33 的 `RuntimeShader`）。
- 全局跳转箭头：所有可进入下一级页面或弹出二级菜单的卡片统一右箭头。

### 更改
- 依赖升级：AGP 9.5.0、Retrofit 3.0.0、OkHttp 5.5.1、kotlinx-serialization 1.12.0、core-ktx 1.19.1、HiddenApiBypass 6.2，并移除未使用的 `logging-interceptor` / `coil` / `haze` / `navigation-compose`。
- 清理废弃代码与未使用资源：整理无用 import、无引用文案与纯调试日志，刷新 lint baseline，行为不变。
- 门锁列表卡片按 KernelSU `ModuleItem` 重写：单位 / 电量副标题、默认标签、底部动作按钮，默认门锁置顶。
- 门锁详情页拆为「信息 / 操作 / 分享」三组，补齐位置、型号、协议能力（加密 / 密码位）、电量与上次更新时间。
- Material 取色 Token 对齐 KernelSU：页面 `surfaceContainer`、卡片 `surfaceBright`、开关 `expressiveSwitchColors()`。
- 设置页不再被 `SDK>=34` 整块包裹：横移返回、页面切换手势、预测性返回与外观项按各自 API 门槛独立显示。
- 开门记录上报字段对齐官方：`userName` 改传用户 ID，补齐 `areaNo` / `buildNo` / `dormNo` / `lockLog` / `voltage` / `location`。
- 文案统一：「学校」改为「单位」；模糊与预测性返回补充分档说明。
- 文档同步：README、DEPENDENCIES 与 DEVELOPMENT 更新依赖版本与项目结构，并补入开门记录、群组成员两个页面。

### 修复
- Android 10 启动闪退：`RuntimeShader` 改为 API 33+ 懒加载（低版本降级为纯色高光），系统动态取色资源在 API 31 以下不再被读取。
- 低版本强调色不生效：API 31 以下改用自定义色板强制覆盖 Miuix 的取色结果。
- Miuix「关于」页闪退：应用图标改为矢量前景图，低版本不再加载自适应图标。
- `Mutex` 自锁导致取码 / 上报 / 群组成员请求永久挂起（`findSchool` 等挂起函数移出 `withLock`）。
- 首页 Banner 点击无反应：改由 ViewModel 状态驱动 Pager，不再依赖底栏镜像状态。
- 禁用态展示：不再显示 0% 进度环，改用静态灰边；Material 禁用容器不再叠加 38% 透明。

### 移除
- 未使用的 UI 组件（`SearchBar`、`DropdownItem`、`SuperEditArrow`、`SegmentedRadioItem`、`SearchBarFake` 等）。

## [0.4.8] - 2026-10-29

**Full changelog**: [v0.4.7...v0.4.8](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.7...v0.4.8)

### 添加
- AES 门锁型号判定与拦截：拉取门锁时同时读取 `locktype/all` 能力表，把 `lockTypeId` 与 `aesSupport` 写进门锁模型；开锁前判定为 AES 型号时直接提示「暂不支持该加密型号门锁，请在 GitHub 反馈」，不再发送无效帧。
- 深链唤起添加门锁：`yunmeiui://lock_info/<Base64>` 与 `yunmeiui://lock_id/<编号>` 由新入口 `ui/locks/AddLockLinkActivity` 接收，写入待处理槽位后跳转门锁页，解析仍由 `Lock.from` 统一完成。
- 粘贴链接导入：门锁页新增与「扫码添加门锁」平级的一级入口，点击时读取剪贴板中的分享链接（不做后台监听）。
- 添加门锁统一确认弹窗：扫码、深链、粘贴三条入口都只解析不写库，弹出确认框展示名称、编号、单位、MAC 与「已包含开门密钥/不含密钥」，确认后才写入。
- 开门进度新增「已发送，等待门锁响应」与「门锁已确认开锁动作」两个阶段。
- 打卡通知接入小米超级岛：与开门侧共用同一套 extras，等待选择定位方式时短文本显示「待处理」。

### 更改
- 开锁协议改为极简 OPEN 帧（`D0 | 长度 | 密钥 | A7`），不再把随机六位密码与 `ID01` 拼进同一帧。
- 写入改为 20 字节分片、每片间隔 100 ms，并在上一片写入回调返回后才发下一片；订阅 `6E400003` 成功之后才允许写。
- 开门前向服务端刷新一次门锁信息（密钥会被轮换、型号能力会更新），失败或超过 8 秒时静默回退本地快照，不阻塞开锁。
- 文案统一：界面中的「学校」改为「单位」（账号提示、服务器地址缺失、单位信息不存在、选择单位等），数据键名不变。
- 日志动作「保存日志」改为「保存本地」，并新增「直接分享」动作与独立文案 key。
- 「相机扫描」改为「相机拍照」，门锁页扫码说明精简为「扫描分享二维码」。
- 维护性更新：`gradle/actions/setup-gradle` v4 → v6、`softprops/action-gh-release` v2 → v3，zxing core 3.5.3 → 3.5.4。
- 文档：README 新增「开始使用」章节，覆盖环境与硬件要求（Android 8.0 及以上、蓝牙与定位必需、相机可选）、网络与访问要求、正式版/测试版下载与安装，以及账号登录与初始化说明。
- 文档：README 顶部 Release 徽章拆分为「正式版」「测试版」，补充 Material 3 Expressive 链接，致谢新增门锁 BLE 协议逆向的贡献者，并修正「隐私处理」的错别字。

### 修复
- 修复 BLE 开锁流程：解析 `6E400003` 上行回传，密钥失效（`SECRET_KEY_FAIL`）时提示「密钥失效，请重新获取」，收到 `D2`/`D3` 加密响应时明确提示当前版本无法解析，5 秒无响应即超时失败；不再以「写入成功」当作开锁成功。
- 蓝牙开关检测改用 `BluetoothManager`，消除 `BluetoothAdapter.getDefaultAdapter()` 的弃用警告。
- 移除首页状态卡片中恒真的 `default != null` 判断，消除三条 `Condition is always 'true'` 警告。

### 致谢
- 感谢 [@PhoenixTreeZh](https://github.com/PhoenixTreeZh) 反馈门锁开锁异常（App 提示成功、门锁却播报「添加成功」），并自行逆向复现、提供可对照的测试客户端与分享链接格式；本版的开锁帧简化、上行回传解析与型号能力表判定均据此完成。

## [0.4.7] - 2026-10-16

**Full changelog**: [v0.4.6...v0.4.7](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.6...v0.4.7)

### 更改
- 设置页重排：「账号」并入门锁页；「开锁」「取码与打卡」两个入口合并为带标题的「门锁行为」分组，并各为二级设置页。
- 首页移除三个开关（自动开门 / 开门后自动退出 / 自动获取密码），迁入二级设置页；业务逻辑与存储键均未改动。
- 「AMOLED 纯黑背景」图标修正为深色模式图标；图标风格对齐 KernelSU 参考（返回动画样式与页面缩放互换、设置页「关于」改填充 Info、主题设置页预览打勾改双色、Miuix 页面返回键统一为 `MiuixIcons.Back`）。
- 开门通知短文本精简：「开始扫描」→「扫描中」、「开始快速连接」→「快速连接」、「快速连接失败，使用常规模式尝试」→「扫描连接」。
- Gradle Wrapper 升级到 **9.8.1**（distributionUrl 指向腾讯云镜像）。
- miuix 依赖由 `0.9.4-103b737b-SNAPSHOT` 改为 **0.9.4 正式版**。
- 跳板 Activity 抽出公共基类 `ui/util/TrampolineActivity.kt`；「占位通知 + startForeground」抽出 `ui/util/ForegroundNotification.kt`。

### 修复
- 打卡「去开启定位」通知动作的隐式 PendingIntent 改为显式跳板 `ui/sign/SignSettingsTrampolineActivity.kt`（显式组件 + `FLAG_IMMUTABLE`，requestCode 与文案不变）。
- 备份还原的输入流改为 `use {}` 关闭，避免 `ContentResolver` 的文件描述符泄漏。
- 门锁详情页的数据读取下沉到 `LockDetailViewModel`，组合期不再直接访问 `LockStore` / `AccountStore`。
- 设置页与其它页面的「安全存储不可用」提示改为消费 `UiState.secureStoreAvailable`，不再在 Composable 中直接读容器。
- `Theme.kt` 的 `PaletteStyle` / `ColorSpec` 枚举解析改为 `runCatching` + 默认值，去掉 `!!` 与裸 `valueOf`。

### Security
- Code scanning 告警 **#1（隐式 PendingIntent）已闭合**：通知动作不再用隐式 Intent 构造 PendingIntent。

## [0.4.6] - 2026-10-11

**Full changelog**: [v0.4.5...v0.4.6](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.5...v0.4.6)

### 新增
- 通知实况短文本：等待用户操作时显示「待处理」，小米超级岛同步支持该状态文本。
- 打卡定位方式弹窗为三个选项补充说明文案：使用已保存的位置直接打卡 / 获取当前位置但不保存 / 获取当前位置并保存为默认。
- 打卡与开门提供前台跳板入口，通知上的动作按钮（使用上次位置 / 重试 / 完成）在前台启动对应服务。
- 开门失败通知的「重试」在缺少蓝牙权限时重新发起权限请求，权限被永久拒绝时引导至应用设置页。
- 桌面动态快捷方式：开门与打卡各有一个快捷方式，携带校验令牌直接进入对应流程。
- 小米超级岛（澎湃 OS 焦点通知）适配：开门进度与结果可在大岛、胶囊与下拉态展示进度与状态。
- 备份与还原：账号、门锁与外观设置可导出为口令加密的备份文件，并可还原。
- 通知图标按 Android 通知规范重做，深浅色主题下均清晰可辨。

### 变更
- 通知全程使用同一渠道：进行中、失败与结束状态都留在实况渠道。
- 打卡定位方式弹窗采用底部弹出样式，顶部圆角与视觉把手，两套界面风格表现一致。
- 打卡权限按需申请：选择「使用上次位置」不请求定位权限，仅在需要定位的方式下申请。
- 外观设置按设备实际能力显示：模糊与玻璃需要 Android 13 及以上，预测性返回需要 Android 14 及以上，低版本不显示对应设置项，设置读写层同样按版本处理。
- 安全强化：日志导出前自动脱敏敏感字段，云备份排除账号与门锁密钥，账号与门锁敏感数据改用系统级加密存储。
- 发布流程：Release 说明使用北京时间标注发布时间，并接入 Dependabot 依赖更新提醒。

### 修复
- 打卡快捷方式点击后立即请求定位权限的问题。
- 开门失败通知「重试」按钮无响应的问题。
- 通知实况短文本缺少阶段文字、只显示百分比的问题。
- Miuix 界面风格下打卡定位方式弹窗选项点击无响应的问题。
- 通知进度与实况使用不同渠道导致实况提升丢失的问题。
- 低版本设备上加载高版本专属绘制能力与应用岛组件的问题，补充版本守卫。
- 首页状态卡片在异常状态下的配色对比度问题。
- 切换界面风格或预测性返回开关后返回栈回到首页的问题。
- 从设置进入主题设置页时的启动崩溃。

### 移除
- 备份载荷中的「打卡对象」字段，备份格式版本提升至 2。

### 已知问题
- 流体云（实况通知）在成功或失败的结束状态仍会回落为普通通知。

## [0.4.5] - 2026-09-27

**Full changelog**: [v0.4.4...v0.4.5](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.4...v0.4.5)

### 添加
- 打卡位置询问改为标准弹窗：原首页内嵌的询问卡片改为操作选择弹窗（Material 用 `AlertDialog` + `SegmentedListItem`，Miuix 复用项目已有 `ActionMenuDialog`），选项澄清为「使用上次位置 / 仅本次定位 / 定位并保存为默认位置」与「取消」，选择后立即执行并关闭，页面不再被卡片占位
- 打卡定位方式设置项（`SignLocationMode`：每次询问 / 重新定位并保存 / 使用上次位置），首页打卡卡片显示对应中文文案
- 第三方依赖清单新增 DeepSeek Harness：`docs/DEPENDENCIES.md` 与开放源代码许可页数据源 `app/config/libraries/deepseek-harness.json`（MIT）
- 安全策略文档 `SECURITY.md`；GitHub Actions 新增 CodeQL 代码扫描工作流

### 更改
- Release 构建启用 R8 代码混淆与资源压缩（`isMinifyEnabled` + `isShrinkResources`），并补齐 FastBle、kotlinx-serialization、Retrofit / OkHttp、HiddenApiBypass、AboutLibraries 等 keep 规则
- 冷启动与重组开销优化：FastBle 改为首次使用蓝牙时才初始化；主题色板启动后预热；首页 / 设置 / 主题设置的 Actions 与 Lazy 列表 key 补全
- 首页开门、打卡、获取密码文案与仓库 / 定位提示统一资源化，新增 `SettingsPrefs` 统一偏好键名
- 导航源码目录 `ui/navigation3` 更名为 `ui/navigation`；屏幕圆角适配抽为 `ui/util/CornerRadiusUtil.kt`
- 首页「获取密码」与「自动获取密码」位置互换（按钮在上、开关在下）；「自动获取密码」开关不参与禁用逻辑，始终可开关
- 门锁策略：添加的第一个门锁自动成为默认门锁，之后添加的门锁需在门锁详情页手动切换默认

### 修复
- Miuix 主题「默认」强调色不跟随莫奈（呈现固定蓝）：按 KernelSU 原版把系统动态取色主色作为种子传入，并按色板风格回退色彩标准（SPEC_2025 仅对部分风格生效）
- Miuix 首页异常状态 Banner 视觉区分不足：复用 `WarningCard` 告警取色（莫奈开 `errorContainer` / `onErrorContainer`；莫奈关深色 `#310808`、浅色 `#F8E2E2`，内容色 `#F72727`），标题、摘要与警示图标同为告警红；正常状态维持主题绿，Material 侧保持 `secondaryContainer` / `errorContainer`
- 未设置默认门锁时开门、打卡、获取密码仍可用：三处入口改为仅在存在默认门锁时可用（Material 用 Material 3 禁用配色，Miuix 用组件禁用色），未就绪时点击无效，并移除与顶部 Banner 重复的「未添加门锁」提示
- Miuix 禁用行仍播放按压涟漪：改用 `BasicComponent(enabled = false)`（库内部不再挂 `clickable`），禁用时完全没有点击与涟漪反馈
- Material 开放源代码许可页上半部与列表区背景不统一：`Scaffold` 与顶栏统一为 `surfaceContainer`
- Material 主题设置页预览图误画悬浮底栏、底栏小字偏移：改为贴底三栏图标并去掉文字
- 单位 / 学校编号映射与门锁默认标签修正（`UnitCodes` 改为按编号建表，`Lock.label` 默认值清空）

### 移除
- 无引用死代码：`ui/util/DeferredContent.kt`、`ui/component/ScrollToTop.kt`、`ui/component/KeyEventBlocker.kt`
- 不再使用的字符串 `unlock_no_locks`
- 回退「主题预览图改为等比缩小的真实首页」方案（恢复手绘色块预览，仅保留底栏图标修正）

## [0.4.4] - 2026-09-18

**Full changelog**: [v0.4.3...v0.4.4](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.3...v0.4.4)

### 添加
- 预测性返回手势设置：主题设置新增总开关，以及「返回动画样式」（AOSP / Miuix / 缩放 / 经典）与「返回方向」（跟随手势 / 始终向右 / 始终向左）两项下拉设置；开关关闭即等价上游「无」档，并由返回手势拦截保证页面不跟随手指位移
- 导航层引入 miuix-nav（`top.yukonga.miuix.kmp:miuix-nav-android` 快照 `0.9.4-103b737b`），返回栈与页面过渡改由 miuix-nav 承载，不再依赖 androidx navigation3
- 原样引入 InstallerX Revived 的预测性返回过渡源码共 7 个文件（AOSP、经典、缩放、无档、档位分发、缓动、几何工具），仅调整包名与枚举绑定
- `settings.gradle.kts` 新增 GitHub Packages 仓库，CI 两个工作流补齐读包权限（`packages: read` 并注入 `GITHUB_TOKEN`），用于解析 miuix 快照依赖

### 更改
- 「快速连接」开关由首页移至设置页「开门与打卡」分组（原「取码与打卡」组随之更名），绑定仍是同一个 `quick_connect` 偏好，功能不变
- 首页卡片顺序调整为：状态卡 → 开门 → 打卡 → 获取密码 → 开门选项
- Material 主题图标统一为 InstallerX 风格（TwoTone 系列）；返回箭头与勾选/关闭标记保持 Filled、列表尾部指示箭头保持圆角样式，与上游组件写法一致
- Miuix 关于页删除列表项图标，与上游 `MiuixNavigationItemWidget`（本身不带图标参数）保持一致；其余 Miuix 页面图标不变
- 文案精简：删除与主标题含义重复的副标题 7 条（如「仅「缩放」样式生效」「自定义更多主题选项」「调整全局显示比例」「开门成功后退出应用」等），并精简打卡询问等冗长描述
- 打卡卡片不再显示 `ask` / `rel` / `lst` 内部模式值，改为显示对应中文文案

### 修复
- 启动即崩溃：`Route` 缺少 `@Serializable`，miuix-nav 保存返回栈时抛出 `Serializer for subclass 'Main' is not found in the polymorphic scope of 'Route'`
- 进入主题设置卡顿（Material 尤为明显）：每个色板格原本在主线程同步执行 material-kolor 全量色板推导，改为进程级缓存 + `produceState` 后台计算 + 种子色占位（做法对齐上游 `ColorPalatteCard`）
- 「缩放」档下「返回方向」菜单遮挡「返回动画样式」菜单：下拉菜单锚点由行尾取值文本改为整行，两个下拉并入同一张卡片并用 `visibleLen` 修正圆角分组
- Material 主题下「快速连接」列表项图标缺失：改为复用 `SegmentedColumn` + `SegmentedSwitchItem` 并补 `Icons.Rounded.Bluetooth`
- 预测性返回开关的延迟 `recreate()` 挂在组合作用域上，离开页面即被取消会出现「设置已保存但窗口未重建」：改挂 Activity 的 `lifecycleScope`
- miuix 过渡动画 spec 类型不匹配（`SpringSpec<Float>` 误用于 `IntOffset`）导致编译失败
- 锁详情页二维码相关问题

### 移除
- 自研返回动画层 `ui/animation/predictiveback/YunmeiNavTransitions.kt`
- 无任何引用的 `ui/component/material/SettingsItem.kt`
- 不再使用的 `androidx.navigation3` runtime / ui 依赖（与上游 build 文件同形态：仅注释掉引用、保留版本目录条目）

## [0.4.3] - 2026-09-12

**Full changelog**: [v0.4.2...v0.4.3](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.2...v0.4.3)

### 添加
- 日常 Debug 自动构建工作流 `.github/workflows/build-debug.yml`：push `main`（忽略 `**.md`、`docs/**`）即自动构建 Debug APK 并上传 artifact（保留 7 天）；构建失败时额外上传 `build-logs-run<N>`（含聚合核心报错的 `errors-summary.txt`、完整 Gradle 日志与 `**/build/reports/**`）
- Debug 更新渠道：构建成功自动发布 `ci-YYYYMMDD-<run_number>` Pre-release（`prerelease` + `latest=false`，不影响正式更新渠道），发布说明附与前一个 CI 构建（或最近正式版本）的 Full changelog 对比链接
- CI 构建号 `BuildConfig.BUILD_STAMP`：由 `-PbuildStamp=<run_number>` 注入，App 内 Debug 更新检查据此精确判断是否存在更新的 CI 构建
- 跨页面提示机制：新增 `UiMessage.kt`（`UiMessageBus`，`Channel` 缓冲）与 `GlobalMessageHost`，Material 复用模板 `SnackBarHost`、Miuix 使用官方 `Snackbar`，返回目标页后提示仍完整可见
- 深色模式开屏适配：新增 `values-night/themes.xml`、`values/colors.xml` 与 `Theme.YunmeiVibe.Dark` / `Theme.YunmeiVibe.Amoled`，开屏窗口底色跟随系统深色与 AMOLED 开关
- 关于页列表复用 InstallerX Revived 的 `SegmentedColumn`（新增 `ui/component/setting/SegmentedColumn.kt`）

### 更改
- 关于页版本号按构建类型区分：Debug 显示 `测试版 0.4.3 (CI #N)`（本地无构建号时显示「本地」），Release 显示 `正式版 0.4.3`
- 关于页卡片与列表样式对齐 InstallerX Revived：卡片几何与 `useBlur` 分支 1:1 复用，容器色改为 `surfaceContainerHigh`，列表项由 `SegmentedColumn` 成组
- 登录失败提示分类：新增 `YunMeiAuthException`，账号/密码错误提示「账号或密码错误，请重试」，其他异常提示「登录失败：{原始信息}」（原始信息单行化并截断）
- 登录成功类提示改为跨页面 Snackbar，并按语义取色：无门锁用警告色、已添加门锁用 `primary`
- 警告提示色统一为 `tertiaryContainer` / `onTertiaryContainer`（Material 与 Miuix 表现一致）
- CI 工作流步骤名中文化，并升级 `actions/checkout`、`actions/setup-java`、`gradle/actions/setup-gradle` 至 v6
- `README.md` 修正第三方依赖清单链接路径（`doc/` → `docs/`）
- 文档：`docs/DEVELOPMENT.md` 新增「Git 与 CI 工作流」章节，`docs/RELEASE.md` 补充双工作流职责与「release 只监听 Tag」硬性约束

### 修复
- 已保存账号点击「显示密码」显示出一串密码 MD5：不再把摘要回填密码输入框，改为占位提示「已保存，无需重复输入」并禁用「显示密码」开关，登录仍直接复用已保存凭证
- 登录成功/失败提示随登录页被销毁一闪而过：改为跨页面提示，返回主界面后仍可见
- 系统深色模式下开屏仍为全白：补齐 night 主题并显式指定 `windowBackground` / `windowSplashScreenBackground`
- 深色模式下关于页顶部信息卡与下方列表项出现重叠观感：改用 `SegmentedColumn` 成组，并恢复卡片实色容器与默认阴影（`useBlur` 分支不再被写死）

### 验证
- **已验证：已通过实地门锁测试，确认功能可用。**

## [0.4.2] - 2026-09-11

**Full changelog**: [v0.4.1...v0.4.2](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.1...v0.4.2)

### 添加
- 实装「检查更新」：设置页开关（`check_update`）接入真实逻辑，应用启动后自检一次 GitHub Releases latest（`ui/util/UpdateChecker.kt`，逻辑对齐 KernelSU-Style-UI-Kit 的 `checkNewVersion()`，含语义化版本比较与 Debug 产物跳过）；发现更高正式版本时弹窗提示并跳转下载页
- 开放源代码许可页（`Route.OpenSourceLicense`）：移植 InstallerX Revived 的 AboutLibraries 实现，Material / Miuix 双实现，列出全部第三方库及其作者、许可证与主页，支持查看许可证完整原文
- AboutLibraries 配置：`app/config/libraries/*.json` 注入 4 个非 Gradle 上游（KernelSU-Style-UI-Kit、InstallerX Revived、KernelSU、yunmei_unintelligent），`app/config/licenses/GPL-3.0-only.json` 补齐 GPL-3.0 完整许可证正文
- 门锁页「扫码添加」弹窗菜单（`ui/component/scan/ScanAddLockMenu.kt`）：相机拍照（`ACTION_IMAGE_CAPTURE` + FileProvider 临时文件）与相册选择（Photo Picker）两条取图路径
- 静态图二维码解码 `ui/util/QrDecoder.kt`：基于 ZXing core，含按需下采样以避免大图 OOM
- 通用「操作菜单」组件 `ActionMenuItem` / `ActionMenuBottomSheet`（Material）/ `ActionMenuDialog`（Miuix），供「扫码添加」与「发送日志」共用
- `LockStore.revision` 数据变更信号：`add` / `remove` / `setDefault` / `setMac` 成功后自增，供 UI 层响应式刷新
- `DuplicateLockException`：区分「同标签门锁已存在」与其他添加失败，便于精确提示
- 新增字符串：`scan_camera` / `scan_gallery` / `scan_image_unreadable` / `locks_add_incomplete` / `update_available_*` 等

### 更改
- 首页状态 Banner 改为响应式刷新：`HomeViewModel` 订阅 `LockStore.revision`（`drop(1)` 跳过初值），在门锁页添加、设为默认或删除门锁后立即生效，无轮询、无定时器
- 门锁页提示文案全面资源化：`LocksViewModel` 中写死的中文改走 `strings.xml`（`locks_added` / `locks_deleted` / `locks_default_set` / `locks_duplicate` / `locks_add_failed`），其中带门锁名的三条改为 `%1$s` 参数化，展示文案与原先一致
- 关于页精简为两项卡片组：仅保留「查看源代码」与「开放源代码许可」，「获取更新」入口移除（检查更新统一由设置页负责）
- 门锁页「扫码添加」由整页扫码改为弹窗菜单选择（相机 / 相册），去掉一个二级页面
- 「发送日志」与「扫码添加」改为共用同一套操作菜单组件，删除各自重复的弹窗实现
- 日志文件名统一为 `YunmeiVibe_log_yyyyMMdd_HHmmss.txt.gz`（`APP_NAME_EN` 常量统一前缀，gzip 内容配 `.gz` 后缀）
- `README.md`：标题加入 SVG LOGO、修正「相关文档」链接与排序、致谢改写并新增第三方库清单入口、声明改为可折叠 `<details>`、末尾新增 Star 呼吁
- `assets/yunmei-static-*.svg`：画布缩放对齐（`translate(-54.43 -52.41) scale(0.29877)`），仅调整 `<g transform>`，路径数据与色值不变

### 修复
- 门锁页添加 / 设为默认后首页 Banner 不实时刷新：改为订阅 `LockStore.revision` 响应式刷新，切回首页即为最新状态
- 开放源代码许可页 GPL-3.0 许可证正文为空（content 长度 0）：按 AboutLibraries 配置约定补写 `licenses/GPL-3.0-only.json`（含 `name` 与 hash 键），正文恢复为 GPL-3.0 完整原文
- 日志文件后缀与内容不符：gzip 压缩内容统一命名 `.txt.gz`
- 「同标签门锁已存在」原本以异常消息形式携带中文文案上抛，改为专用异常类型 + 字符串资源，提示文案可国际化

### 移除
- 旧扫码页 `ui/screen/scan/ScanScreen.kt` 及 `Route.Scan` 导航键、`MainActivity` 的 `entry<Route.Scan>` 入口、`SCAN_RESULT_KEY` 结果回传链路与 `LocksScreen` 中的结果观察者
- `zxing-android-embedded` 依赖，以及清单中 `com.journeyapps.barcodescanner.CaptureActivity` 声明（新扫码流程只需 ZXing core）
- 无用资源与代码：`ui/screen/about/AboutUtils.kt`、`res/drawable/ic_logo.xml`、`res/values/colors.xml`、旧扫码字符串 `scan_title` / `scan_hint` / `scan_cancelled`
- 26 条无落点的遗留字符串：旧设置项、旧登录提示、旧更新提示共 24 条（均已被新键取代），以及 `locks_detail`、`about_source_link` 两条已无对应入口的旧文案

## [0.4.1] - 2026-09-08

**Full changelog**: [v0.4.0...v0.4.1](https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.0...v0.4.1)

### 添加
- 静态回退版 SVG 图标：`assets/yunmei-static-background.svg`（浅色背景 + 深色线条 LOGO）与 `assets/yunmei-static-transparent.svg`（透明背景，仅核心 LOGO）；色值取自静态回退图标资源，背景 `#D4E3FF`、线条 `#004784`
- 首页状态卡 `StatusTag` 组件：从 KernelSU 原样移植（Material / Miuix 双实现）
- `docs/DEVELOPMENT.md`：技术栈、软件运行要求、构建说明、项目结构、兼容性等开发文档（由 README 移入）

### 更改
- **包名变更：`com.yunmei.client` → `com.yunmei.vibe`**（`applicationId`、`namespace`、全部源码 `package`/`import` 及源码目录已同步更新，旧包名零残留）
- 项目更名：应用显示名改为「云莓氛围」，工程名 / 目录名改为 `YunmeiVibe`（`rootProject.name`、主题名 `Theme.YunmeiVibe`、产物命名 `YunmeiVibe-v*.apk` 同步更新）
- 关于页整体底色修复：Material 关于页 `Scaffold` 移除混入的 InstallerX `surfaceContainer` 背景，恢复 KernelSU Kit 全局主题色
- 首页状态 Banner 重做：Material / Miuix 均直接复用 KernelSU 原版 `StatusCard` 实现；绿色 = 已设默认门锁，红色 = 未设默认 / 无门锁（两者仅文字不同）
- `README.md` 大幅改版：新增徽章、致谢、隐私处理、声明等章节，开发相关内容移至 `docs/DEVELOPMENT.md`
- `LICENSE.txt` 修正为 GNU GPL v3 完全原文，便于 GitHub 正确识别许可证

### 修复
- Material 关于页状态卡与 InstallerX 原版不一致：半透明容器下仍保留默认阴影，改为 blur 分支的全 0 阴影（`defaultElevation` 等五档均 0）

## [0.4.0] - 2026-09-06

**Full changelog**: [v0.3.9...v0.4.0](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.9...v0.4.0)

### 添加
- 发布规范文档 `docs/RELEASE.md`：版本号、签名、构建变体、产物命名、更新日志、CI 发布与许可证说明
- GitHub Actions 自动发布工作流 `.github/workflows/release.yml`：推送 `v*` 标签自动构建 Debug / Release 两个 APK，生成 SHA256 校验和并发布，发布说明取自 CHANGELOG
- `CHANGELOG.md`：采用 Keep a Changelog 格式，回填 0.1.0–0.3.9 变更历史
- `LICENSE`：GPL-3.0（受上游 KernelSU-Style-UI-Kit / InstallerX 的 GPL-3.0 约束）
- Release 签名支持：`app/build.gradle.kts` 支持从 `keystore.properties` 或环境变量读取签名

### 更改
- 重写 `README.md`：补齐技术栈、软件运行要求（minSdk 26 / targetSdk 37）、功能分配与项目结构
- `HomeViewModel` 提示文案资源化：硬编码中文移入 `strings.xml`（新增 5 个 `unlock_*` 键）

### 移除
- 删除本地构建日志与依赖树目录 `log/`、`txt/`（可再生，不入库）

### 安全
- `.gitignore` 补充忽略 `log/`、`txt/`、`keystore.properties`、`*.jks`、`*.keystore`
- 发布前安全复查：确认源码不含账号、密码、令牌、门锁凭据等敏感信息

## [0.3.9]

**Full changelog**: [v0.3.8...v0.3.9](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.8...v0.3.9)

### 添加
- 关于页：Material 主题下 Logo 跟随 Monet 动态取色（使用 `ic_launcher_monochrome` + `primary` tint）
- AboutStatusCard：基于 InstallerX Revived 的状态卡片组件（含动态渐变背景）

### 更改
- Material 关于页完全重写为 InstallerX Revived 实现：
  - 卡片背景使用 `primaryContainer.copy(alpha = 0.15f)` 更淡颜色 + `AnimatedFluidBackground` 动态渐变
  - 卡片边缘阴影使用 `elevatedCardElevation()` 默认档
  - 排版：应用名 `titleMedium`（16sp/24sp/Medium），版本号 `bodyMedium`（14sp/20sp/Normal）
- 桌面图标前景与 monochrome 层再次缩小至上一版的 75%（scale 0.13621，主体约 46.5×42.3dp，位于 66dp 安全区内）
- 版本号表述统一为 `通道 版本名 (版本号)` 格式（如"测试版 0.3.9 (22)"）

### 移除
- Material 关于页的 PackageManager 位图加载代码
- 未使用的 `AppLogo.kt` 与两个占位 drawable

---

## [0.3.8]

**Full changelog**: [v0.3.7...v0.3.8](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.7...v0.3.8)

### 添加
- `AnimatedFluidBackground`：InstallerX Revived 动态渐变背景组件（原样移植）
- `AboutStatusCard`：InstallerX 状态卡片初始实现
- 新增 `about_channel` / `about_version_info_format` 字符串

### 更改
- Material 关于页重构：ElevatedCard + 动态渐变 + tonal elevation 阴影
- Miuix 关于页保持无卡片、monochrome 蒙版融合全局彩虹背景
- 桌面图标前景与 monochrome 层调整为 `scale 0.18161`（进入 66dp 安全区）

---

## [0.3.7]

**Full changelog**: [v0.3.6...v0.3.7](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.6...v0.3.7)

### 更改
- 桌面图标复查：确认 `mipmap-anydpi-v26/ic_launcher.xml` 中前景层严格位于 66dp 安全区内
- Miuix 关于页：无外框无卡片，`ic_launcher_monochrome` + `textureBlur` 蒙版融合全局彩虹背景
- Material 关于页：改用卡片 + `AppLogo` 组件居中展示
- 两主题关于页视觉完全区分

---

## [0.3.6]

**Full changelog**: [v0.3.5...v0.3.6](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.5...v0.3.6)

### 添加
- 应用内图标动态取色逻辑：
  - Material 与 Miuix（莫奈开）：使用系统动态取色
  - Miuix（莫奈关）：回退静态色板（#D4E3FF 底 / #004784 线条）
- `AppLogo` 组件：桌面图标同源的可染色矢量图层

### 更改
- 关于页 Logo 替换为 `AppLogo` 组件，随主题与莫奈开关变化
- 桌面图标安全区修正：前景 Logo 严格限制在 66dp 安全区内（scale 0.18161）
- 前景/背景/monochrome 三层统一为 VectorDrawable XML，无位图

---

## [0.3.5]

**Full changelog**: [v0.3.4...v0.3.5](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.4...v0.3.5)

### 添加
- 自适应桌面图标（AdaptiveIconDrawable）完整实现：
  - `foreground`：云莓 Logo 路径（#004784 线条）
  - `background`：静态浅色阶背景（#D4E3FF）
  - `monochrome`：纯白图层（支持 Android 13+ 动态取色）
- 基于 lawnicons 源码的 MaterialColorUtilities 色阶算法：
  - 种子色 #5690DA → Tone 90（背景 #D4E3FF）/ Tone 30（线条 #004784）

---

## [0.3.4]

**Full changelog**: [v0.3.3...v0.3.4](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.3...v0.3.4)

### 更改
- 首页状态 Banner UI 精简：
  - 绿色：主标题"默认门锁已就绪"，副标题显示单位名称，右侧显示门锁号
  - 红色未默认：主标题"未设置默认门锁"，右侧"去设置"
  - 红色无门锁：主标题"未添加门锁"，右侧"去添加"
- 删除旧版门锁信息卡（LockCard）及关联字符串

### 移除
- 旧版首页锁信息卡片（带锁图标、"默认·门锁号"、"未添加门锁"等旧内容）

---

## [0.3.3]

**Full changelog**: [v0.3.2...v0.3.3](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.2...v0.3.3)

### 添加
- 首页状态 Banner：基于模板 PermissionCard/PermissionCardMiuix 结构移植
- 三态逻辑：
  - 绿色（已设默认）：标题"默认门锁已就绪"，点击进详情
  - 红色（未设默认）：标题"未设置默认门锁"，点击跳门锁管理
  - 红色（无门锁）：标题"尚未添加门锁"，点击跳门锁管理
- `HomeUiState.defaultLock`：仅在门锁管理显式设置时非空（不再用首把锁兜底）

### 更改
- 设为默认逻辑修正：只有门锁管理中明确设置默认门锁，Banner 才显示绿色

---

## [0.3.2]

**Full changelog**: [v0.3.1...v0.3.2](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.1...v0.3.2)

### 更改
- "隐藏辅助按钮"拆分为两个独立子项：
  - 隐藏打卡按钮（LocationOff 图标）
  - 隐藏密码按钮（KeyOff 图标）
- 两开关独立读写 `hideSign` / `hideCode` 偏好

---

## [0.3.1]

**Full changelog**: [v0.3.0...v0.3.1](https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.0...v0.3.1)

### 更改
- 版本号递增规范：versionCode 14 / versionName 0.3.1（同时递增）

### 修复
- 版本号不同步导致系统无法识别更新、覆盖安装异常的问题

---

## [0.3.0]

**Full changelog**: [v0.2.4...v0.3.0](https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.4...v0.3.0)

### 添加
- 关于页：复用 KernelSU-Style-UI-Kit 完整 UI（动态渐变背景、Logo、版本号、卡片列表）
- `Route.About` 导航路由
- `BgEffectBackground` 与 effect 包七个文件（RuntimeShader 动态渐变，API 35+ 启用，低版本降级）

### 更改
- 关于页入口从"打开 URL"改为 `navigator.push(Route.About)`
- 设置页"关于"列表项删除副标题"打开云莓智能官网"

### 移除
- 无用频道入口（仅保留"查看源代码"）

---

## [0.2.4]

**Full changelog**: [v0.2.3...v0.2.4](https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.3...v0.2.4)

### 添加
- Miuix 设置分栏标题：复用 InstallerX Revived 的 `SmallTitle` 官方组件（14sp Bold + `onBackgroundVariant`）

### 更改
- 功能可见性修正：
  - 悬浮底栏 / 液态玻璃 / 模糊 → 仅 Miuix 模式显示（符合模板实际逻辑）
  - AMOLED → 仅 Material 模式显示
- 设置页分组标题统一：6 组全加标题（通用 / 账号 / 个性化 / 开门行为 / 界面显示 / 其他）

### 移除
- "尝试上报开门结果"功能（后端无实际接口，死代码）
- 所有"（Material 风格生效）"类限定提示语

---

## [0.2.3]

**Full changelog**: [v0.2.2...v0.2.3](https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.2...v0.2.3)

### 修复
- 冷启动底栏切换卡顿：将 ViewModel 存储读取移入 `Dispatchers.IO`
- Miuix 莫奈开关偶发自动返回上一级：
  - `NavDisplay` 全部参数稳定化（`onBack`/`entryDecorators`/`sceneStrategies`/`entryProvider` 跨重组引用稳定）
  - `ThemeController` 添加 `remember` 缓存

---

## [0.2.2]

**Full changelog**: [v0.2.1...v0.2.2](https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.1...v0.2.2)

### 更改
- AMOLED 开关：Material 模式下始终可见且可调（移除 `enabled = isDark` 限制）
- 界面风格描述："选择界面组件风格，立即生效" → "选择界面组件风格"
- 预览图底栏：2 个色块 → 4 个真实图标（首页/门锁/开门/设置），玻璃悬浮形态与液态玻璃开关联动
- 限定显示逻辑：Miuix 模式下隐藏 AMOLED / 模糊 / 悬浮底栏 / 液态玻璃；Material 模式下隐藏莫奈

---

## [0.2.1]

**Full changelog**: [v0.2.0...v0.2.1](https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.0...v0.2.1)

### 更改
- 业务功能开关从"主题设置"二级页全部移回一级设置页
- 一级设置页按功能分组：开门行为 / 界面显示 / 实验功能
- "主题设置"二级页仅保留主题/外观相关设置

---

## [0.2.0]

**Full changelog**: [v0.1.3...v0.2.0](https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.3...v0.2.0)

### 添加
- 主题设置二级页：完整 ColorPaletteScreen（模板原样移植）：
  - 手机样机预览图（实时反映主题变化）
  - 色彩风格 / 色彩标准下拉（TonalSpot/Vibrant/Expressive/Rainbow/... / SPEC_2021/SPEC_2025）
  - 界面缩放滑动条（80%–110%）
  - 预测性返回手势（API 34+）
  - 莫奈取色 / AMOLED 纯黑独立开关
- 模糊 / 悬浮底栏 / 液态玻璃开关迁入主题设置二级页
- 深色模式横排图标选择栏（跟随系统 / 浅色 / 深色）

### 更改
- 主设置页精简为 6 项：检查更新 / 登录切换账号 / 界面风格 / 主题设置 / 发送日志 / 关于
- 深色模式重构：下拉菜单 → 横排图标选择栏（Material `ToggleButton` / Miuix `TabRow`）

---

## [0.1.3]

**Full changelog**: [v0.1.2...v0.1.3](https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.2...v0.1.3)

### 添加
- 游客模式：启动直接进主界面，无门锁不阻塞
- 登录页新增"先看看，暂不登录"入口
- 空状态 UI：首页/门锁页/开门页均显示中性空状态提示，不阻塞导航
- 多学校/多门锁选择列表底部新增"暂不添加，先进入主界面"项

### 更改
- 登录页返回键：使用 `replaceAll([Route.Main])` 强清栈直回主界面
- 登录成功：后台返回空列表也放行，不再报"不存在任何门锁"

### 修复
- 返回键卡死：`NavDisplay` 全局返回兜底，栈只剩登录页时强清回主界面

---

## [0.1.2]

**Full changelog**: [v0.1.1...v0.1.2](https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.1...v0.1.2)

### 修复
- `ClassNotFoundException: MainActivity`：清单中 `.MainActivity` → `.ui.MainActivity`
- 恢复 `MissingClass` lint 检查

---

## [0.1.1]

**Full changelog**: [v0.1.0...v0.1.1](https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.0...v0.1.1)

### 修复
- Compose BOM `2026.05.01` 预发布版本导致白屏闪退：升级至 `2026.08.00`（全栈稳定版 1.12.0）
- `material3` 1.4.0 → 1.5.0-alpha26
- `miuix` 0.9.2 → 0.9.3
- 新增崩溃捕获器：堆栈写入 `crash-latest.txt`

---

## [0.1.0]

**Full changelog**: 首个版本，无对比基线（[v0.1.0](https://github.com/JustJoy122/yunmei_vibe/releases/tag/v0.1.0)）

### 添加
- 基于 KernelSU-Style-UI-Kit 的全新 UI 框架（Material 3 Expressive / Miuix 双主题）
- 四页架构：首页 / 门锁 / 开门 / 设置
- 模板组件复用：`SegmentedList` 全家桶、`ExpressiveSwitch`、`TonalCard`、`FloatingBottomBar`、`SnackBarHost` 等
- 后端 1:1 移植自 `yunmei_unintelligent-master`：
  - 登录 / 学校列表 / 门锁列表 / 打卡 / 密码获取 5 个接口
  - `0xD0` 开门帧（密码逆序 + `ID01` 尾标）
  - `0xAA/0xAB` 电量解析
  - `|`+Base64 分享协议（兼容多种格式）
  - FastBle 蓝牙库（本地 AAR 依赖）
- 门锁列表管理（设默认 / 删除 / 扫码添加 / 手动导入）
- ZXing 二维码扫码（内嵌取景器）
- `yunmei_secure` 加密存储（EncryptedSharedPreferences）
- 设置页：快速连接 / 自动开门 / 自动退出 / 自动取码 / 隐藏按钮 / 强制竖屏 / 打卡定位方式
- 关于页（初始版本）

### 修复
- `SecureStore.kt`：`inline` 函数访问私有成员编译错误
- `Lock.kt`：可空类型安全调用
- 门锁列表解析：兼容裸数组 / `data` / `list` / `result` 包装格式
- FastBle JCenter 依赖 404：改为本地 AAR 文件依赖
- Miuix 官方依赖不可用：改为 Material3 + MIUI 风格 token 近似

<!--
版本对比链接定义（Keep a Changelog 惯例）。
注意：标签需与标题中的 [x.y.z] 完全一致，Markdown 渲染时版本号才可点击。
-->
[Unreleased]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.5.1...HEAD
[0.5.1]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.5.0...v0.5.1

[0.5.0]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.9...v0.5.0
[0.4.9]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.8...v0.4.9
[0.4.8]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.7...v0.4.8
[0.4.7]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.6...v0.4.7
[0.4.6]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.5...v0.4.6
[0.4.5]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.4...v0.4.5
[0.4.4]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.3...v0.4.4
[0.4.3]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.2...v0.4.3
[0.4.2]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.1...v0.4.2
[0.4.1]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.9...v0.4.0
[0.3.9]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.8...v0.3.9
[0.3.8]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.7...v0.3.8
[0.3.7]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.6...v0.3.7
[0.3.6]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.5...v0.3.6
[0.3.5]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.4...v0.3.5
[0.3.4]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.3...v0.3.4
[0.3.3]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.4...v0.3.0
[0.2.4]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.3...v0.2.4
[0.2.3]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.2...v0.2.3
[0.2.2]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.1...v0.2.2
[0.2.1]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.3...v0.2.0
[0.1.3]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/JustJoy122/yunmei_vibe/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/JustJoy122/yunmei_vibe/releases/tag/v0.1.0
