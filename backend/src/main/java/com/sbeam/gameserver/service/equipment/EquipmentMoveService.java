package com.sbeam.gameserver.service.equipment;

import com.sbeam.gameserver.entity.EquipmentMove;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.repository.EquipmentMoveRepository;
import com.sbeam.gameserver.repository.HunterUnlockedEquipmentMoveRepository;
import com.sbeam.gameserver.service.skill.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @Description: 出招表验证
 * 招式是否存在并启用。
 * 招式对应的总技能是否启用。
 * 猎人是否装备了对应装备。
 * 需要解锁时，猎人是否已经解锁该招式。
 * 最终返回可执行的 Skill。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:30
 * @Version: 1.0
 */
@Service
public class EquipmentMoveService {

    private final EquipmentMoveRepository equipmentMoveRepository;
    private final HunterUnlockedEquipmentMoveRepository hunterUnlockedEquipmentMoveRepository;
    private final HunterEquipmentProvider hunterEquipmentProvider;
    private final SkillService skillService;

    public EquipmentMoveService(EquipmentMoveRepository equipmentMoveRepository,
                                HunterUnlockedEquipmentMoveRepository hunterUnlockedEquipmentMoveRepository,
                                HunterEquipmentProvider hunterEquipmentProvider,
                                SkillService skillService) {
        this.equipmentMoveRepository = equipmentMoveRepository;
        this.hunterUnlockedEquipmentMoveRepository = hunterUnlockedEquipmentMoveRepository;
        this.hunterEquipmentProvider = hunterEquipmentProvider;
        this.skillService = skillService;
    }

    @Transactional(readOnly = true)
    public Skill resolveEnabledMove(Long hunterId, Long equipmentMoveId) {
        EquipmentMove move = equipmentMoveRepository.findByIdAndEnabledTrue(equipmentMoveId)
                .orElseThrow(() -> new BusinessException("装备招式不存在或已禁用"));
        if (!hunterEquipmentProvider.getActiveEquipmentIds(hunterId).contains(move.getEquipmentId())) {
            throw new BusinessException("猎人当前没有装备该招式对应的装备");
        }
        validatePreviousMove(move);
        if (!isUnlocked(hunterId, move)) {
            throw new BusinessException("猎人尚未解锁该装备招式");
        }
        return skillService.getEnabledSkill(move.getSkillId());
    }

    @Transactional(readOnly = true)
    public List<EquipmentMove> listCurrentEnabledMoves(Long hunterId) {
        Set<Long> equipmentIds = hunterEquipmentProvider.getActiveEquipmentIds(hunterId);
        if (equipmentIds.isEmpty()) {
            return List.of();
        }
        List<EquipmentMove> moves = equipmentMoveRepository
                .findByEquipmentIdInAndEnabledTrueOrderByEquipmentIdAscIdAsc(equipmentIds);
        moves.forEach(this::validatePreviousMove);
        return moves;
    }

    @Transactional(readOnly = true)
    public boolean isUnlocked(Long hunterId, EquipmentMove move) {
        return !Boolean.TRUE.equals(move.getUnlockRequired())
                || hunterUnlockedEquipmentMoveRepository.existsByHunterIdAndEquipmentMoveId(
                hunterId,
                move.getId()
        );
    }

    private void validatePreviousMove(EquipmentMove move) {
        if (move.getPreviousMoveId() == null) {
            return;
        }
        EquipmentMove previousMove = equipmentMoveRepository.findById(move.getPreviousMoveId())
                .orElseThrow(() -> new BusinessException("装备招式的前置招式不存在"));
        if (!move.getEquipmentId().equals(previousMove.getEquipmentId())) {
            throw new BusinessException("装备招式的前置招式必须属于同一装备");
        }
    }
}