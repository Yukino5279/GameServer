package com.sbeam.gameserver.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Setter
@Entity
@Table(name = "hunter_skills")
@EntityListeners(AuditingEntityListener.class)
public class HunterSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hunter_skill_id", nullable = false)
    private Long hunterSkillId;

    @NotNull
    @Column(name = "hunter_id", nullable = false)
    private Long hunterId;

    @NotNull
    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

}
