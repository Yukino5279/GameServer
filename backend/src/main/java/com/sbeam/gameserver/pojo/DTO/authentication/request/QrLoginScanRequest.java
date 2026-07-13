package com.sbeam.gameserver.pojo.DTO.authentication.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description:扫描未确认
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/26 17:30
 * @Version: 1.0
 */
@Data
public class QrLoginScanRequest {

    @NotBlank(message = "qrToken is required")
    private String qrToken;
}