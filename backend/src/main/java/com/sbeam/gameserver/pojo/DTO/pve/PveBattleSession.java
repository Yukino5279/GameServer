package com.sbeam.gameserver.pojo.DTO.pve;

import java.time.Instant;

/**
 * @Description: 战斗会话
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:26
 * @Version: 1.0
 */
public record PveBattleSession(String battleId, Long playerId, Long hunterId, Long monsterId,
                               String monsterCode, String monsterName, Long hunterMaxHp,
                               Long hunterCurrentHp, Long hunterAttack, Long hunterDefense,
                               Long monsterMaxHp, Long monsterCurrentHp, Long monsterAttack,
                               Long monsterDefense, Long experienceReward, Long goldReward,
                               Instant expiresAt) {
}
