package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "hunter_skills",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_hunter_skills_skill",
                columnNames = "skill_id"
        )
)
public class HunterSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hunter_skill_id", nullable = false)
    private Long hunterSkillId;

    @NotNull
    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @NotNull
    @Column(name = "unlock_required", nullable = false)
    private Boolean unlockRequired;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;
 }
