package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HunterSkillRepository extends JpaRepository<HunterSkill, Long> {

    Optional<HunterSkill> findBySkillIdAndEnabledTrue(Long skillId);

    List<HunterSkill> findByEnabledTrueOrderByHunterSkillIdAsc();
}

