package com.sbeam.gameserver.pojo.DTO.authentication.response;

import java.time.Instant;

/**
 * @Description: 返回给PC端的响应（レスポンスをPCに戻る）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/25 19:58
 * @Version: 1.0
 */
public record QrLoginPollResponseDTO (String status,
                                      PlayerResponseDTO player,
                                      String accessToken,
                                      Instant accessTokenExpireAt,
                                      String refreshToken,
                                      Instant refreshTokenExpireAt){

}