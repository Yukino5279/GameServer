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

    //返回怪物可用技能池
    @Transactional(readOnly = true)
    public List<MonsterSkill> listUsableSkills(Long monsterId) {
        //先把当前怪物的可用技能放入pool。局部可用技能
        List<MonsterSkill> pool = monsterSkillRepository
                .findByMonsterIdAndEnabledTrueOrderByWeightDescIdAsc(monsterId);
        //查询并保存pool的所有可用skillId，等价于有for的list.add(MonsterSkill.getSkillId)。全局可用技能
        Set<Long> globallyEnabledSkillIds = skillService.findEnabledSkills(
                        pool.stream().map(MonsterSkill::getSkillId).toList()
                ).stream()
                .map(Skill::getId) //返回的全局可用的技能Id
                .collect(Collectors.toSet()); //固定语法保存为set
        return pool.stream()
                //monsterSkill相当于for的临时变量，contains：当前 monsterSkill 的 skillId是否存在于 globallyEnabledSkillIds 这个 Set 中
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