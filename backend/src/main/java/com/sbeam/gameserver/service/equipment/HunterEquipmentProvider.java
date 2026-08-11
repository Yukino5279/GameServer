package com.sbeam.gameserver.service.equipment;

import com.sbeam.gameserver.entity.Equipment;
import com.sbeam.gameserver.entity.HunterEquipment;
import com.sbeam.gameserver.repository.EquipmentRepository;
import com.sbeam.gameserver.repository.HunterEquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 查询猎人当前有效的装备
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:32
 * @Version: 1.0
 */
@Service
public class HunterEquipmentProvider {

    private final HunterEquipmentRepository hunterEquipmentRepository;
    private final EquipmentRepository equipmentRepository;

    public HunterEquipmentProvider(HunterEquipmentRepository hunterEquipmentRepository,
                                   EquipmentRepository equipmentRepository) {
        this.hunterEquipmentRepository = hunterEquipmentRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional(readOnly = true)
    public Set<Long> getActiveEquipmentIds(Long hunterId) {
        List<Long> equippedIds = hunterEquipmentRepository
                .findByHunterIdAndEquippedTrueOrderByIdAsc(hunterId)
                .stream()
                .map(HunterEquipment::getEquipmentId)
                .toList();
        if (equippedIds.isEmpty()) {
            return Set.of();
        }

        Set<Long> activeIds = equipmentRepository.findByIdInAndEnabledTrue(equippedIds)
                .stream()
                .map(Equipment::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return Collections.unmodifiableSet(activeIds);
    }
}