# yunmei_vibe UI 重构路线图

> 目标：把 yunmei 从「每页面 × 每风格一个文件」的 2 引擎架构，重构为 **Token + 契约注入** 的 5 引擎架构（Material / Miuix / COUI / Mochi / Oxygen），且各引擎为完整真实体验。  
> 基线（实测）：13 组双实现约 8161 行、36 处分派点、114 个 Miuix import、切主题会 `recreate()`。  
> 约束：业务逻辑与 UI 已分离干净（每页独立 ViewModel + UiState），**全程不动数据层 / BLE / 网络**。  
> 原则：**每阶段独立可验收、随时可停**，停在任何阶段都是能编译能发布的版本。

---

## 第一部分 · 概括路线图

```
阶段 0  基线与决策      1~2 人周   建测试基线、定选库、开分支
   ↓
阶段 1  立骨架          2~3 人周   Token + 契约 + 注入层（不碰页面）
   ↓
阶段 2  收编两引擎      3~4 人周   2 个实现对象 + 1 个样板页双轨验证
   ↓
阶段 3  逐页收敛        5~8 人周   13 组双实现 → 一套（主体工作量）
   ↓
阶段 4  加新引擎        3~6 人周   COUI/Mochi/Oxygen，每引擎 1~2 人周
   ↓
阶段 5  收尾加固        2~3 人周   清残留、测试矩阵、体积实测、文档
                       ─────────
                       合计 15~25 人周
```

| 阶段 | 一句话目标        | 核心产出                  | 验收门槛           |
| -- | ------------ | --------------------- | -------------- |
| 0  | 让"改坏了能立刻发现"  | golden test 基线 + 选库结论 | 2 引擎全页面截图可一键回归 |
| 1  | 搭好抽象，不影响现有功能 | 可编译的设计系统骨架            | 零页面改动、CI 全绿    |
| 2  | 证明契约能驱动真控件   | 2 个实现对象 + 1 个样板页      | 样板页与旧版逐像素一致    |
| 3  | 消灭双实现        | 页面层零主题判断              | 36 处分派点归零      |
| 4  | 达到 5 引擎      | 5 个实现对象               | 5 引擎全页面跑通      |
| 5  | 可交付          | 干净代码 + 文档 + 体积数据      | CI 全绿、体积坐实     |

---

## 第二部分 · 具体路线图

### 阶段 0：基线与决策（1~2 人周）

**为什么先做这个**：重构最大的风险是"改了 UI 但没人知道哪里坏了"。先把现状冻结成可回归的基线，后面每一步才有底气。

**操作步骤**

1. **开重构分支**：`git checkout -b refactor/design-system`，主分支保持可发布。
2. **建 golden test 基线**：
   - 用 Compose `captureToImage()` 或截图测试，对 13 个页面在 **Miuix / Material × 深浅色** 共 4 种组合下截图归档。
   - 存到 `app/src/test/.../golden/`，建立"一键回归"任务。
   - 重点页面优先：Home、Locks、VisualAndTheme（行数最大的三个）。
3. **锁定重构边界**（写进 `AGENTS.md` 或 `docs/refactor.md`）：
   - 允许改：`ui/screen/*`、`ui/component/*`、`ui/theme/*`、`ui/UiMode.kt`
   - 禁止改：ViewModel、UiState、BLE、网络、数据层、导航数据结构
4. **COUI 库选型决策**：按主报告 13.9 节决策矩阵，由团队对"还原度/体积/迁移成本/许可证"排序后拍板，结论写进文档。**这个决策会直接影响阶段 4**，但不必现在引入依赖。
5. **CI 加体积监控**：构建脚本记录 `classes.dex` / `res` / `lib` 大小，每阶段对比（对应主报告 9.5 节的精确测量）。
6. **列控件清单**：grep 出 13 个页面用到的所有 UI 控件，按使用频率排序——这是阶段 1 设计契约的输入。

**产出物**：测试基线、边界文档、选库结论、控件清单、CI 体积基线。  
**验收**：能一条命令跑出当前 2 引擎 × 深浅色的全页面截图并存档。  
**风险**：截图测试对动画/时间敏感，需冻结时间源或关闭动画后再截图。

---

