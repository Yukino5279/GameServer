package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterUnlockedEquipmentMove;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HunterUnlockedEquipmentMoveRepository
        extends JpaRepository<HunterUnlockedEquipmentMove, Long> {

    boolean existsByHunterIdAndEquipmentMoveId(Long hunterId, Long equipmentMoveId);
}