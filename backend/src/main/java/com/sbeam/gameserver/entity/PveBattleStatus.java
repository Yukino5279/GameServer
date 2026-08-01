package com.sbeam.gameserver.entity;

/**
 * @Description: 战斗状态
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 18:25
 * @Version: 1.0
 */
public enum PveBattleStatus {
    IN_PROGRESS,    //战斗中
    HUNTER_WON,     //赢
    HUNTER_LOST,    //输
    ABANDONED   //放弃
}