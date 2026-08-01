CREATE TABLE IF NOT EXISTS monster_skills (
    monster_skill_id BIGINT NOT NULL AUTO_INCREMENT,
    monster_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    weight INT NOT NULL DEFAULT 1,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (monster_skill_id),
    CONSTRAINT uk_monster_skills_monster_skill UNIQUE (monster_id, skill_id),
    CONSTRAINT fk_monster_skills_monster FOREIGN KEY (monster_id) REFERENCES monsters (monster_id),
    CONSTRAINT fk_monster_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (skill_id),
    CONSTRAINT chk_monster_skills_weight CHECK (weight > 0)
);

INSERT INTO monster_skills (monster_id, skill_id, weight, enabled)
SELECT monsters.monster_id, skills.skill_id, 100, 1
FROM monsters
JOIN skills ON skills.skill_code = 'MONSTER_CLAW'
WHERE monsters.monster_code IN ('FOREST_SLIME', 'CAVE_WOLF')
ON DUPLICATE KEY UPDATE weight = VALUES(weight), enabled = VALUES(enabled);

INSERT INTO monster_skills (monster_id, skill_id, weight, enabled)
SELECT monsters.monster_id, skills.skill_id, 70, 1
FROM monsters
JOIN skills ON skills.skill_code = 'HEAVY_SLASH'
WHERE monsters.monster_code = 'ANCIENT_GOLEM'
ON DUPLICATE KEY UPDATE weight = VALUES(weight), enabled = VALUES(enabled);

INSERT INTO monster_skills (monster_id, skill_id, weight, enabled)
SELECT monsters.monster_id, skills.skill_id, 30, 1
FROM monsters
JOIN skills ON skills.skill_code = 'MONSTER_CLAW'
WHERE monsters.monster_code = 'ANCIENT_GOLEM'
ON DUPLICATE KEY UPDATE weight = VALUES(weight), enabled = VALUES(enabled);
