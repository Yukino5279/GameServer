package com.sbeam.gameserver.pojo.DTO.authentication.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description: 轮询二维码状态:已扫描？已确认？(QRコードの状態はどう？)
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/25 19:41
 * @Version: 1.0
 */
@Data
public class QrLoginPollRequest {

    @NotBlank(message = "qrToken is required")
    private String qrToken;

    @NotBlank(message = "pollToken is required")
    private String pollToken;
}
