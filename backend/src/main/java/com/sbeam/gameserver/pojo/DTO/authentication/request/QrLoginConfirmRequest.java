package com.sbeam.gameserver.pojo.DTO.authentication.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description: 确认二维码请求（QRコードを確認する）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/25 17:43
 * @Version: 1.0
 */

@Data
public class QrLoginConfirmRequest {

    @NotBlank(message = "qrToken is required")
    private String qrToken;
}