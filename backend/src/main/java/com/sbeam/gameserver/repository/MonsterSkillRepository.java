package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.MonsterSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonsterSkillRepository extends JpaRepository<MonsterSkill, Long> {

    List<MonsterSkill> findByMonsterIdAndEnabledTrueOrderByWeightDescIdAsc(Long monsterId);

    Optional<MonsterSkill> findByMonsterIdAndSkillIdAndEnabledTrue(Long monsterId, Long skillId);
}

