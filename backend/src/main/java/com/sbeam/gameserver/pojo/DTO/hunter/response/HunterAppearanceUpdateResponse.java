package com.sbeam.gameserver.pojo.DTO.hunter.response;

/**
 * @Description:
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/26 17:34
 * @Version: 1.0
 */
public record HunterAppearanceUpdateResponse(
        String message,
        Integer slotId,
        String appearance
) {
}