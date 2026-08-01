# 猎人技能与怪物技能池

## 数据职责

- `skills`：技能定义，包含倍率、耐力消耗、冷却和启用状态。
- `hunter_skills`：某猎人已解锁的技能。猎人创建时自动获得 `BASIC_ATTACK`。
- `monster_skills`：怪物可用技能池。每条记录的 `weight` 决定该技能在 AI 选技中的概率。

技能定义不直接归属猎人或怪物。关联表明确限定“谁可以使用什么技能”，避免任意玩家提交任意 `skillId`。

## PVE 回合流程

```text
猎人提交 skillId
→ HunterSkillService 校验猎人拥有并启用该技能
→ BattleService 从 skills 查询倍率并结算猎人攻击
→ MonsterAiService 从 monster_skills 按权重选择技能
→ BattleService 结算怪物反击
→ 返回双方伤害、HP 和实际技能 ID
```

## 添加技能示例

先向 `skills` 新增技能，再向关联表授权：

```sql
INSERT INTO skills (skill_code, skill_name, damage_multiplier, stamina_cost, cooldown_ms, enabled)
VALUES ('FIREBALL', '火球术', 1.8000, 30, 3000, 1);

INSERT INTO hunter_skills (hunter_id, skill_id, enabled)
SELECT 1, skill_id, 1
FROM skills
WHERE skill_code = 'FIREBALL';

INSERT INTO monster_skills (monster_id, skill_id, weight, enabled)
SELECT 3, skill_id, 40, 1
FROM skills
WHERE skill_code = 'FIREBALL';
```

怪物的单次选技概率为：该技能权重除以当前启用技能权重总和。例如权重 `70` 和 `30` 的两个技能，分别有 70% 与 30% 的概率被选中。
