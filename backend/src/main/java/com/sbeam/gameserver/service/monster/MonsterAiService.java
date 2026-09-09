package com.sbeam.gameserver.service.monster;

import com.sbeam.gameserver.entity.MonsterSkill;
import com.sbeam.gameserver.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @Description: 怪物技能选择，通过加权随机算法
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:16
 * @Version: 1.0
 */
@Service
public class MonsterAiService {

    private final MonsterSkillService monsterSkillService;

    public MonsterAiService(MonsterSkillService monsterSkillService) {
        this.monsterSkillService = monsterSkillService;
    }

    public Long chooseSkillId(Long monsterId) {
        List<MonsterSkill> skills = monsterSkillService.listUsableSkills(monsterId);
        if (skills.isEmpty()) {
            throw new BusinessException("怪物没有可用技能");
        }

        //只保留权重为正数的
        int totalWeight = skills.stream()
                .mapToInt(MonsterSkill::getWeight)
                .filter(weight -> weight > 0)
                .sum();
        if (totalWeight <= 0) {
            throw new BusinessException("怪物技能权重无效");
        }

        //拿一个随机数，从前往后不断减掉每个技能占据的权重区间；减到负数时，说明随机数落在当前技能的区间里。
        int randomWeight = ThreadLocalRandom.current().nextInt(totalWeight);
        for (MonsterSkill skill : skills) {
            if (skill.getWeight() > 0) {
                randomWeight -= skill.getWeight();
                if (randomWeight < 0) {
                    return skill.getSkillId();
                }
            }
        }
        throw new BusinessException("怪物技能选择失败");
    }
}