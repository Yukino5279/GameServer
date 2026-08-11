package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "skills")
@EntityListeners(AuditingEntityListener.class)
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id", nullable = false)
    private Long id;

    @NotNull
    @Size(max = 64)
    @Column(name = "skill_code", nullable = false, unique = true, length = 64)
    private String skillCode;

    @NotNull
    @Size(max = 100)
    @Column(name = "skill_name", nullable = false, length = 100)
    private String skillName;

    @NotNull
    @Column(name = "damage_multiplier", nullable = false, precision = 10, scale = 4)
    private BigDecimal damageMultiplier;

    @NotNull
    @Column(name = "stamina_cost", nullable = false)
    private Long staminaCost;

    @NotNull
    @Column(name = "cooldown_ms", nullable = false)
    private Long cooldownMs;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    @CreatedDate
    @Column(name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}