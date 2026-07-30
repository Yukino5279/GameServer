package com.sbeam.gameserver.pojo.DTO.monster.response;

/**
 * @Description:返回怪物数据
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/30 14:09
 * @Version: 1.0
 */
public record MonsterResponse(
        Long monsterId,
        String monsterCode,
        String monsterName,
        Integer level,
        Long maxHp,
        Long attack,
        Long defense,
        Long experienceReward,
        Long goldReward
) {
}