package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.entity.HunterProfile;
import com.sbeam.gameserver.pojo.DTO.hunter.request.HunterCreateRequest;
import com.sbeam.gameserver.pojo.DTO.hunter.request.HunterDeleteRequest;
import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterCreateResponse;
import com.sbeam.gameserver.pojo.DTO.hunter.response.HunterSlotResponse;
import com.sbeam.gameserver.service.hunter.HunterAuthService;
import com.sbeam.gameserver.utils.GetPlayerIdUtils;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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

    //ハンタークリエート
    @PostMapping("/create")
    public HunterCreateResponse createHunter(@Valid @RequestBody HunterCreateRequest request){
        Long playerId = GetPlayerIdUtils.getCurrentPlayerId();
        HunterProfile hunter = hunterAuthService.createHunter(playerId,request);
        return new HunterCreateResponse("succes",
                                        hunter.getSlotId(),
                                        hunter.getHunterName(),
                                        hunter.getGender(),
                                        hunter.getAppearance(),
                                        hunter.getHunterRank());
    }

    //ハンターセレクト
    @GetMapping("/selectAll")
    public List<HunterSlotResponse> selectHunter(Authentication authentication) {
        //获取玩家id
        Long playerId=GetPlayerIdUtils.getCurrentPlayerId();
        //调用service，返回存档列表
        return hunterAuthService.selectHunter(playerId);

    }

    //ハンター削除
    @PostMapping("/delect")
    public String delectHunter(@Valid @RequestBody HunterDeleteRequest request) {
        Long playerId=GetPlayerIdUtils.getCurrentPlayerId();
        return hunterAuthService.deleteHunter(playerId,request);

    }
}