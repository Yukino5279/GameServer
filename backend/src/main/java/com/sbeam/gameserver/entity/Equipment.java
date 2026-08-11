package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 装备
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/10 20:45
 * @Version: 1.0
 */

@Getter
@Setter
@Entity
@Table(name = "equipments")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id", nullable = false)
    private Long id;

    @NotNull
    @Size(max = 64)
    @Column(name = "equipment_code", nullable = false, unique = true, length = 64)
    private String equipmentCode;

    @NotNull
    @Size(max = 100)
    @Column(name = "equipment_name", nullable = false, length = 100)
    private String equipmentName;

    @NotNull
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;
}