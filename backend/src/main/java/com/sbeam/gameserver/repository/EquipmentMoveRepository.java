package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.EquipmentMove;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentMoveRepository extends JpaRepository<EquipmentMove, Long> {

    Optional<EquipmentMove> findByIdAndEnabledTrue(Long id);

    List<EquipmentMove> findByEquipmentIdInAndEnabledTrueOrderByEquipmentIdAscIdAsc(
            Collection<Long> equipmentIds
    );
}