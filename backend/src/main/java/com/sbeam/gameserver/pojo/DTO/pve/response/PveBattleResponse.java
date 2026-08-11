package com.sbeam.gameserver.pojo.DTO.pve.response;

import com.sbeam.gameserver.entity.PveBattleStatus;

/**
 * @Description:  PVEレスポンス
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:31
 * @Version: 1.0
 */
public record PveBattleResponse(
        String battleId,
        Long hunterId,
        Long monsterId,
        String monsterCode,
        String monsterName,
        Long hunterCurrentHp,
        Long hunterMaxHp,
        Long monsterCurrentHp,
        Long monsterMaxHp,
        PveBattleStatus status, //攻击后战斗的状态（结束[玩家胜/输]/继续/超时/玩家逃跑[仇恨值还没做]）
        Long hunterSkillId,
        Long hunterEquipmentMoveId,
        Long monsterSkillId,
        Long hunterDamage,
        Long monsterDamage,
        Long experienceReward,
        Long goldReward
) {
}
