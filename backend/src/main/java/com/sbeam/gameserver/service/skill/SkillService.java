package com.sbeam.gameserver.service.skill;

import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 从数据库中通过ID查询技能数据
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/28 18:42
 * @Version: 1.0
 */
@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public Skill getEnabledSkill(Long skillId) {
        return skillRepository.findByIdAndEnabledTrue(skillId)
                .orElseThrow(() -> new BusinessException("技能不存在或已禁用"));
    }


    @Transactional(readOnly = true)
    public Skill getEnabledSkillByCode(String skillCode) {
        return skillRepository.findBySkillCodeAndEnabledTrue(skillCode)
                .orElseThrow(() -> new BusinessException("技能不存在或已禁用"));
    }

}