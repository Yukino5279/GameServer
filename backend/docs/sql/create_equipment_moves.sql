CREATE TABLE IF NOT EXISTS equipments (
    equipment_id BIGINT NOT NULL AUTO_INCREMENT,
    equipment_code VARCHAR(64) NOT NULL,
    equipment_name VARCHAR(100) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (equipment_id),
    CONSTRAINT uk_equipments_code UNIQUE (equipment_code)
);

CREATE TABLE IF NOT EXISTS hunter_equipments (
    hunter_equipment_id BIGINT NOT NULL AUTO_INCREMENT,
    hunter_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    equipped TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (hunter_equipment_id),
    CONSTRAINT uk_hunter_equipments_hunter_equipment UNIQUE (hunter_id, equipment_id),
    CONSTRAINT fk_hunter_equipments_hunter
        FOREIGN KEY (hunter_id) REFERENCES hunter_profiles (hunter_id),
    CONSTRAINT fk_hunter_equipments_equipment
        FOREIGN KEY (equipment_id) REFERENCES equipments (equipment_id)
);

CREATE TABLE IF NOT EXISTS equipment_moves (
    equipment_move_id BIGINT NOT NULL AUTO_INCREMENT,
    equipment_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    input_command VARCHAR(64) NOT NULL,
    unlock_required TINYINT(1) NOT NULL DEFAULT 0,
    previous_move_id BIGINT NULL,
    input_window_ms BIGINT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (equipment_move_id),
    CONSTRAINT uk_equipment_moves_equipment_skill_command
        UNIQUE (equipment_id, skill_id, input_command),
    CONSTRAINT fk_equipment_moves_equipment
        FOREIGN KEY (equipment_id) REFERENCES equipments (equipment_id),
    CONSTRAINT fk_equipment_moves_skill
        FOREIGN KEY (skill_id) REFERENCES skills (skill_id),
    CONSTRAINT fk_equipment_moves_previous
        FOREIGN KEY (previous_move_id) REFERENCES equipment_moves (equipment_move_id),
    CONSTRAINT chk_equipment_moves_input_window
        CHECK (input_window_ms IS NULL OR input_window_ms > 0)
);

CREATE TABLE IF NOT EXISTS hunter_unlocked_equipment_moves (
    hunter_unlocked_equipment_move_id BIGINT NOT NULL AUTO_INCREMENT,
    hunter_id BIGINT NOT NULL,
    equipment_move_id BIGINT NOT NULL,
    unlocked_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (hunter_unlocked_equipment_move_id),
    CONSTRAINT uk_hunter_unlocked_equipment_moves_hunter_move
        UNIQUE (hunter_id, equipment_move_id),
    CONSTRAINT fk_hunter_unlocked_equipment_moves_hunter
        FOREIGN KEY (hunter_id) REFERENCES hunter_profiles (hunter_id),
    CONSTRAINT fk_hunter_unlocked_equipment_moves_move
        FOREIGN KEY (equipment_move_id) REFERENCES equipment_moves (equipment_move_id)
);

INSERT INTO equipments (equipment_code, equipment_name, enabled)
VALUES ('IRON_GREATSWORD', '铁制大剑', 1)
ON DUPLICATE KEY UPDATE
    equipment_name = VALUES(equipment_name),
    enabled = VALUES(enabled);

INSERT INTO equipment_moves (
    equipment_id,
    skill_id,
    input_command,
    unlock_required,
    previous_move_id,
    input_window_ms,
    enabled
)
SELECT equipments.equipment_id, skills.skill_id, 'HEAVY_ATTACK', 0, NULL, NULL, 1
FROM equipments
JOIN skills ON skills.skill_code = 'HEAVY_SLASH'
WHERE equipments.equipment_code = 'IRON_GREATSWORD'
ON DUPLICATE KEY UPDATE
    unlock_required = VALUES(unlock_required),
    enabled = VALUES(enabled);

-- Demo：将 1 替换为实际 hunter_id。
-- INSERT INTO hunter_equipments (hunter_id, equipment_id, equipped)
-- SELECT 1, equipment_id, 1 FROM equipments WHERE equipment_code = 'IRON_GREATSWORD'
-- ON DUPLICATE KEY UPDATE equipped = VALUES(equipped);