### 阶段 1：立骨架（2~3 人周，不碰页面）

**目标**：先把抽象层建好，让现有代码完全不受影响地继续跑。

**操作步骤**

1. 新建目录 `app/src/main/java/com/yunmei/vibe/ui/designsystem/`，其下建：
   - `token/` — 语义 token 模型
   - `contract/` — 契约接口
   - `injection/` — CompositionLocal 注入
2. **定义 `ThemeTokens`**（对照主报告 6.2 节）：
   ```kotlin
   data class ThemeTokens(
       val color: ColorTokens,        // 语义色：primary / onSurface / outline … 非具体引擎色
       val typography: TypographyTokens,
       val shape: ShapeTokens,
       val motion: MotionTokens,
       val icons: IconSemantics       // 图标语义映射："返回/搜索/我的/删除" → 各引擎图形
   )
   ```
   关键：`ColorTokens` 用**语义命名**，不要出现 `MiuixColors` / `CouiColorScheme` 这类具体引擎类型。
3. **定义 `ThemeComponents` 契约接口**：
   - 第一阶段只放阶段 0 清单里**高频通用**的控件：`Scaffold` / `TopBar` / `Button` / `Text` / `Card` / `Dialog` / `Icon` / `NavigationBar` / `SettingItem` / `TextField` / `ProgressIndicator`。
   - 签名**与 Material 3 组件保持一致**，页面迁移时改动最小。
   - 留一个逃生舱：`@Composable fun ProvideEngineExtras(content: @Composable () -> Unit)`，供引擎独占能力（backdrop、overscroll）使用。
4. **定义注入层**：
   ```kotlin
   val LocalComponents = staticCompositionLocalOf<ThemeComponents> { error("未注入") }
   val LocalTokens = staticCompositionLocalOf<ThemeTokens> { error("未注入") }
   ```
5. **扩展引擎枚举**：把 `UiMode`（2 值）扩展或替换为 `ComposeEngine`（5 值），但**新值先只声明不实现**；保留 `UiMode` 到 `ComposeEngine` 的映射，让旧代码继续编译。
6. **写契约的单测**：验证每个 token 类型能正确构造、注入后能被读到。

**产出物**：可编译的 `designsystem/` 骨架、契约接口、注入层。  
**验收**：`./gradlew assembleDebug` 通过；现有 13 个页面功能完全不变；golden test 全绿。  
**风险**：契约签名设计是最大难点。若某控件签名无法兼顾各引擎，先不放进契约，标记为"页内特例"，不要为了完备硬塞。

---

### 阶段 2：收编现有两引擎 + 样板验证（3~4 人周）

**目标**：证明"一套契约能同时驱动 Miuix 和 Material 的真实控件"，而不是纸上设计。

**操作步骤**

1. **写 `MaterialComponents`**：
   - 把 `ui/component/material/` 里的控件包成契约实现，内部调真实 M3 组件。
   - `tokens()` 返回基于 MaterialKolor `dynamicColorScheme` 的 M3 配色映射。
2. **写 `MiuixComponents`**：
   - 把 `ui/component/miuix/` 的控件包成契约实现，内部调 Miuix 0.9.4 真实组件（含 blur/glass/overscroll）。
   - `tokens()` 返回 `ThemeController` 驱动的 Miuix 配色映射。
   - 独占能力（backdrop registry、glass menu）通过 `ProvideEngineExtras` 注入。
3. **双轨并存**：`TemplateTheme` 保持原样，新注入层与旧分派同时存在；用一个开关（如 BuildConfig 标志）决定某页面走新契约还是旧双文件。
4. **选样板页**：从最小的组里选（推荐 `UnlockSettings`，Miuix 138 行 / Material 113 行），把两份实现合并成一套 `AppXxx` 调用。
5. **逐像素比对**：跑 golden test，确认新契约版的 Home/样板页截图与原版一致；不一致就调整 token 映射或组件签名。

**产出物**：2 个实现对象、1 个迁移样板页、可复用的"迁移操作模板"。  
**验收**：样板页在 2 引擎 × 深浅色下截图与原版逐像素一致（或差异在约定阈值内）。  
**风险**：Miuix 的玻璃/模糊需要 backdrop 采样，契约的 `Scaffold` 要能承载宿主窗口根；若发现契约签名不够用，**此时改契约成本最低**（只有 1 个样板页），所以阶段 2 要刻意多试几个复杂控件。

