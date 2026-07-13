package com.sbeam.gameserver.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "hunter_attributes")
@EntityListeners(AuditingEntityListener.class)
public class HunterAttribute {

    @Id
    @Column(name = "hunter_id")
    private Long hunterId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hunter_id")
    private HunterProfile hunterProfile;

    @NotNull
    @Column(name = "max_hp", nullable = false)
    private Long maxHp;

    @NotNull
    @Column(name = "current_hp", nullable = false)
    private Long currentHp;

    @NotNull
    @Column(name = "attack", nullable = false)
    private Long attack;

    @NotNull
    @Column(name = "defense", nullable = false)
    private Long defense;

    @NotNull
    @Column(name = "stamina", nullable = false)
    private Long stamina;

    @NotNull
    @Column(name = "demon_gauge", nullable = false)
    private Long demonGauge;

    @CreatedDate // 自动填充创建时间
    @Column(name = "created_at")
    private Instant createdAt;

    @LastModifiedDate // 自动填充更新时间
    @Column(name = "updated_at")
    private Instant updatedAt;

}
