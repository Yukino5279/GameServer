package com.sbeam.gameserver.service.hunter;

import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.hunter.request.HunterCreateRequest;
import org.springframework.stereotype.Service;
import com.sbeam.gameserver.entity.HunterAttribute;
import com.sbeam.gameserver.entity.HunterProfile;
import com.sbeam.gameserver.repository.HunterAttributeRepository;
import com.sbeam.gameserver.repository.HunterProfileRepository;
import com.sbeam.gameserver.repository.PlayerRepository;
import org.springframework.transaction.annotation.Transactional;


/**
 * @Description:ハンター　サービス
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/12 23:03
 * @Version: 1.0
 */



@Service
public class HunterAuthService {

    private final PlayerRepository playerRepository;
    private final HunterProfileRepository profileRepository;
    private final HunterAttributeRepository attributeRepository;

    public HunterAuthService(PlayerRepository playerRepository,
                         HunterProfileRepository profileRepository,
                         HunterAttributeRepository attributeRepository) {
        this.playerRepository = playerRepository;
        this.profileRepository = profileRepository;
        this.attributeRepository = attributeRepository;
    }


    @Transactional
    public HunterProfile createHunter(Long playerId, HunterCreateRequest request) {
        // 1. 验证玩家是否存在
        if (!playerRepository.existsById(playerId)) {
            throw new BusinessException("玩家不存在");
        }

        // 2. 检查该存档编号是否已被该玩家使用
        if (profileRepository.existsByPlayerIdAndSlotId(playerId, request.slotId())) {
            throw new BusinessException("该存档编号已存在");
        }

        // 3. 创建猎人档案
        HunterProfile profile = new HunterProfile();
        profile.setPlayerId(playerId);
        profile.setSlotId(request.slotId());
        profile.setHunterName(request.hunterName());
        profile.setGender(request.gender());
        profile.setAppearance(request.appearance());
        profile.setHunterRank(1L);   // 新猎人初始等级为1
        HunterProfile savedProfile = profileRepository.save(profile);

        // 4. 初始化猎人属性（默认值）
        HunterAttribute attribute = new HunterAttribute();
        attribute.setHunterProfile(savedProfile);
        attribute.setMaxHp(100L);
        attribute.setCurrentHp(100L);      // 当前HP

        attribute.setAttack(10L);
        attribute.setDefense(5L);

        attribute.setStamina(100L);        // 初始耐力
        attribute.setDemonGauge(0L);       // 初始魔人槽
        attributeRepository.save(attribute);

        return savedProfile;   // 返回存档，前端拿到的就是带 id 和 level 的对象
    }
}