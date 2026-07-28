package com.sbeam.gameserver.battle;

/**
 * @Description:让battleEngine只处理数学结算，实现职责隔离。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/28 18:51
 * @Version: 1.0
 */

public record BattleCalculation(
        long damage,
        long targetCurrentHp,
        boolean targetDead
) {
}