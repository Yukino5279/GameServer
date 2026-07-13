package com.sbeam.gameserver.pojo.DTO.hunter.request;

import jakarta.validation.constraints.*;

/**
 * @Description:ハンタークリエートリクエスト
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/12 22:50
 * @Version: 1.0
 */


public record HunterCreateRequest(@NotNull(message = "存档编号不能为空")
                                  @Min(value = 1, message = "存档编号只能是 1, 2, 3")
                                  @Max(value = 3, message = "存档编号只能是 1, 2, 3")
                                  Integer slotId,

                                  @NotBlank(message = "猎人名称不能为空")
                                  @Size(min = 1, max = 20, message = "猎人名字长度必须在 1-20 字符之间")
                                  String hunterName,

                                  @NotNull(message = "性别不能为空")
                                  @Min(value = 0, message = "性别枚举错误")
                                  @Max(value = 1, message = "性别枚举错误")
                                  Integer gender,

                                  // JSON 字符串，前端传过来的捏脸数据
                                  @NotBlank(message = "外观数据不能为空")
                                  String appearance) {

}