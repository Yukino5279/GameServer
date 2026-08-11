package com.sbeam.gameserver.service.battle;

import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.service.equipment.EquipmentMoveService;
import com.sbeam.gameserver.service.hunter.HunterSkillService;
import org.springframework.stereotype.Service;


/**
 * @Description:  负责分流：验证装备招式是否属于当前装备，以及需要解锁时是否已解锁。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:25
 * @Version: 1.0
 */
@Service
public class HunterCombatSkillResolver {

    private final HunterSkillService hunterSkillService;
    private final EquipmentMoveService equipmentMoveService;

    public HunterCombatSkillResolver(HunterSkillService hunterSkillService,
                                     EquipmentMoveService equipmentMoveService) {
        this.hunterSkillService = hunterSkillService;
        this.equipmentMoveService = equipmentMoveService;
    }

    public ResolvedHunterSkill resolve(Long hunterId, Long skillId, Long equipmentMoveId) {
        if ((skillId == null) == (equipmentMoveId == null)) {
            throw new BusinessException("必须且只能提交 skillId 或 equipmentMoveId 其中一个");
        }
        if (skillId != null) {
            Skill skill = hunterSkillService.resolveEnabledSkill(hunterId, skillId);
            return new ResolvedHunterSkill(skill.getId(), null);
        }
        Skill skill = equipmentMoveService.resolveEnabledMove(hunterId, equipmentMoveId);
        return new ResolvedHunterSkill(skill.getId(), equipmentMoveId);
    }
}