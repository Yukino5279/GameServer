# GameServer 图形化 Demo 使用指南

## 1. Demo 覆盖流程

浏览器会调用当前后端 API，跑通注册登录、猎人存档、怪物选择、技能/装备招式查询、Redis PVE 会话、回合攻击和奖励结算。

前端只提交战斗意图。倍率、属性、当前装备、解锁状态、怪物技能池与奖励都由服务端读取。

## 2. 数据库准备

新数据库按依赖顺序执行：

```text
create_skills.sql
create_monsters.sql
create_hunter_skills.sql
create_equipment_moves.sql
create_monster_skills.sql
alter_hunter_profiles_add_gold.sql
```

已有旧技能数据时，不要执行旧的类型字段脚本。备份数据库后执行 `migrate_skill_system_v2.sql`。

PVE 会话使用 Redis，不需要执行 `create_pve_battles.sql`。

## 3. 启动项目

后端：

```powershell
cd backend
.\gradlew.bat bootRun
```

前端：

```powershell
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173/`。Vite 会把 `/api/**` 代理到 `http://localhost:8080`。

## 4. 技能与装备招式查询

```http
GET /api/hunter-skills?slotId=1
Authorization: Bearer <accessToken>
```

响应示例：

```json
{
  "hunterId": 10,
  "hunterSkills": [
    {
      "hunterSkillId": 1,
      "skillId": 1,
      "skillCode": "BASIC_ATTACK",
      "skillName": "普通攻击",
      "damageMultiplier": 1.0000,
      "staminaCost": 0,
      "cooldownMs": 0,
      "unlockRequired": false,
      "unlocked": true,
      "available": true
    }
  ],
  "equipmentMoves": [
    {
      "equipmentMoveId": 1,
      "equipmentId": 1,
      "equipmentName": "铁制大剑",
      "skillId": 3,
      "skillName": "重斩",
      "inputCommand": "HEAVY_ATTACK",
      "unlockRequired": false,
      "unlocked": true,
      "available": true
    }
  ]
}
```

页面会分组显示猎人自身技能与当前装备招式；未解锁项目可见但不可选择。

## 5. PVE 攻击请求

猎人自身技能：

```json
{ "skillId": 1 }
```

装备招式：

```json
{ "equipmentMoveId": 1 }
```

不要同时提交两个字段。客户端不提交 `equipmentId`，服务端会使用 `HunterEquipmentProvider` 从数据库重新验证所有 `equipped=true` 的装备。

## 6. 常见问题

- `401/403`：检查 JWT 是否过期以及请求头。
- 怪物列表为空：检查 `monsters.enabled`。
- 猎人技能为空：检查 `skills.enabled` 和 `hunter_skills.enabled`。
- 装备招式为空：检查装备是否启用、`hunter_equipments.equipped` 和 `equipment_moves.enabled`。
- 显示“未解锁”：在相应解锁表中添加记录，不要修改 `enabled`。
- 怪物无法反击：检查 `monster_skills.enabled` 与对应 `skills.enabled`。
- Redis 错误：确认 Redis 已启动且连接配置正确。
