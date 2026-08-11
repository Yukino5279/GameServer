package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HunterEquipmentRepository extends JpaRepository<HunterEquipment, Long> {

    List<HunterEquipment> findByHunterIdAndEquippedTrueOrderByIdAsc(Long hunterId);
}