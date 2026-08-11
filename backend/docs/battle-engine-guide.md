# Battle Engine 与技能配置使用文档

## 模块职责

战斗模块按职责分成四层：

- `battle`：纯计算模型与 `BattleEngine`，不访问数据库。
- `pojo.DTO.battle`：调用战斗服务的 `BattleRequest` 与结果 `BattleResponse`。
- `service.battle.BattleService`：查询技能配置，调用引擎，并组装结果。
- `entity.Skill`、`repository.SkillRepository`、`service.skill.SkillService`：持久化与校验技能配置。

PVP 和 PVE 都调用 `BattleService`。各自业务服务负责从猎人或怪物数据构造 `Combatant`，并将结果中的剩余 HP 写回自己的实体。

## 技能表

执行 [create_skills.sql](sql/create_skills.sql) 创建并初始化 `skills` 表。脚本提供 `BASIC_ATTACK`、`CHARGED_ATTACK`、`HEAVY_SLASH` 和 `MONSTER_CLAW` 示例。

技能表的重要字段如下：

| 字段 | 说明 |
| --- | --- |
| `skill_id` | 技能主键；战斗请求只传递此值。 |
| `skill_code` | 唯一的程序标识，例如 `HEAVY_SLASH`。 |
| `damage_multiplier` | 伤害倍率，必须大于 `0`。 |
| `stamina_cost` | 耐力消耗；由 PVP/PVE 服务在战斗前校验和扣除。 |
| `cooldown_ms` | 冷却时长；由 PVP/PVE 服务维护冷却状态。 |
| `enabled` | 是否允许使用；禁用技能不能参与战斗。 |

`BattleService` 会通过已经完成来源校验的 `skillId` 查询 `enabled = true` 的技能。猎人目录、装备招式或怪物技能池的来源校验由上层服务完成，客户端不能直接伪造伤害倍率。

## 伤害规则

计算流程：攻击力 → 技能倍率 → 目标防御 → 伤害 → HP 变化 → 死亡状态。

```text
理论伤害 = max(1, floor(攻击力 × 技能倍率) - 目标防御力)
实际伤害 = min(理论伤害, 目标当前HP)
目标剩余HP = 目标当前HP - 实际伤害
```

例如攻击力为 `30`、技能倍率为 `1.5`、目标防御为 `12` 时，伤害为 `33`。

## 调用方式

在 PVP/PVE 服务中通过构造函数注入 `BattleService`：

```java
import com.sbeam.gameserver.service.battle.BattleService;

@Service
public class PveBattleService {
    private final BattleService battleService;

    public PveBattleService(BattleService battleService) {
        this.battleService = battleService;
    }
}
```

构造攻击方、目标和技能 ID 后调用：

```text
import com.sbeam.gameserver.battle.Combatant;
import com.sbeam.gameserver.pojo.DTO.battle.request.BattleRequest;
import com.sbeam.gameserver.pojo.DTO.battle.response.BattleResponse;

Combatant hunter = new Combatant(
        "hunter-" + hunterProfile.getHunterId(),
        hunterAttribute.getCurrentHp(),
        hunterAttribute.getAttack(),
        hunterAttribute.getDefense()
);
Combatant monster = new Combatant(
        "monster-" + monster.getInstanceId(),
        monster.getCurrentHp(),
        monster.getAttack(),
        monster.getDefense()
);

BattleResponse response = battleService.resolve(
        new BattleRequest(hunter, monster, 2L)
);

monster.setCurrentHp(response.targetCurrentHp());
if (response.targetDead()) {
    // 发放掉落、经验，并处理怪物死亡
}
```

`BattleResponse` 提供攻击方 ID、目标 ID、实际使用的技能 ID/编码、实际伤害、目标剩余 HP 与死亡状态。

## PVP 写回示例

PVP 只需将目标替换为另一位玩家的猎人，并在同一事务中保存 HP：

```java
@Transactional
public BattleResponse attackHunter(HunterAttribute attackerAttribute,
                                   HunterAttribute targetAttribute,
                                   Long skillId) {
    Combatant attacker = new Combatant(
            "hunter-" + attackerAttribute.getHunterId(),
            attackerAttribute.getCurrentHp(),
            attackerAttribute.getAttack(),
            attackerAttribute.getDefense()
    );
    Combatant target = new Combatant(
            "hunter-" + targetAttribute.getHunterId(),
            targetAttribute.getCurrentHp(),
            targetAttribute.getAttack(),
            targetAttribute.getDefense()
    );

    BattleResponse response = battleService.resolve(new BattleRequest(attacker, target, skillId));
    targetAttribute.setCurrentHp(response.targetCurrentHp());
    hunterAttributeRepository.save(targetAttribute);
    return response;
}
```

## 事务与并发

1. 把读取属性、技能校验、计算、写回 HP 与死亡结算放在同一个 `@Transactional` 方法中。
2. 同一目标可能被并发攻击时，为属性实体增加 `@Version` 乐观锁或使用悲观锁，防止扣血覆盖。
3. 在调用前确认攻击方与目标存活；`Combatant` 会拒绝当前 HP 小于等于 `0` 的单位。
4. 耐力和冷却目前由 PVP/PVE 业务层处理；后续可在技能释放服务中统一校验。
