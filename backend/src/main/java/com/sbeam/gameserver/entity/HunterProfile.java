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
@Table(
        name = "hunter_profiles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_hunter_profiles_player_slot",
                columnNames = {"player_id", "slot_id"}
        )
)       //添加唯一约束，值为playerid和slotid，防止高并发时出现同个存档位出现两个猎人数据。
@EntityListeners(AuditingEntityListener.class)
public class HunterProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //PK
    @Column(name = "hunter_id", nullable = false)
    private Long hunterId;

    @OneToOne(mappedBy = "hunterProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private HunterAttribute hunterAttribute;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @NotNull
    @Column(name = "slot_id", nullable = false)
    private Integer slotId;

    @Size(max = 20)
    @NotNull
    @Column(name = "hunter_name", nullable = false)
    private String hunterName;

    @Column(name = "gender")
    private Integer gender;

    @Column(name = "appearance")
    private String appearance;

    @Column(name = "hunter_rank")
    private Long hunterRank;

    @Column(name = "hunter_rank_exp")
    private Long hunterRankExp;

    @Column(name = "gold")
    private Long gold;

    @CreatedDate // 自动填充创建时间
    @Column(name = "created_at")
    private Instant createdAt;

    @LastModifiedDate // 自动填充更新时间
    @Column(name = "updated_at")
    private Instant updatedAt;

}
