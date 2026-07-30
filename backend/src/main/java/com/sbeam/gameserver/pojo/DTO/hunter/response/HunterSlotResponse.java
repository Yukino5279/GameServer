package com.sbeam.gameserver.pojo.DTO.hunter.response;

/**
 * @Description:　查存档/アーカイブのデータ
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/16 15:47
 * @Version: 1.0
 */
public record HunterSlotResponse(Integer slotId,
                                 //当前位置是否有存档，方便前端输出
                                 Boolean hasHunter,
                                 String hunterName,
                                 Integer gender,
                                 String appearance,
                                 Long hunterRank,
                                 Long gold) {

}