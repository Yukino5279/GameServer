package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByIdInAndEnabledTrue(Collection<Long> ids);
}