---

### 阶段 3：逐页面收敛（5~8 人周，主体工作量）

**目标**：把 13 组双实现全部合并成一套，消灭 36 处分派点。

**迁移顺序（先小后大，先简后繁）**：

| 批次    | 页面                     | 行数(Miuix/Material) | 说明                |
| ----- | ---------------------- | ------------------ | ----------------- |
| 第 1 批 | UnlockSettings         | 138 / 113          | 最小，验证流程           |
| 第 1 批 | CodeAndSignSettings    | 136 / 116          | 简单设置页             |
| 第 1 批 | ChangePhone            | 163 / 192          | 表单页               |
| 第 1 批 | ResetPassword          | 181 / 208          | 表单页               |
| 第 2 批 | Settings               | 260 / 234          | 中等等级              |
| 第 2 批 | Login                  | 237 / 242          | 含输入/按钮            |
| 第 2 批 | OpenSourceLicensePage  | 92 / 223           | 列表页               |
| 第 3 批 | Locks                  | 348 / 327          | 核心页               |
| 第 3 批 | About                  | 528 / 162          | 差异大（Miuix 远大于 M3） |
| 第 3 批 | ResetPassword…（略）      | —                  | 按实际补齐             |
| 第 4 批 | InteractionAndGestures | 432 / 343          | 复杂设置页             |
| 第 4 批 | SoftwareUpdate         | 423 / 476          | 含进度/弹窗            |
| 第 5 批 | Home                   | 611 / 515          | 最核心，最后动           |
| 第 5 批 | VisualAndTheme         | 738 / 723          | 最大且是主题设置页，最后动     |

> 加粗的 Home / VisualAndTheme 放最后：它们最复杂、最核心，等契约和各组件打磨成熟再迁，避免反复返工。

**每页的标准操作流程（SOP，13 次重复）**：

1. 打开 `XxxScreen.kt`，找到 `when (LocalUiMode.current)` 分派点（全项目共 36 处）。
2. 对照 `XxxMiuix.kt` + `XxxMaterial.kt`，提取**共同的业务逻辑与布局骨架**（UiState 消费、事件回调不变）。
3. 用 `LocalComponents.current.Xxx()` 替换两个实现里的具体控件调用，合成一个 `XxxContent`。
4. 把 `XxxScreen.kt` 的分派改成直接调 `XxxContent`，**删除 `when (LocalUiMode.current)`**。
5. 跑该页的 golden test（2 引擎 × 深浅色），确认无回归。
6. 确认无误后**删除 `XxxMiuix.kt` 和 `XxxMaterial.kt`**。
7. 更新进度表，CI 体积对比。

**产出物**：13 个合并后的页面、0 个双实现文件。  
**验收**：`grep -rn "when (LocalUiMode.current)"` 结果为 0；13 组 `*Miuix.kt`/`*Material.kt` 全部删除；golden test 全绿。  
**风险**：

- 删除旧文件前务必确认 golden test 覆盖该页，否则回归无感知。
- About 页两实现差异悬殊（528 vs 162），合并时以"语义等价"为准，不要强行对齐行数。
- 每完成一批做一次小发布验证，不要攒到最后。

---

### 阶段 4：加新引擎（3~~6 人周，每引擎 1~~2 人周）

**目标**：达到 5 引擎，且页面代码零改动——这是契约注入方案的核心兑现点。

**每个引擎的标准动作（以 COUI 为例）**：

1. **加依赖**：按阶段 0 的选库结论，在 `libs.versions.toml` + `app/build.gradle.kts` 加坐标（COUI-Kit 用 `com.github.itoseo:coui-material3`，或 suqi8 用 `io.github.suqi8.coui.kmp:coui-ui`；详见主报告 13 章）。
2. **写 `CouiComponents` 实现对象**：内部用真实 COUI 控件实现契约的每个方法；`ProvideEngineExtras` 挂 `ProvideCouiMenuBackdrop` 等独占机制。
3. **写 token 映射**：
   - 若用 COUI-Kit：`CouiMaterial3Style.themeDefaults` 直接读宿主 `MaterialTheme`，映射最省事。
   - 若用 suqi8：需手动把语义 token 映射到 `COUITheme(colors, textStyles)`。
