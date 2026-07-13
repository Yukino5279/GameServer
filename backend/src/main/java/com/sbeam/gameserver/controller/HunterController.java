package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.entity.HunterProfile;
import com.sbeam.gameserver.pojo.DTO.hunter.request.HunterCreateRequest;
import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterCreateResponse;
import com.sbeam.gameserver.service.hunter.HunterAuthService;
import com.sbeam.gameserver.utils.PlayerIdGetUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Description:猎人控制层/ハンターコントロール
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/12 22:42
 * @Version: 1.0
 */

@RestController
@RequestMapping("/api/hunter")
public class HunterController {

    private final HunterAuthService hunterAuthService;

    public HunterController(HunterAuthService hunterAuthService) {
        this.hunterAuthService = hunterAuthService;
    }

    @PostMapping("/create")
    public HunterCreateResponse createHunter(@Valid @RequestBody HunterCreateRequest request){
        Long playerId = PlayerIdGetUtils.getCurrentPlayerId();
        HunterProfile hunter = hunterAuthService.createHunter(playerId,request);
        return new HunterCreateResponse("succes",
                                        hunter.getSlotId(),
                                        hunter.getHunterName(),
                                        hunter.getGender(),
                                        hunter.getAppearance(),
                                        hunter.getHunterRank());


    }

}