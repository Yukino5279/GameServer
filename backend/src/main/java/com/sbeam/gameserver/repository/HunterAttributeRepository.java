package com.sbeam.gameserver.repository;

import com.sbeam.gameserver.entity.HunterAttribute;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HunterAttributeRepository extends JpaRepository<HunterAttribute, Long> {

}
