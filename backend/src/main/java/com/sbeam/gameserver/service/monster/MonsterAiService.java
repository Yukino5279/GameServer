package com.sbeam.gameserver.service.monster;

import com.sbeam.gameserver.entity.MonsterSkill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.MonsterSkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @Description: 怪物AI战斗
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:16
 * @Version: 1.0
 */
@Service
public class MonsterAiService {

    private final MonsterSkillRepository monsterSkillRepository;

    public MonsterAiService(MonsterSkillRepository monsterSkillRepository) {
        this.monsterSkillRepository = monsterSkillRepository;
    }

    public Long chooseSkillId(Long monsterId) {
        List<MonsterSkill> skills = monsterSkillRepository
                .findByMonsterIdAndEnabledTrueOrderByWeightDescIdAsc(monsterId);
        if (skills.isEmpty()) {
            throw new BusinessException("怪物没有可用技能");
        }

        int totalWeight = skills.stream()
                .mapToInt(MonsterSkill::getWeight)
                .filter(weight -> weight > 0)
                .sum();
        if (totalWeight <= 0) {
            throw new BusinessException("怪物技能权重无效");
        }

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
