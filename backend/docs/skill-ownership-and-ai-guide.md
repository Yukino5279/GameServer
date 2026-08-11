# 技能系统开发与迁移指南

## 1. 最终数据模型

技能来源不再写入 `skills`。同一个公共技能定义可以同时被猎人目录、装备招式和怪物技能池引用。

| 表 | 职责 |
| --- | --- |
| `skills` | 公共技能数据与全局开关。 |
| `hunter_skills` | 猎人自身技能目录，不包含 `hunter_id`。 |
| `hunter_unlocked_skills` | 某个猎人已解锁的自身技能。 |
| `equipment_moves` | 装备提供的逻辑输入、技能与连招节点。 |
| `hunter_unlocked_equipment_moves` | 某个猎人已解锁的装备招式。 |
| `monster_skills` | 怪物技能池与 AI 权重。 |

继续保留：

- `equipments`：装备定义与全局启用状态。
- `hunter_equipments`：猎人持有的装备以及当前 `equipped` 状态。

移动、跳跃等基础操作由角色控制系统处理，不写入 `skills`。

## 2. enabled 与解锁的职责

- `skills.enabled`：全局禁用技能，所有来源立即不可用。
- `hunter_skills.enabled`：只禁止该技能作为猎人自身技能使用。
- `equipment_moves.enabled`：只禁止某件装备的特定招式。
- `monster_skills.enabled`：只从某个怪物的技能池移除该技能。
- `equipments.enabled`：整件装备不参与当前有效装备计算。
- `hunter_equipments.equipped`：当前是否装备。

`enabled` 不表示玩家是否解锁。解锁状态只由以下记录是否存在表示：

- `hunter_unlocked_skills`
- `hunter_unlocked_equipment_moves`

临时禁用技能不会删除解锁记录，重新启用后无需玩家再次解锁。

## 3. 服务端验证流程

### 猎人自身技能

```text
skills.enabled = true
AND hunter_skills.enabled = true
AND (
  hunter_skills.unlock_required = false
  OR hunter_unlocked_skills 存在对应记录
)
```

PVE 请求提交公共 `skillId`。`HunterSkillService` 必须先找到对应的启用目录记录，不能仅凭 `skills` 中存在该 ID 就允许使用。

### 装备招式

```text
skills.enabled = true
AND equipment_moves.enabled = true
AND equipment_moves.equipment_id 属于当前有效装备
AND (
  equipment_moves.unlock_required = false
  OR hunter_unlocked_equipment_moves 存在对应记录
)
```

客户端提交 `equipmentMoveId`，不提交可信的 `equipmentId`。`HunterEquipmentProvider` 当前从 `hunter_equipments.equipped = true` 读取全部装备，并过滤 `equipments.enabled = true`。以后可以把 Provider 改为读取战斗房间的 Redis 装备快照，而无需修改招式校验服务。

`previous_move_id` 必须与当前招式属于同一装备。当前仅验证配置结构；连招时序和 `input_window_ms` 要等战斗房间记录前一动作与时间后才能执行。

### 怪物技能

```text
skills.enabled = true
AND monster_skills.enabled = true
AND 技能属于当前 monster_id 的技能池
```

`MonsterSkillService` 先过滤全局禁用技能，`MonsterAiService` 再按剩余记录的 `weight` 随机选择。

## 4. 输入指令

`equipment_moves.input_command` 只保存逻辑输入，例如：

- `LIGHT_ATTACK`
- `HEAVY_ATTACK`
- `SPECIAL_ATTACK`
- `BLOCK`

键盘、鼠标、Xbox 或 PlayStation 的物理按键映射由客户端负责，不保存 `F`、鼠标右键、`LT+B`、`L2+○` 等平台输入。

## 5. 查询与战斗接口

```http
GET /api/hunter-skills?slotId=1
```

返回值分别包含 `hunterSkills` 和当前装备对应的 `equipmentMoves`。锁定项目会返回 `available=false`，全局禁用或局部禁用的项目不会进入可用列表。

猎人自身技能攻击：

```json
{ "skillId": 1 }
```

装备招式攻击：

```json
{ "equipmentMoveId": 10 }
```

两个字段必须且只能提交一个。即使客户端伪造 `equipmentMoveId`，服务端也会重新查询当前装备并按招式 ID 检查解锁记录。

## 6. 新数据库初始化

相关脚本按依赖顺序执行：

```text
create_skills.sql
create_hunter_skills.sql
create_equipment_moves.sql
create_monsters.sql
create_monster_skills.sql
```

## 7. 已有数据库迁移

备份数据库后执行：

```text
migrate_skill_system_v2.sql
```

脚本会：

1. 将旧 `hunter_skills` 重命名为 `hunter_skills_legacy`。
2. 创建新的猎人技能目录与解锁表。
3. 根据旧 `hunter_access_type` 建立目录，并将旧猎人技能记录迁移为解锁记录。
4. 将 `equipment_skills` 重命名并迁移为逻辑 `equipment_moves`。
5. 比较迁移前后猎人解锁数和装备招式数，数量不足时主动失败。
6. 验证完成后删除 `skills.usable_by` 与 `skills.hunter_access_type`。

脚本不会自动删除两张 `_legacy` 备份表。应先人工核对生产数据，再单独安排清理。

## 8. 尚未实现

- 战斗房间中的装备快照、换装限制与动作时序。
- 客户端物理按键到逻辑指令的映射。
- 耐力消耗、冷却和连招时间窗口的运行时校验。
- 技能与装备招式的管理、解锁发放接口。
