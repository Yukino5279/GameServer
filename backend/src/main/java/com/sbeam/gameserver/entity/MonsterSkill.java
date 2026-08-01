package com.sbeam.gameserver.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "monster_skills",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_monster_skills_monster_skill",
                columnNames = {"monster_id", "skill_id"}
        )
)
public class MonsterSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "monster_skill_id", nullable = false)
    private Long id;

    @Column(name = "monster_id", nullable = false)
    private Long monsterId;

    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @Column(name = "weight", nullable = false)
    private Integer weight; //技能选择权重

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;
}
