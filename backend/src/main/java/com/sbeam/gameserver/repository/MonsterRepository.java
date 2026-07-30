package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.Monster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonsterRepository extends JpaRepository<Monster, Long> {

    List<Monster> findByEnabledTrueOrderByLevelAscIdAsc();

    Optional<Monster> findByIdAndEnabledTrue(Long id);


}