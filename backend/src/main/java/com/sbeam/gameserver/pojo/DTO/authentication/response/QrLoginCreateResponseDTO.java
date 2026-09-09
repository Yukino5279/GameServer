package com.sbeam.gameserver.pojo.DTO.authentication.response;

import java.time.Instant;

/**
 * @Description:创建二维码响应(レスポンスを創建する)
 * record可以理解为 将传入进去的值全为final保证数据的不可变。
 * recordは、入力された値をすべてfinal保証データの不変と理解することができる。
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/25 19:45
 * @Version: 1.0
 */
public record QrLoginCreateResponseDTO (String qrToken, String qrContent, Instant expireAt, String pollToken) {

}
