package com.sbeam.gameserver.pojo.DTO.battle.response;

/**
 * @Description: 返回处理后状态（レスポンス）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/27 19:01
 * @Version: 1.0
 */

public record BattleResponse(
        String attackerId,
        String targetId,
        Long skillId,
        String skillCode,
        long damage,
        long targetCurrentHp,
        boolean targetDead
) {
}