CREATE TABLE IF NOT EXISTS skills (
    skill_id BIGINT NOT NULL AUTO_INCREMENT,
    skill_code VARCHAR(64) NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    damage_multiplier DECIMAL(10, 4) NOT NULL,
    stamina_cost BIGINT NOT NULL DEFAULT 0,
    cooldown_ms BIGINT NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    PRIMARY KEY (skill_id),
    CONSTRAINT uk_skills_skill_code UNIQUE (skill_code),
    CONSTRAINT chk_skills_damage_multiplier CHECK (damage_multiplier > 0),
    CONSTRAINT chk_skills_stamina_cost CHECK (stamina_cost >= 0),
    CONSTRAINT chk_skills_cooldown_ms CHECK (cooldown_ms >= 0)
);

INSERT INTO skills (
    skill_code,
    skill_name,
    damage_multiplier,
    stamina_cost,
    cooldown_ms,
    enabled
)
VALUES
    ('BASIC_ATTACK', '普通攻击', 1.0000, 0, 0, 1),
    ('CHARGED_ATTACK', '蓄力攻击', 1.3000, 15, 900, 1),
    ('HEAVY_SLASH', '重斩', 1.5000, 20, 1500, 1),
    ('MONSTER_CLAW', '怪物爪击', 1.2000, 0, 1200, 1)
ON DUPLICATE KEY UPDATE
    skill_name = VALUES(skill_name),
    damage_multiplier = VALUES(damage_multiplier),
    stamina_cost = VALUES(stamina_cost),
    cooldown_ms = VALUES(cooldown_ms),
    enabled = VALUES(enabled);
