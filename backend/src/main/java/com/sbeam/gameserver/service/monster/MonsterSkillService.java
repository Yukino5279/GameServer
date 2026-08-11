package com.sbeam.gameserver.service.monster;

import com.sbeam.gameserver.entity.MonsterSkill;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.MonsterSkillRepository;
import com.sbeam.gameserver.service.skill.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 怪物技能池查询
 * 判断技能是否存在于该怪物的技能池。
 * 检查 monster_skills.enabled。
 * 检查总表 skills.enabled。
 * 为怪物 AI 提供当前可用技能及其选择权重。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:45
 * @Version: 1.0
 */
@Service
public class MonsterSkillService {

    private final MonsterSkillRepository monsterSkillRepository;
    private final SkillService skillService;

    public MonsterSkillService(MonsterSkillRepository monsterSkillRepository,
                               SkillService skillService) {
        this.monsterSkillRepository = monsterSkillRepository;
        this.skillService = skillService;
    }

    @Transactional(readOnly = true)
    public List<MonsterSkill> listUsableSkills(Long monsterId) {
        List<MonsterSkill> pool = monsterSkillRepository
                .findByMonsterIdAndEnabledTrueOrderByWeightDescIdAsc(monsterId);
        Set<Long> globallyEnabledSkillIds = skillService.findEnabledSkills(
                        pool.stream().map(MonsterSkill::getSkillId).toList()
                ).stream()
                .map(Skill::getId)
                .collect(Collectors.toSet());
        return pool.stream()
                .filter(monsterSkill -> globallyEnabledSkillIds.contains(monsterSkill.getSkillId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Skill resolveEnabledSkill(Long monsterId, Long skillId) {
        monsterSkillRepository.findByMonsterIdAndSkillIdAndEnabledTrue(monsterId, skillId)
                .orElseThrow(() -> new BusinessException("技能不在当前怪物的启用技能池中"));
        return skillService.getEnabledSkill(skillId);
    }
}