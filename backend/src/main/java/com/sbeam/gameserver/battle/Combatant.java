package com.sbeam.gameserver.battle;

import java.util.Objects;


/**
 * @Description:　战斗单位（戦い対象）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/27 19:04
 * @Version: 1.0
 */
public record Combatant(
        String id,    //战斗单位ID
        long currentHp,   //当前HP
        long attack,    //攻击力
        long defense    //防御力
) {
    public Combatant {
        Objects.requireNonNull(id, "战斗单位 ID 不能为空");
        if (id.isBlank()) {
            throw new IllegalArgumentException("战斗单位 ID 不能为空");
        }
        if (currentHp <= 0) {
            throw new IllegalArgumentException("战斗单位当前 HP 必须大于 0");
        }
        if (attack < 0 || defense < 0) {
            throw new IllegalArgumentException("攻击力和防御力不能为负数");
        }
    }
}