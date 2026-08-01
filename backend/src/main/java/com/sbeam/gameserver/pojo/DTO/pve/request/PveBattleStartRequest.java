package com.sbeam.gameserver.pojo.DTO.pve.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * @Description:
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:29
 * @Version: 1.0
 */
public record PveBattleStartRequest(
        @NotNull(message = "存档编号不能为空")
        @Min(value = 1, message = "存档编号只能是 1、2、3")
        @Max(value = 3, message = "存档编号只能是 1、2、3")
        Integer slotId,

        @NotNull(message = "怪物 ID 不能为空")
        @Positive(message = "怪物 ID 必须大于 0")
        Long monsterId
) {
}