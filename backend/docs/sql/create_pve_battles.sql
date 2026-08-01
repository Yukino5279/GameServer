CREATE TABLE pve_battles (
    battle_id BIGINT NOT NULL AUTO_INCREMENT,
    player_id BIGINT NOT NULL,
    hunter_id BIGINT NOT NULL,
    monster_id BIGINT NOT NULL,
    monster_code VARCHAR(64) NOT NULL,
    monster_name VARCHAR(100) NOT NULL,
    hunter_max_hp BIGINT NOT NULL,
    hunter_current_hp BIGINT NOT NULL,
    hunter_attack BIGINT NOT NULL,
    hunter_defense BIGINT NOT NULL,
    monster_max_hp BIGINT NOT NULL,
    monster_current_hp BIGINT NOT NULL,
    monster_attack BIGINT NOT NULL,
    monster_defense BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    PRIMARY KEY (battle_id),
    CONSTRAINT fk_pve_battles_player FOREIGN KEY (player_id) REFERENCES players (player_id),
    CONSTRAINT fk_pve_battles_hunter FOREIGN KEY (hunter_id) REFERENCES hunter_profiles (hunter_id),
    CONSTRAINT fk_pve_battles_monster FOREIGN KEY (monster_id) REFERENCES monsters (monster_id),
    CONSTRAINT chk_pve_battles_status CHECK (status IN ('IN_PROGRESS', 'HUNTER_WON', 'HUNTER_LOST', 'ABANDONED')),
    CONSTRAINT chk_pve_battles_hunter_hp CHECK (hunter_current_hp >= 0 AND hunter_max_hp >= 1),
    CONSTRAINT chk_pve_battles_monster_hp CHECK (monster_current_hp >= 0 AND monster_max_hp >= 1)
);

CREATE INDEX idx_pve_battles_player_id ON pve_battles (player_id);
CREATE INDEX idx_pve_battles_hunter_status ON pve_battles (hunter_id, status);
