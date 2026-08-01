package com.sbeam.gameserver.service.hunter;

import com.sbeam.gameserver.entity.HunterSkill;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.HunterSkillRepository;
import com.sbeam.gameserver.service.skill.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * @Description: 猎人技能表
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:55
 * @Version: 1.0
 */

@Service
public class HunterSkillService {

    private static final String INITIAL_SKILL_CODE = "BASIC_ATTACK";

    private final HunterSkillRepository hunterSkillRepository;
    private final SkillService skillService;

    public HunterSkillService(HunterSkillRepository hunterSkillRepository, SkillService skillService) {
        this.hunterSkillRepository = hunterSkillRepository;
        this.skillService = skillService;
    }

    @Transactional
    public void grantInitialSkill(Long hunterId) {
        Skill initialSkill = skillService.getEnabledSkillByCode(INITIAL_SKILL_CODE);
        if (hunterSkillRepository.existsByHunterIdAndSkillId(hunterId, initialSkill.getId())) {
            return;
        }

        HunterSkill hunterSkill = new HunterSkill();
        hunterSkill.setHunterId(hunterId);
        hunterSkill.setSkillId(initialSkill.getId());
        hunterSkill.setEnabled(true);
        hunterSkillRepository.save(hunterSkill);
    }

    @Transactional(readOnly = true)
    public void validateEnabledSkill(Long hunterId, Long skillId) {
        hunterSkillRepository.findByHunterIdAndSkillIdAndEnabledTrue(hunterId, skillId)
                .orElseThrow(() -> new BusinessException("猎人未解锁该技能或技能已禁用"));
    }
}
