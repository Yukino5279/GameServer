CREATE TABLE IF NOT EXISTS hunter_skills (
    hunter_skill_id BIGINT NOT NULL AUTO_INCREMENT,
    skill_id BIGINT NOT NULL,
    unlock_required TINYINT(1) NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (hunter_skill_id),
    CONSTRAINT uk_hunter_skill_catalog_skill UNIQUE (skill_id),
    CONSTRAINT fk_hunter_skill_catalog_skill
        FOREIGN KEY (skill_id) REFERENCES skills (skill_id)
);

CREATE TABLE IF NOT EXISTS hunter_unlocked_skills (
    hunter_unlocked_skill_id BIGINT NOT NULL AUTO_INCREMENT,
    hunter_id BIGINT NOT NULL,
    hunter_skill_id BIGINT NOT NULL,
    unlocked_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (hunter_unlocked_skill_id),
    CONSTRAINT uk_hunter_unlocked_skills_hunter_catalog
        UNIQUE (hunter_id, hunter_skill_id),
    CONSTRAINT fk_hunter_unlocked_skills_hunter
        FOREIGN KEY (hunter_id) REFERENCES hunter_profiles (hunter_id),
    CONSTRAINT fk_hunter_unlocked_skills_catalog
        FOREIGN KEY (hunter_skill_id) REFERENCES hunter_skills (hunter_skill_id)
);

INSERT INTO hunter_skills (skill_id, unlock_required, enabled)
SELECT skill_id, 0, 1
FROM skills
WHERE skill_code IN ('BASIC_ATTACK', 'CHARGED_ATTACK')
ON DUPLICATE KEY UPDATE
    unlock_required = VALUES(unlock_required),
    enabled = VALUES(enabled);
