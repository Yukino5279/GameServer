package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByIdAndEnabledTrue(Long id);

    Optional<Skill> findBySkillCodeAndEnabledTrue(String skillCode);

    List<Skill> findByIdInAndEnabledTrue(Collection<Long> ids);
}
