package com.sbeam.gameserver.service.hunter;

import com.sbeam.gameserver.entity.HunterSkill;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.HunterSkillRepository;
import com.sbeam.gameserver.repository.HunterUnlockedSkillRepository;
import com.sbeam.gameserver.service.skill.SkillService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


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
    private final HunterUnlockedSkillRepository hunterUnlockedSkillRepository;
    private final SkillService skillService;

    public HunterSkillService(HunterSkillRepository hunterSkillRepository,HunterUnlockedSkillRepository hunterUnlockedSkillRepository, SkillService skillService) {
        this.hunterSkillRepository = hunterSkillRepository;
        this.hunterUnlockedSkillRepository = hunterUnlockedSkillRepository;
        this.skillService = skillService;
    }

    @Transactional(readOnly = true)
    public Skill resolveEnabledSkill(Long hunterId, Long skillId) {
        HunterSkill hunterSkill = hunterSkillRepository.findBySkillIdAndEnabledTrue(skillId)
                .orElseThrow(() -> new BusinessException("该技能不属于启用中的猎人自身技能"));
        Skill skill = skillService.getEnabledSkill(skillId);
        if (!isUnlocked(hunterId, hunterSkill)) {
            throw new BusinessException("猎人尚未解锁该技能");
        }
        return skill;
    }

    @Transactional(readOnly = true)
    public List<HunterSkill> listEnabledCatalog() {
        return hunterSkillRepository.findByEnabledTrueOrderByHunterSkillIdAsc();
    }

    @Transactional(readOnly = true)
    public boolean isUnlocked(Long hunterId, HunterSkill hunterSkill) {
        return !Boolean.TRUE.equals(hunterSkill.getUnlockRequired())
                || hunterUnlockedSkillRepository.existsByHunterIdAndHunterSkillId(
                hunterId,
                hunterSkill.getHunterSkillId()
        );
    }
}


