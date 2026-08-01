package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.pojo.DTO.pve.request.PveBattleAttackRequest;
import com.sbeam.gameserver.pojo.DTO.pve.request.PveBattleStartRequest;
import com.sbeam.gameserver.pojo.DTO.pve.response.PveBattleResponse;
import com.sbeam.gameserver.service.pve.PveBattleService;
import com.sbeam.gameserver.utils.GetPlayerIdUtils;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:　戦闘コントロール
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:43
 * @Version: 1.0
 */

@RestController
@Validated
@RequestMapping("/api/pve-battles")
public class PveBattleController {

    private final PveBattleService pveBattleService;

    public PveBattleController(PveBattleService pveBattleService) {
        this.pveBattleService = pveBattleService;
    }


    @PostMapping
    public PveBattleResponse startBattle(@Valid @RequestBody PveBattleStartRequest request) {
        return pveBattleService.startBattle(GetPlayerIdUtils.getCurrentPlayerId(), request);
    }

    @GetMapping("/{battleId}")
    public PveBattleResponse getBattle(@PathVariable String battleId) {
        return pveBattleService.getBattle(GetPlayerIdUtils.getCurrentPlayerId(), battleId);
    }

    @PostMapping("/{battleId}/attack")
    public PveBattleResponse attack(@PathVariable String battleId,
                                    @Valid @RequestBody PveBattleAttackRequest request) {
        return pveBattleService.attack(GetPlayerIdUtils.getCurrentPlayerId(), battleId, request);
    }

    @PostMapping("/{battleId}/abandon")
    public PveBattleResponse abandonBattle(@PathVariable String battleId) {
        return pveBattleService.abandonBattle(GetPlayerIdUtils.getCurrentPlayerId(), battleId);
    }
}
