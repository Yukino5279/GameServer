package com.sbeam.gameserver.pojo.DTO.battle.request;

import com.sbeam.gameserver.battle.Combatant;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @Description: 服务器接收的数据（サーバーが受け取ったデータ）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/27 18:59
 * @Version: 1.0
 */
public record BattleRequest(
        Combatant attacker,
        Combatant target,
        Long skillId
) {
    public BattleRequest {
        Objects.requireNonNull(attacker, "攻击方不能为空");
        Objects.requireNonNull(target, "目标不能为空");
        if (skillId == null || skillId <= 0) {
            throw new IllegalArgumentException("技能 ID 不能为空");//且必须是存在于数据库中的技能
        }
    }
}