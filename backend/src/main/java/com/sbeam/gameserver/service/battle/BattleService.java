package com.sbeam.gameserver.service.battle;

import com.sbeam.gameserver.battle.BattleCalculation;
import com.sbeam.gameserver.battle.BattleEngine;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.pojo.DTO.battle.request.BattleRequest;
import com.sbeam.gameserver.pojo.DTO.battle.response.BattleResponse;
import com.sbeam.gameserver.service.skill.SkillService;
import org.springframework.stereotype.Service;

/**
 * @Description: 处理PVE战斗逻辑
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/28 18:41
 * @Version: 1.0
 */

@Service
public class BattleService {

    private final BattleEngine battleEngine;
    private final SkillService skillService;

    public BattleService(BattleEngine battleEngine, SkillService skillService) {
        this.battleEngine = battleEngine;
        this.skillService = skillService;
    }

    public BattleResponse resolve(BattleRequest request) {
        Skill skill = skillService.getEnabledSkill(request.skillId());      //调用skill服务，查询技能信息，并组装结果
        BattleCalculation calculation = battleEngine.resolve(
                request.attacker(),
                request.target(),
                skill.getDamageMultiplier()
        );

        return new BattleResponse(
                request.attacker().id(),
                request.target().id(),
                skill.getId(),
                skill.getSkillCode(),
                calculation.damage(),
                calculation.targetCurrentHp(),
                calculation.targetDead()
        );
    }
}