package com.sbeam.gameserver.battle;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * @Description: 处理数学结算
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/27 18:58
 * @Version: 1.0
 */
@Component
public class BattleEngine {

    private static final BigDecimal MINIMUM_DAMAGE = BigDecimal.ONE;
    private static final BigDecimal LONG_MAX_VALUE = BigDecimal.valueOf(Long.MAX_VALUE);

    public BattleCalculation resolve(Combatant attacker, Combatant target, BigDecimal skillMultiplier) {
        Objects.requireNonNull(attacker, "攻击方不能为空");
        Objects.requireNonNull(target, "目标不能为空");
        Objects.requireNonNull(skillMultiplier, "技能倍率不能为空");
        if (skillMultiplier.signum() <= 0) {
            throw new IllegalArgumentException("技能倍率必须大于 0");
        }

        long calculatedDamage = calculateDamage(
                attacker.attack(),
                skillMultiplier,
                target.defense()
        );

        long appliedDamage = Math.min(calculatedDamage, target.currentHp());
        long targetCurrentHp = target.currentHp() - appliedDamage;

        return new BattleCalculation(
                appliedDamage,
                targetCurrentHp,
                targetCurrentHp == 0
        );
    }

    private long calculateDamage(long attack, BigDecimal skillMultiplier, long defense) {
        BigDecimal amplifiedAttack = BigDecimal.valueOf(attack)
                .multiply(skillMultiplier)
                .setScale(0, RoundingMode.DOWN);
        BigDecimal damage = amplifiedAttack
                .subtract(BigDecimal.valueOf(defense))
                .max(MINIMUM_DAMAGE);

        return damage.min(LONG_MAX_VALUE).longValueExact();
    }
}