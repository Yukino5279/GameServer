package com.sbeam.gameserver.pojo.DTO.pve.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * @Description: 使用了什么技能，
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:28
 * @Version: 1.0
 */
public record PveBattleAttackRequest(
        @NotNull(message = "技能 ID 不能为空")
        @Positive(message = "技能 ID 必须大于 0")
        Long skillId
) {
}