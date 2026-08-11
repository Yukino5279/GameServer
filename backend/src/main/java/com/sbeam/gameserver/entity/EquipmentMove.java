package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description:  装备提供的技能及移动
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/10 20:46
 * @Version: 1.0
 */
@Getter
@Setter
@Entity
@Table(
        name = "equipment_moves",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_equipment_moves_equipment_skill_command",
                columnNames = {"equipment_id", "skill_id", "input_command"}
        )
)
public class EquipmentMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_move_id", nullable = false)
    private Long id;

    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @NotBlank
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$")
    @Column(name = "input_command", nullable = false, length = 64)
    private String inputCommand;

    @Column(name = "unlock_required", nullable = false)
    private Boolean unlockRequired;

    @Column(name = "previous_move_id")
    private Long previousMoveId;

    @Positive
    @Column(name = "input_window_ms")
    private Long inputWindowMs;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;
}