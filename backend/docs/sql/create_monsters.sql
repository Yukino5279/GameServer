CREATE TABLE IF NOT EXISTS monsters (
    monster_id BIGINT NOT NULL AUTO_INCREMENT,
    monster_code VARCHAR(64) NOT NULL,
    monster_name VARCHAR(100) NOT NULL,
    level INT NOT NULL,
    max_hp BIGINT NOT NULL,
    attack BIGINT NOT NULL,
    defense BIGINT NOT NULL,
    experience_reward BIGINT NOT NULL,
    gold_reward BIGINT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    PRIMARY KEY (monster_id),
    CONSTRAINT uk_monsters_monster_code UNIQUE (monster_code),
    CONSTRAINT chk_monsters_level CHECK (level >= 1),
    CONSTRAINT chk_monsters_max_hp CHECK (max_hp >= 1),
    CONSTRAINT chk_monsters_attack CHECK (attack >= 0),
    CONSTRAINT chk_monsters_defense CHECK (defense >= 0),
    CONSTRAINT chk_monsters_experience_reward CHECK (experience_reward >= 0),
    CONSTRAINT chk_monsters_gold_reward CHECK (gold_reward >= 0)
);

INSERT INTO monsters (
    monster_code,
    monster_name,
    level,
    max_hp,
    attack,
    defense,
    experience_reward,
    gold_reward,
    enabled
)
VALUES
    ('FOREST_SLIME', '森林史莱姆', 1, 50, 8, 2, 10, 5, 1),
    ('CAVE_WOLF', '洞穴狼', 3, 120, 18, 5, 25, 12, 1),
    ('ANCIENT_GOLEM', '远古石魔像', 10, 1000, 60, 35, 250, 100, 1)
ON DUPLICATE KEY UPDATE
    monster_name = VALUES(monster_name),
    level = VALUES(level),
    max_hp = VALUES(max_hp),
    attack = VALUES(attack),
    defense = VALUES(defense),
    experience_reward = VALUES(experience_reward),
    gold_reward = VALUES(gold_reward),
    enabled = VALUES(enabled);
