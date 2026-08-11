package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.pojo.DTO.monster.response.MonsterResponse;
import com.sbeam.gameserver.service.monster.MonsterService;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * @Description:  怪物模板
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/30 14:03
 * @Version: 1.0
 */

@RestController
@RequestMapping("/api/monsters")
public class MonsterController {

    private final MonsterService monsterService;

    public MonsterController(MonsterService monsterService) {
        this.monsterService = monsterService;
    }


    @GetMapping//查询所有怪物
    public List<MonsterResponse> listEnabledMonsters() {
        return monsterService.listEnabledMonsters();
    }

    @GetMapping("/{monsterId}")//查询单个怪物，需要ID
    public MonsterResponse getEnabledMonster(@PathVariable @Positive Long monsterId) {
        return monsterService.getEnabledMonster(monsterId);
    }


}