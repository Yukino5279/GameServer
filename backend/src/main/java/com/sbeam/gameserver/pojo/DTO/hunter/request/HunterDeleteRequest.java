package com.sbeam.gameserver.pojo.DTO.hunter.request;

import jakarta.validation.constraints.*;

/**
 * @Description: ハンター削除
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/16 18:01
 * @Version: 1.0
 */
public record HunterDeleteRequest (
        @NotNull(message = "存档编号不能为空")
        @Min(value = 1, message = "存档编号只能是 1、2、3")
        @Max(value = 3, message = "存档编号只能是 1、2、3")
        Integer slotId
){

}