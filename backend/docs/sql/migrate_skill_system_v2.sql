-- MySQL 8.0+
-- 执行前请备份数据库。本脚本保留 hunter_skills_legacy 与
-- equipment_skills_legacy，确认迁移结果后再由运维人员另行删除。

DROP PROCEDURE IF EXISTS migrate_skill_system_v2;

DELIMITER $$

CREATE PROCEDURE migrate_skill_system_v2()
BEGIN
    DECLARE current_schema_name VARCHAR(64);
    DECLARE table_exists INT DEFAULT 0;
    DECLARE legacy_table_exists INT DEFAULT 0;
    DECLARE legacy_column_exists INT DEFAULT 0;
    DECLARE access_column_exists INT DEFAULT 0;
    DECLARE constraint_exists INT DEFAULT 0;
    DECLARE legacy_unlock_count BIGINT DEFAULT 0;
    DECLARE migrated_unlock_count BIGINT DEFAULT 0;
    DECLARE legacy_move_count BIGINT DEFAULT 0;
    DECLARE migrated_move_count BIGINT DEFAULT 0;

    SET current_schema_name = DATABASE();

    SELECT COUNT(*) INTO table_exists
    FROM information_schema.TABLES
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'hunter_skills';

    SELECT COUNT(*) INTO legacy_column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'hunter_skills'
      AND COLUMN_NAME = 'hunter_id';

    IF table_exists = 1 AND legacy_column_exists = 1 THEN
        SELECT COUNT(*) INTO legacy_table_exists
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = current_schema_name
          AND TABLE_NAME = 'hunter_skills_legacy';

        IF legacy_table_exists = 1 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'hunter_skills 与 hunter_skills_legacy 同时包含旧数据，请人工合并后重试';
        END IF;

        RENAME TABLE hunter_skills TO hunter_skills_legacy;
    END IF;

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

    SELECT COUNT(*) INTO legacy_table_exists
    FROM information_schema.TABLES
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'hunter_skills_legacy';

    IF legacy_table_exists = 1 THEN
        INSERT INTO hunter_skills (skill_id, unlock_required, enabled)
        SELECT DISTINCT skill_id, 1, 1
        FROM hunter_skills_legacy
        ON DUPLICATE KEY UPDATE skill_id = VALUES(skill_id);
    END IF;

    SELECT COUNT(*) INTO access_column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'skills'
      AND COLUMN_NAME = 'hunter_access_type';

    IF access_column_exists = 1 THEN
        SET @catalog_sql = '
            INSERT INTO hunter_skills (skill_id, unlock_required, enabled)
            SELECT skill_id,
                   CASE WHEN hunter_access_type = ''UNIVERSAL'' THEN 0 ELSE 1 END,
                   1
            FROM skills
            WHERE hunter_access_type IN (''UNIVERSAL'', ''INNATE'')
            ON DUPLICATE KEY UPDATE
                unlock_required = VALUES(unlock_required)';
        PREPARE catalog_statement FROM @catalog_sql;
        EXECUTE catalog_statement;
        DEALLOCATE PREPARE catalog_statement;
    END IF;

    IF legacy_table_exists = 1 THEN
        INSERT INTO hunter_unlocked_skills (hunter_id, hunter_skill_id, unlocked_at)
        SELECT legacy.hunter_id, catalog.hunter_skill_id, CURRENT_TIMESTAMP(6)
        FROM hunter_skills_legacy legacy
        JOIN hunter_skills catalog ON catalog.skill_id = legacy.skill_id
        ON DUPLICATE KEY UPDATE hunter_id = VALUES(hunter_id);

        SELECT COUNT(*) INTO legacy_unlock_count
        FROM (
            SELECT hunter_id, skill_id
            FROM hunter_skills_legacy
            GROUP BY hunter_id, skill_id
        ) legacy_unlocks;

        SELECT COUNT(*) INTO migrated_unlock_count
        FROM (
            SELECT unlocked.hunter_id, catalog.skill_id
            FROM hunter_unlocked_skills unlocked
            JOIN hunter_skills catalog
              ON catalog.hunter_skill_id = unlocked.hunter_skill_id
            JOIN hunter_skills_legacy legacy
              ON legacy.hunter_id = unlocked.hunter_id
             AND legacy.skill_id = catalog.skill_id
            GROUP BY unlocked.hunter_id, catalog.skill_id
        ) migrated_unlocks;

        IF migrated_unlock_count < legacy_unlock_count THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'hunter skill unlock migration verification failed';
        END IF;
    END IF;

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

    SELECT COUNT(*) INTO table_exists
    FROM information_schema.TABLES
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'equipment_skills';

    IF table_exists = 1 THEN
        SELECT COUNT(*) INTO legacy_table_exists
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = current_schema_name
          AND TABLE_NAME = 'equipment_skills_legacy';

        IF legacy_table_exists = 1 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'equipment_skills 与 equipment_skills_legacy 同时存在，请人工合并后重试';
        END IF;

        RENAME TABLE equipment_skills TO equipment_skills_legacy;
    END IF;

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

    SELECT COUNT(*) INTO legacy_table_exists
    FROM information_schema.TABLES
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'equipment_skills_legacy';

    IF legacy_table_exists = 1 THEN
        INSERT INTO equipment_moves (
            equipment_id,
            skill_id,
            input_command,
            unlock_required,
            previous_move_id,
            input_window_ms,
            enabled
        )
        SELECT legacy.equipment_id,
               legacy.skill_id,
               CASE
                   WHEN skills.skill_code LIKE '%BLOCK%' THEN 'BLOCK'
                   WHEN skills.skill_code LIKE '%HEAVY%'
                     OR skills.skill_code LIKE '%CHARGED%' THEN 'HEAVY_ATTACK'
                   WHEN skills.skill_code LIKE '%BASIC%'
                     OR skills.skill_code LIKE '%LIGHT%' THEN 'LIGHT_ATTACK'
                   ELSE 'SPECIAL_ATTACK'
               END,
               0,
               NULL,
               NULL,
               legacy.enabled
        FROM equipment_skills_legacy legacy
        JOIN skills ON skills.skill_id = legacy.skill_id
        ON DUPLICATE KEY UPDATE enabled = VALUES(enabled);

        SELECT COUNT(*) INTO legacy_move_count
        FROM (
            SELECT equipment_id, skill_id
            FROM equipment_skills_legacy
            GROUP BY equipment_id, skill_id
        ) legacy_moves;

        SELECT COUNT(*) INTO migrated_move_count
        FROM (
            SELECT moves.equipment_id, moves.skill_id
            FROM equipment_moves moves
            JOIN equipment_skills_legacy legacy
              ON legacy.equipment_id = moves.equipment_id
             AND legacy.skill_id = moves.skill_id
            GROUP BY moves.equipment_id, moves.skill_id
        ) migrated_moves;

        IF migrated_move_count < legacy_move_count THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'equipment move migration verification failed';
        END IF;
    END IF;

    SELECT COUNT(*) INTO constraint_exists
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = current_schema_name
      AND TABLE_NAME = 'skills'
      AND CONSTRAINT_NAME = 'chk_skills_usable_by';
    IF constraint_exists = 1 THEN
        ALTER TABLE skills DROP CHECK chk_skills_usable_by;
    END IF;

    SELECT COUNT(*) INTO constraint_exists
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = current_schema_name
      AND TABLE_NAME = 'skills'
      AND CONSTRAINT_NAME = 'chk_skills_hunter_access_type';
    IF constraint_exists = 1 THEN
        ALTER TABLE skills DROP CHECK chk_skills_hunter_access_type;
    END IF;

    SELECT COUNT(*) INTO access_column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'skills'
      AND COLUMN_NAME = 'usable_by';
    IF access_column_exists = 1 THEN
        ALTER TABLE skills DROP COLUMN usable_by;
    END IF;

    SELECT COUNT(*) INTO access_column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = current_schema_name
      AND TABLE_NAME = 'skills'
      AND COLUMN_NAME = 'hunter_access_type';
    IF access_column_exists = 1 THEN
        ALTER TABLE skills DROP COLUMN hunter_access_type;
    END IF;
END$$

DELIMITER ;

CALL migrate_skill_system_v2();
DROP PROCEDURE migrate_skill_system_v2;
