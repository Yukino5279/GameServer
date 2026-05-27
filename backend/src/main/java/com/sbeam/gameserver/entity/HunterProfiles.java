package com.sbeam.gameserver.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(
        name = "hunter_profiles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_hunter_profiles_player_slot",
                columnNames = {"player_id", "slot_id"}
        )
)
@EntityListeners(AuditingEntityListener.class)
public class HunterProfiles {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  @NotNull
  @Column(name = "player_id", nullable = false)
  private Long playerId;

  @NotNull
  @Column(name = "slot_id", nullable = false)
  private Long slotId;

  @NotBlank
  @Size(max = 32)
  @Column(name = "name", nullable = false, length = 32)
  private String name;

  @NotNull
  @ColumnDefault("0")
  @Column(name = "gender", nullable = false)
  private Long gender;

  @Size(max = 4096)
  @Column(name = "appearance", length = 4096)
  private String appearance;

  @ColumnDefault("1")
  @Column(name = "hunter_rank")
  private Long hunterRank;

  @ColumnDefault("0")
  @Column(name = "hunter_rank_exp")
  private Long hunterRankExp;

  @ColumnDefault("0")
  @Column(name = "zenny")
  private Long zenny;

  @ColumnDefault("0")
  @Column(name = "research_points")
  private Long researchPoints;

  @ColumnDefault("0")
  @Column(name = "equipped_weapon_id")
  private Long equippedWeaponId;

  @ColumnDefault("0")
  @Column(name = "equipped_head_id")
  private Long equippedHeadId;

  @ColumnDefault("0")
  @Column(name = "equipped_chest_id")
  private Long equippedChestId;

  @ColumnDefault("0")
  @Column(name = "equipped_arm_id")
  private Long equippedArmId;

  @ColumnDefault("0")
  @Column(name = "equipped_waist_id")
  private Long equippedWaistId;

  @ColumnDefault("0")
  @Column(name = "equipped_leg_id")
  private Long equippedLegId;

  @ColumnDefault("0")
  @Column(name = "equipped_charm_id")
  private Long equippedCharmId;

  @ColumnDefault("0")
  @Column(name = "total_quests_completed")
  private Long totalQuestsCompleted;

  @ColumnDefault("0")
  @Column(name = "total_monsters_hunted")
  private Long totalMonstersHunted;

  @ColumnDefault("0")
  @Column(name = "total_play_seconds")
  private Long totalPlaySeconds;

  @CreatedDate
  @Column(name = "created_at")
  private Instant createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private Instant updatedAt;
}
