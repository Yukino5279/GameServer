package com.sbeam.gameserver.service.battle;

/**
 * @Description: 战斗服务内部解析
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/11 18:28
 * @Version: 1.0
 */

public record ResolvedHunterSkill(
        Long skillId,
        Long equipmentMoveId
) {
}