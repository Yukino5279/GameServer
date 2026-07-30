package com.sbeam.gameserver.service.monster;

import com.sbeam.gameserver.entity.Monster;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.monster.response.MonsterResponse;
import com.sbeam.gameserver.repository.MonsterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description:
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/30 14:12
 * @Version: 1.0
 */

@Service
public class MonsterService {

    private final MonsterRepository monsterRepository;

    public MonsterService(MonsterRepository monsterRepository) {
        this.monsterRepository = monsterRepository;
    }

    @Transactional(readOnly = true)
    public List<MonsterResponse> listEnabledMonsters() {
        return monsterRepository.findByEnabledTrueOrderByLevelAscIdAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonsterResponse getEnabledMonster(Long monsterId) {
        return toResponse(getEnabledMonsterEntity(monsterId));
    }

    @Transactional(readOnly = true)
    public Monster getEnabledMonsterEntity(Long monsterId) {
        return monsterRepository.findByIdAndEnabledTrue(monsterId)
                .orElseThrow(() -> new BusinessException("怪物不存在或已禁用"));
    }

    private MonsterResponse toResponse(Monster monster) {
        return new MonsterResponse(
                monster.getId(),
                monster.getMonsterCode(),
                monster.getMonsterName(),
                monster.getLevel(),
                monster.getMaxHp(),
                monster.getAttack(),
                monster.getDefense(),
                monster.getExperienceReward(),
                monster.getGoldReward()
        );
    }
}