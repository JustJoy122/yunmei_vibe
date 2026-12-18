# AGENTS.md

本文件只放 agent 增量规则与索引，不重复上层人设与基础规则，不复制事实源。

## 纪律
- 只做本地 commit，严禁 git push；分支、合并、tag 由上游裁决。
- 不猜 API、图标名、路径；不确定就停下报告。
- 长任务优先拆给子代理执行；主会话只收摘要 + git 证据。
- UI 改动必须附真机验证点清单：页面 / 操作 / 现象，浅色、深色各一次。

## 文档地图（问题 → 看哪份，按实际路径）
- 待办 / 技术债 → `docs/DEVELOPMENT.md`
- 已定 / 不采用 / 主题架构 → `docs/architecture/多主题架构技术调研报告.md`
- 发版 → `docs/RELEASE.md`
- 更新契约 → `docs/UPDATE_PROTOCOL.md`
- 依赖 → `docs/DEPENDENCIES.md`
- 变更 → `CHANGELOG.md`
- COUI 规范 → `../ui-reference/coui/docs/`（`guide/upgrading.md`、`components/`、`coui17-retheme-spec.md`）
