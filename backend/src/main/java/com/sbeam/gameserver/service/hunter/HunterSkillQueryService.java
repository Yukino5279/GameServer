package com.sbeam.gameserver.service.hunter;

import com.sbeam.gameserver.entity.Equipment;
import com.sbeam.gameserver.entity.EquipmentMove;
import com.sbeam.gameserver.entity.HunterProfile;
import com.sbeam.gameserver.entity.HunterSkill;
import com.sbeam.gameserver.entity.Skill;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.equipment.response.EquipmentMoveResponse;
import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterSkillLoadoutResponse;
import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterSkillResponse;
import com.sbeam.gameserver.repository.EquipmentRepository;
import com.sbeam.gameserver.repository.HunterProfileRepository;
import com.sbeam.gameserver.repository.SkillRepository;
import com.sbeam.gameserver.service.equipment.EquipmentMoveService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 查询并组装猎人的完整战斗技能配置
 * HunterSkillQueryService：告诉前端有哪些技能和招式。
 * HunterCombatSkillResolver：战斗时验证玩家提交的技能能不能使用。
 * HunterSkillService：验证猎人自身技能。
 * EquipmentMoveService：验证装备招式。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:34
 * @Version: 1.0
 */
@Service
public class HunterSkillQueryService {

    private final HunterProfileRepository hunterProfileRepository;
    private final SkillRepository skillRepository;
    private final EquipmentRepository equipmentRepository;
    private final HunterSkillService hunterSkillService;
    private final EquipmentMoveService equipmentMoveService;

    public HunterSkillQueryService(HunterProfileRepository hunterProfileRepository,
                                   SkillRepository skillRepository,
                                   EquipmentRepository equipmentRepository,
                                   HunterSkillService hunterSkillService,
                                   EquipmentMoveService equipmentMoveService) {
        this.hunterProfileRepository = hunterProfileRepository;
        this.skillRepository = skillRepository;
        this.equipmentRepository = equipmentRepository;
        this.hunterSkillService = hunterSkillService;
        this.equipmentMoveService = equipmentMoveService;
    }

    @Transactional(readOnly = true)
    public HunterSkillLoadoutResponse getSkillLoadout(Long playerId, Integer slotId) {
        HunterProfile hunter = hunterProfileRepository.findByPlayerIdAndSlotId(playerId, slotId)
                .orElseThrow(() -> new BusinessException("猎人存档不存在"));
        Long hunterId = hunter.getHunterId();

        List<HunterSkill> hunterCatalog = hunterSkillService.listEnabledCatalog();
        Map<Long, Skill> hunterSkills = enabledSkillsById(
                hunterCatalog.stream().map(HunterSkill::getSkillId).toList()
        );
        List<HunterSkillResponse> hunterSkillResponses = hunterCatalog.stream()
                .filter(catalog -> hunterSkills.containsKey(catalog.getSkillId()))
                .map(catalog -> toHunterSkillResponse(
                        hunterId,
                        catalog,
                        hunterSkills.get(catalog.getSkillId())
                ))
                .toList();
        List<EquipmentMove> equipmentMoves = equipmentMoveService.listCurrentEnabledMoves(hunterId);
        Map<Long, Skill> equipmentSkills = enabledSkillsById(
                equipmentMoves.stream().map(EquipmentMove::getSkillId).toList()
        );
        Map<Long, Equipment> equipments = enabledEquipmentsById(
                equipmentMoves.stream().map(EquipmentMove::getEquipmentId).toList()
        );
        List<EquipmentMoveResponse> equipmentMoveResponses = equipmentMoves.stream()
                .filter(move -> equipmentSkills.containsKey(move.getSkillId()))
                .filter(move -> equipments.containsKey(move.getEquipmentId()))
                .map(move -> toEquipmentMoveResponse(
                        hunterId,
                        move,
                        equipments.get(move.getEquipmentId()),
                        equipmentSkills.get(move.getSkillId())
                ))
                .toList();

        return new HunterSkillLoadoutResponse(hunterId, hunterSkillResponses, equipmentMoveResponses);
    }
    private HunterSkillResponse toHunterSkillResponse(Long hunterId, HunterSkill catalog, Skill skill) {
        boolean unlocked = hunterSkillService.isUnlocked(hunterId, catalog);
        return new HunterSkillResponse(
                catalog.getHunterSkillId(),
                skill.getId(),
                skill.getSkillCode(),
                skill.getSkillName(),
                skill.getDamageMultiplier(),
                skill.getStaminaCost(),
                skill.getCooldownMs(),
                catalog.getUnlockRequired(),
                unlocked,
                unlocked
        );
    }

    private EquipmentMoveResponse toEquipmentMoveResponse(Long hunterId,
                                                          EquipmentMove move,
                                                          Equipment equipment,
                                                          Skill skill) {
        boolean unlocked = equipmentMoveService.isUnlocked(hunterId, move);
        return new EquipmentMoveResponse(
                move.getId(),
                equipment.getId(),
                equipment.getEquipmentName(),
                skill.getId(),
                skill.getSkillCode(),
                skill.getSkillName(),
                skill.getDamageMultiplier(),
                skill.getStaminaCost(),
                skill.getCooldownMs(),
                move.getInputCommand(),
                move.getUnlockRequired(),
                unlocked,
                move.getPreviousMoveId(),
                move.getInputWindowMs(),
                unlocked
        );
    }

    private Map<Long, Skill> enabledSkillsById(Collection<Long> skillIds) {
        if (skillIds.isEmpty()) {
            return Map.of();
        }
        return skillRepository.findByIdInAndEnabledTrue(skillIds).stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));
    }

    private Map<Long, Equipment> enabledEquipmentsById(Collection<Long> equipmentIds) {
        if (equipmentIds.isEmpty()) {
            return Map.of();
        }
        return equipmentRepository.findByIdInAndEnabledTrue(equipmentIds).stream()
                .collect(Collectors.toMap(Equipment::getId, Function.identity()));
    }
}