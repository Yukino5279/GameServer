package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HunterSkillRepository extends JpaRepository<HunterSkill, Long> {

    boolean existsByHunterIdAndSkillId(Long hunterId, Long skillId);

    Optional<HunterSkill> findByHunterIdAndSkillIdAndEnabledTrue(Long hunterId, Long skillId);
}

