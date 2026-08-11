package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;


/**
 * @Description: 猎人是否解锁装备技能
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 17:40
 * @Version: 1.0
 */
@Getter
@Setter
@Entity
@Table(
        name = "hunter_unlocked_equipment_moves",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_hunter_unlocked_equipment_moves_hunter_move",
                columnNames = {"hunter_id", "equipment_move_id"}
        )
)
@EntityListeners(AuditingEntityListener.class)
public class HunterUnlockedEquipmentMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hunter_unlocked_equipment_move_id", nullable = false)
    private Long id;

    @Column(name = "hunter_id", nullable = false)
    private Long hunterId;

    @Column(name = "equipment_move_id", nullable = false)
    private Long equipmentMoveId;

    @CreatedDate
    @Column(name = "unlocked_at", nullable = false, updatable = false)
    private Instant unlockedAt;
}