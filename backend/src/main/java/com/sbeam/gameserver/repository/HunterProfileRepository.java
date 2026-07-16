package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface HunterProfileRepository extends JpaRepository<HunterProfile, Long> {

    List<HunterProfile> findByPlayerIdOrderBySlotId(Long playerId) ;

    boolean existsByPlayerIdAndSlotId(Long playerId, Integer slotId);

    Optional<HunterProfile> findByPlayerIdAndSlotId(Long playerId, Integer slotId);

}
