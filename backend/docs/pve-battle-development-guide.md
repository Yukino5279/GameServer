# PVE 战斗模块开发文档

## 1. 模块职责

`PveBattle` 是存储在 Redis 中的单人 PVE 战斗会话，连接猎人存档、怪物模板、技能配置和 Battle Engine。

每一局战斗创建一个 Redis 会话，并保存本局猎人与怪物的 HP、攻击、防御快照。怪物模板和猎人基础属性后续发生变化时，不会影响已经开始的战斗。

状态枚举：

- `IN_PROGRESS`：进行中。
- `HUNTER_WON`：怪物死亡。
- `HUNTER_LOST`：猎人死亡。
- `ABANDONED`：玩家主动放弃。

## 2. 数据库初始化

新数据库按以下顺序执行：

1. [create_skills.sql](sql/create_skills.sql)
2. [create_monsters.sql](sql/create_monsters.sql)
3. [create_hunter_skills.sql](sql/create_hunter_skills.sql)
4. [create_monster_skills.sql](sql/create_monster_skills.sql)
5. [alter_hunter_profiles_add_gold.sql](sql/alter_hunter_profiles_add_gold.sql)（已有数据库）

PVE 会话无需创建 `pve_battles` 表；活跃数据、结束结果和回合历史均保存在 Redis。详见 [redis-pve-battle-guide.md](redis-pve-battle-guide.md)。

`pve_battles.version` 使用 JPA `@Version` 乐观锁。两个请求同时更新同一场战斗时，后提交的请求会触发乐观锁冲突，避免 HP 被旧数据覆盖。

## 3. Postman 测试

全部接口都需要登录后的 Bearer Token：

```text
Authorization: Bearer <access-token>
Content-Type: application/json
```

### 开始战斗

```text
POST /api/pve-battles
```

```json
{
  "slotId": 1,
  "monsterId": 1
}
```

返回 `battleId`、双方当前/最大 HP 与 `IN_PROGRESS` 状态。同一猎人不能同时存在两场进行中的战斗。

### 查询战斗状态

```text
GET /api/pve-battles/{battleId}
```

只能读取当前 JWT 玩家创建的战斗。

### 发动攻击

```text
POST /api/pve-battles/{battleId}/attack
```

```json
{
  "skillId": 1
}
```

装备招式则提交：

```json
{
  "equipmentMoveId": 10
}
```

`skillId` 与 `equipmentMoveId` 必须且只能提交一个。服务端不会相信客户端提供的装备信息，而是通过 `HunterEquipmentProvider` 从 `hunter_equipments.equipped=true` 重新验证。

服务端依次执行：按猎人自身技能或装备招式来源完成校验；猎人攻击怪物；怪物未死亡时，`MonsterAiService` 从全局启用且属于当前怪物的技能池中按权重选择技能反击；然后返回双方 HP、伤害、公共技能 ID 以及可选的装备招式 ID。

### 放弃战斗

```text
POST /api/pve-battles/{battleId}/abandon
```

将战斗标记为 `ABANDONED`。已经结束或放弃的战斗不能继续攻击。

## 4. 当前范围与下一步

当前版本只管理单局战斗状态，不会把战斗中的猎人 HP 写回 `hunter_attributes`，也不会发放经验、金币或掉落。这样不会出现“猎人死亡后永久为 0 HP”但还没有复活机制的问题。

下一步建议依次增加：

1. 战斗结束结算：经验、金币、掉落。
2. 复活或治疗规则，再决定何时将 PVE 的猎人 HP 写回 `hunter_attributes`。
3. 技能耐力消耗与冷却校验。
4. `@ControllerAdvice` 中的乐观锁异常处理，向客户端返回“战斗状态已变化，请刷新”。
