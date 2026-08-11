package com.sbeam.gameserver.pojo.DTO.equipment.response;

import java.math.BigDecimal;

/**
 * @Description:  装备技能/出招表返回响应
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:04
 * @Version: 1.0
 */
public record EquipmentMoveResponse(
        Long equipmentMoveId,
        Long equipmentId,
        String equipmentName,
        Long skillId,
        String skillCode,
        String skillName,
        BigDecimal damageMultiplier,
        Long staminaCost,
        Long cooldownMs,
        String inputCommand,
        Boolean unlockRequired,
        Boolean unlocked,
        Long previousMoveId,
        Long inputWindowMs,
        Boolean available
) {
}