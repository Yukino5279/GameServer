package com.sbeam.gameserver.pojo.DTO.hunter.response;

import com.sbeam.gameserver.pojo.DTO.equipment.response.EquipmentMoveResponse;
import java.util.List;

/**
 * @Description: 猎人当前的“技能与装备招式清单/快照”
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:08
 * @Version: 1.0
 */
public record HunterSkillLoadoutResponse(
        Long hunterId,
        List<HunterSkillResponse> hunterSkills,
        List<EquipmentMoveResponse> equipmentMoves
) {
}