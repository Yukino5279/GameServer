# GameServer 文档总览

## 推荐阅读顺序

1. [项目根 README](../../README.md)：项目目标、整体架构、完整业务流程、启动方式。
2. [2026-08-11 更新记录](update-2026-08-11.md)：今天完成的代码、SQL、测试和重构内容。
3. [模块开发手册](module-reference.md)：每个模块的职责、关键类、调用关系和边界。
4. [技能系统指南](skill-ownership-and-ai-guide.md)：六表技能模型、enabled 规则和数据迁移。
5. [PVE 开发指南](pve-battle-development-guide.md)：接口、战斗编排和响应。

## 文档列表

| 文档 | 内容 |
| --- | --- |
| [update-2026-08-11.md](update-2026-08-11.md) | 今日更新、重构、验证结果和提交说明 |
| [module-reference.md](module-reference.md) | Authentication、Hunter、Skill、Equipment、Monster、Battle、PVE、Frontend 模块总览 |
| [skill-ownership-and-ai-guide.md](skill-ownership-and-ai-guide.md) | 技能来源、解锁、装备招式、怪物技能池、SQL 迁移 |
| [battle-engine-guide.md](battle-engine-guide.md) | Battle Engine 分层、公式和调用方式 |
| [monster-development-guide.md](monster-development-guide.md) | 怪物模板、接口与技能池 |
| [pve-battle-development-guide.md](pve-battle-development-guide.md) | PVE API 与回合流程 |
| [redis-pve-battle-guide.md](redis-pve-battle-guide.md) | Redis Session、Result、Event 与 TTL |
| [frontend-demo-guide.md](frontend-demo-guide.md) | Demo 前端启动与操作流程 |

## SQL

SQL 位于 `backend/docs/sql`：

- `create_skills.sql`
- `create_hunter_skills.sql`
- `create_equipment_moves.sql`
- `create_monsters.sql`
- `create_monster_skills.sql`
- `migrate_skill_system_v2.sql`

已有数据库执行迁移前必须先备份。迁移完成后不要立即删除 `_legacy` 表，应先核对记录数量和业务接口。
