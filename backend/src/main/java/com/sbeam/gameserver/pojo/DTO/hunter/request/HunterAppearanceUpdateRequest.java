package com.sbeam.gameserver.pojo.DTO.hunter.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @Description: 更新捏脸数据
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/26 17:31
 * @Version: 1.0
 */
public record HunterAppearanceUpdateRequest (
        @NotNull(message = "存档编号不能为空")
        @Min(value = 1, message = "存档编号只能是 1、2、3")
        @Max(value = 3, message = "存档编号只能是 1、2、3")
        Integer slotId,

        @NotBlank(message = "外观数据不能为空")
        String appearance
) {

}