package com.sbeam.gameserver.pojo.DTO.hunter.response;

/**
 * @Description: ハンタークリエートリスポンス
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/12 23:27
 * @Version: 1.0
 */
public record HunterCreateResponse(String message,
                                   Integer slotId,
                                   String hunterName,
                                   Integer gender,
                                   String appearance,
                                   Long hunterRank) {


}