ALTER TABLE monsters
    DROP FOREIGN KEY fk_monsters_attack_skill,
    DROP COLUMN attack_skill_id;

ALTER TABLE pve_battles
    DROP FOREIGN KEY fk_pve_battles_monster_skill,
    DROP COLUMN monster_attack_skill_id;
