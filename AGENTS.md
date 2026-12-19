# AGENTS.md

本文件只放 agent 增量规则与索引，不重复上层人设与基础规则，不复制事实源。

## 纪律
- 只做本地 commit，严禁 git push；分支、合并、tag 由上游裁决。
- 不猜 API、图标名、路径；不确定就停下报告。
- 复杂/多步任务必须使用 AgentTeam 或子代理执行：先建共享任务板、按文件分配所有权，主会话只收摘要 + git 证据；环境不支持时明说，不得静默退化为单会话硬做；未使用视为未完成。
- UI 改动必须附真机验证点清单：页面 / 操作 / 现象，浅色、深色各一次。
- CHANGELOG：按相对上一个正式版本的最终用户可见变化撰写；不照抄 git log、不写中间迭代修复；面向用户。
- 文档（docs/README）：描述当前版本状态；不写变化过程 / 中间态；需要历史时放专门的变更记录，不混入现状描述。

## 文档地图（问题 → 看哪份，按实际路径）
- 待办 / 技术债 → `docs/DEVELOPMENT.md`
- 已定 / 不采用 / 主题架构 → `docs/architecture/多主题架构技术调研报告.md`
- 发版 → `docs/RELEASE.md`
- 更新契约 → `docs/UPDATE_PROTOCOL.md`
- 依赖 → `docs/DEPENDENCIES.md`
- 变更 → `CHANGELOG.md`
- COUI 规范（如本地存在 `../ui-reference/coui/docs/`）→ `guide/upgrading.md`、`components/`、`coui17-retheme-spec.md`
