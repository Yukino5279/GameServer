# Monster 模块开发文档

## 1. 模块定位

`Monster` 是怪物模板配置，不是一次 PVE 战斗中的怪物实例。模板保存怪物的固定数值、奖励和启用状态，可被多个副本或战斗重复使用。

当前模块包括：

- `entity.Monster`：怪物模板的 JPA 实体。
- `repository.MonsterRepository`：怪物模板查询。
- `service.monster.MonsterService`：只返回启用中的怪物，并处理不存在/禁用错误。
- `controller.MonsterController`：受 JWT 保护的只读查询接口。
- `pojo.DTO.monster.response.MonsterResponse`：对外返回的怪物数据。

## 2. 数据库初始化

新数据库依次执行 [create_skills.sql](sql/create_skills.sql)、[create_monsters.sql](sql/create_monsters.sql) 和 [create_monster_skills.sql](sql/create_monster_skills.sql)。怪物可用技能由 `monster_skills` 管理，而不是写死在怪物模板中。

表字段说明：

| 字段 | 说明 |
| --- | --- |
| `monster_id` | 怪物模板主键。 |
| `monster_code` | 唯一程序标识，例如 `FOREST_SLIME`。 |
| `monster_name` | 显示名称。 |
| `level` | 模板等级。 |
| `max_hp` | 每次生成怪物时使用的初始 HP。 |
| `attack` / `defense` | 战斗基础属性。 |
| `monster_skills` | 怪物与可用技能的关联；每条记录包含权重和启用状态。 |
| `experience_reward` / `gold_reward` | 击杀奖励基础值。 |
| `enabled` | 是否可被查询、生成和参与战斗。 |

## 3. Postman 接口测试

所有接口需要登录后获得的 Bearer Token：

```text
Authorization: Bearer <access-token>
```

### 查询全部启用怪物

```text
GET /api/monsters
```

响应示例：

```json
[
  {
    "monsterId": 1,
    "monsterCode": "FOREST_SLIME",
    "monsterName": "森林史莱姆",
    "level": 1,
    "maxHp": 50,
    "attack": 8,
    "defense": 2,
    "experienceReward": 10,
    "goldReward": 5
  }
]
```

### 查询单个启用怪物

```text
GET /api/monsters/1
```

`monsterId` 小于等于 `0` 会返回参数校验错误；怪物不存在或已禁用会返回业务错误。

## 4. 与 PVE 的接入方式

开始 PVE 时，根据 `monsterId` 查询模板，再创建本次战斗所需的属性快照：

```java
Monster monster = monsterService.getEnabledMonsterEntity(monsterId);
Combatant target = new Combatant(
        "monster-instance-" + battleId,
        monster.getMaxHp(),
        monster.getAttack(),
        monster.getDefense()
);
```

之后将每次攻击的 `BattleResponse.targetCurrentHp()` 保存到 PVE 战斗实例，而不是修改 `monsters.max_hp`。模板数值保持不变，避免一名玩家的战斗影响其他玩家。

## 5. 后续 PVE 需要新增的内容

1. `PveBattle` 或 `MonsterInstance` 实体：保存 `battleId`、怪物模板 ID、当前 HP、状态与创建时间。
2. `PveBattleService`：读取当前玩家猎人属性和怪物实例，调用 `BattleService`，并在事务中保存 HP。
3. 怪物反击、掉落、经验与战斗结束结算。
4. 乐观锁或悲观锁：避免同一战斗实例被并发请求重复扣血。

怪物模板目前通过 SQL 管理，未提供创建/修改接口；项目尚无管理员角色体系，直接开放写接口会让普通登录玩家修改数值。管理员权限完成后再增加怪物管理 API。
