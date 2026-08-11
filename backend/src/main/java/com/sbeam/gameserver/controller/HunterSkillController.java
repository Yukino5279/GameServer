package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterSkillLoadoutResponse;
import com.sbeam.gameserver.service.hunter.HunterSkillQueryService;
import com.sbeam.gameserver.utils.GetPlayerIdUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/**
 * @Description: 猎人技能读取？
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/08/10 20:43
 * @Version: 1.0
 */

@RestController
@Validated
@RequestMapping("/api/hunter-skills")
public class HunterSkillController {

    private final HunterSkillQueryService hunterSkillQueryService;

    public HunterSkillController(HunterSkillQueryService hunterSkillQueryService) {
        this.hunterSkillQueryService = hunterSkillQueryService;
    }

    @GetMapping
    public HunterSkillLoadoutResponse getSkillLoadout(
            @RequestParam
            @Min(value = 1, message = "存档编号只能是 1、2、3")
            @Max(value = 3, message = "存档编号只能是 1、2、3") Integer slotId) {
        return hunterSkillQueryService.getSkillLoadout(GetPlayerIdUtils.getCurrentPlayerId(), slotId);
    }
}