4. **写图标语义映射**：在 `IconSemantics` 里补 COUI 图形（注意 ColorOS 语义可能不同，如"我的"用 `UserCircle`）。
5. **加 API 门槛处理**：COUI 玻璃/背景采样需 API 34+，在 `AppTheme` 的引擎选择处统一 `isEngineSupported()` 降级到 Material。
6. **跑 5 引擎 × 全页面 golden test**：确认新引擎所有页面可渲染、手感/配色正确。
7. **重复 2~6 写 `MochiComponents`、`OxygenComponents`**。

**产出物**：5 个引擎实现对象、各一份 token + 图标映射。  
**验收**：5 引擎下所有 13 页可切换、无崩溃、切换后无需 `recreate()`（可选优化）；页面层代码 0 改动。  
**风险**：

- **这是验证契约设计成败的时刻**：若某控件在 COUI/Mochi 里找不到对应物，说明契约签名设计不足，需回到阶段 1 调整（此时改动会波及所有实现对象，代价较大）。所以阶段 2 刻意多试复杂控件很重要。
- 每加一个引擎都要量一次 APK 体积（主报告 13.4 节：suqi8 全套 8.11MB vs COUI-Kit 2.38MB），确认在预算内。

---

### 阶段 5：收尾加固（2~3 人周）

**操作步骤**

1. **清理残留**：删除 `ui/component/material/`、`ui/component/miuix/` 里已无人引用的旧组件；用 IDE 的 "Find Usages" 逐个确认。
2. **统一设置页**：`VisualAndThemeScreen`（原 738/723 行）现在是主题设置入口，改造成配置 5 引擎 + token 开关的统一界面；按引擎显隐独占开关（参考 legado 的 `ThemeConfigScreen` 按引擎显隐做法）。
3. **补测试矩阵**：5 引擎 × 深浅色 × Monet/自定义配色 × 独占开关，建立 golden test 参数化套件（组合数大，优先覆盖高频组合）。
4. **精确体积实测**：在有 Android SDK 的环境 `./gradlew assembleRelease`，用 APK Analyzer 对比重构前后的 `classes.dex` / `res` / `lib/*.so`，坐实主报告 9.3 节的 1.5~3MB 估算。
5. **写维护文档**：`docs/design-system.md` 说明如何加新引擎、如何加新控件、契约签名规范、逃生舱使用规则、golden test 怎么跑。
6. **移除过渡开关**：删掉阶段 2 的双轨 BuildConfig 标志，契约成为唯一路径。

**产出物**：干净代码库、统一设置页、测试矩阵、体积报告、维护文档。  
**验收**：CI 全绿、无残留旧组件、文档齐备、体积在预算内。

---

## 关键成功要素（贯穿全程）

| 要素       | 做法                                        |
| -------- | ----------------------------------------- |
| **测试先行** | 每页迁移前必须有 golden test，否则禁止删旧文件             |
| **边界纪律** | 全程不动 ViewModel / UiState / BLE / 网络 / 数据层 |
| **契约克制** | 高频通用控件进契约，低频/独占控件走逃生舱或页内特例，不追求大而全         |
| **小步快跑** | 每批迁移后做一次小发布验证，不攒到最后                       |
| **随时可停** | 每个阶段结束时都是可编译可发布的版本，避免长时间不可交付状态            |
| **体积监控** | 每阶段 CI 对比 dex 增量，超预算及时预警                  |

## 与两阶段路线图的关系

本路线图是主报告第 12 章"先 when 后契约"两阶段的**细化与调整**：

- 报告阶段一（组件内 when）在此被拆成阶段 1~2，但**直接以契约为目标**，不先做散落的 `when`——因为对 yunmei 这种双文件项目，直接收编到契约与先做 `when` 工作量相近，且避免二次重构。
- 若团队担心契约设计风险过高，可退化为报告路线：阶段 1/2 先做组件内 `when`（legado 模式），阶段 3/4 再重构成契约。此时本路线图阶段 1 的契约接口改为"统一 `AppXxx` 函数 + 内部 `when`"，其余步骤不变。
