package com.sbeam.gameserver.pojo.DTO.pve.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;

/**
 * @Description: 使用了什么技能，
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:28
 * @Version: 1.0
 */
public record PveBattleAttackRequest(
        @Positive(message = "技能 ID 必须大于 0")
        Long skillId,

        @Positive(message = "装备招式 ID 必须大于 0")
        Long equipmentMoveId
) {

        @JsonIgnore
        @AssertTrue(message = "必须且只能提交 skillId 或 equipmentMoveId 其中一个")
        public boolean isSingleActionSelected() {
                return (skillId == null) != (equipmentMoveId == null);
        }
}