package com.sbeam.gameserver.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "monsters")
@EntityListeners(AuditingEntityListener.class)
public class Monster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "monster_id", nullable = false)
    private Long id;

    @Size(max = 64)
    @NotNull
    @Column(name = "monster_code", nullable = false)
    private String monsterCode;

    @Size(max = 100)
    @NotNull
    @Column(name = "monster_name", nullable = false)
    private String monsterName;

    @NotNull
    @Min(1)
    @Column(name = "level", nullable = false)
    private Integer level;

    @NotNull
    @Min(1)
    @Column(name = "max_hp", nullable = false)
    private Long maxHp;

    @NotNull
    @Min(1)
    @Column(name = "attack", nullable = false)
    private Long attack;

    @NotNull
    @Min(0)
    @Column(name = "defense", nullable = false)
    private Long defense;

    @NotNull
    @Min(0)
    @Column(name = "experience_reward", nullable = false)
    private Long experienceReward;

    @NotNull
    @Min(0)
    @Column(name = "gold_reward", nullable = false)
    private Long goldReward;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Integer enabled;

    @CreatedDate // 自动填充创建时间
    @Column(name = "created_at", nullable = true)
    private Instant createdAt;

    @LastModifiedDate // 自动填充更新时间
    @Column(name = "updated_at", nullable = true)
    private Instant updatedAt;

}
