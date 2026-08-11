package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 当前装备
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/10 20:47
 * @Version: 1.0
 */

@Getter
@Setter
@Entity
@Table(
        name = "hunter_equipments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_hunter_equipments_hunter_equipment",
                columnNames = {"hunter_id", "equipment_id"}
        )
)
public class HunterEquipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hunter_equipment_id", nullable = false)
    private Long id;

    @Column(name = "hunter_id", nullable = false)
    private Long hunterId;

    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @Column(name = "equipped", nullable = false)
    private Boolean equipped;
}