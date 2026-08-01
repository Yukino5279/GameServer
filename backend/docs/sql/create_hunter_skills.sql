CREATE TABLE IF NOT EXISTS hunter_skills (
    hunter_skill_id BIGINT NOT NULL AUTO_INCREMENT,
    hunter_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (hunter_skill_id),
    CONSTRAINT uk_hunter_skills_hunter_skill UNIQUE (hunter_id, skill_id),
    CONSTRAINT fk_hunter_skills_hunter FOREIGN KEY (hunter_id) REFERENCES hunter_profiles (hunter_id),
    CONSTRAINT fk_hunter_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (skill_id)
);

INSERT INTO hunter_skills (hunter_id, skill_id, enabled)
SELECT hunter_profiles.hunter_id, skills.skill_id, 1
FROM hunter_profiles
JOIN skills ON skills.skill_code = 'BASIC_ATTACK' AND skills.enabled = 1
ON DUPLICATE KEY UPDATE enabled = VALUES(enabled);
