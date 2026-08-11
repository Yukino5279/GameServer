# Redis PVE 战斗与金币结算

## 存储设计

- `pve:battle:session:{battleId}`：活跃战斗 Hash，战斗逻辑时限为 50 分钟，Redis 保留 55 分钟以便返回超时结果。
- `pve:battle:result:{battleId}`：结束结果 Hash，保留 24 小时。
- `pve:battle:events:{battleId}`：本局回合事件 List，保留 24 小时。

`battleId` 为 UUID。活跃战斗不会写入 MySQL；怪物 HP、猎人 HP 和属性快照都在 Redis 会话中。

## 超时

每次查询、攻击或放弃时都会检查 `expiresAt`。超过 50 分钟，服务端将战斗写为结束结果并返回“任务超时，已强制取消”。

## 奖励

`hunter_profiles` 新增 `gold` 字段。猎人创建时金币和经验初始化为 `0`；怪物被击杀时，服务端将怪物模板的 `gold_reward` 与 `experience_reward` 加到该猎人的 `gold` 与 `hunter_rank_exp`。

已有数据库先执行 [alter_hunter_profiles_add_gold.sql](sql/alter_hunter_profiles_add_gold.sql)。

## Postman

开始战斗后返回的 `battleId` 是字符串：

```text
POST /api/pve-battles/{battleId}/attack
{
  "skillId": 1
}
```

使用装备招式时改为提交 `{ "equipmentMoveId": 10 }`。两个字段必须且只能出现一个；服务端根据数据库中的当前装备重新校验招式。

客户端不提交攻击、防御、HP 或伤害倍率；服务端从猎人、怪物、技能和 Redis 会话读取这些数据。
