package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterUnlockedSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HunterUnlockedSkillRepository extends JpaRepository<HunterUnlockedSkill, Long> {

    boolean existsByHunterIdAndHunterSkillId(Long hunterId, Long hunterSkillId);
}