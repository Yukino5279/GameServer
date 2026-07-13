package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface HunterProfileRepository extends JpaRepository<HunterProfile, Long> {

    boolean existsByPlayerIdAndSlotId(Long playerId, Integer slotId);

}
