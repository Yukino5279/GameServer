package com.sbeam.gameserver.pojo.DTO.hunter.response;

import java.math.BigDecimal;

/**
 * @Description:　猎人可用技能及其当前状态。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 15:04
 * @Version: 1.0
 */
public record HunterSkillResponse(
        Long hunterSkillId,
        Long skillId,
        String skillCode,
        String skillName,
        BigDecimal damageMultiplier,
        Long staminaCost,
        Long cooldownMs,
        Boolean unlockRequired,
        Boolean unlocked,
        Boolean available
) {
}