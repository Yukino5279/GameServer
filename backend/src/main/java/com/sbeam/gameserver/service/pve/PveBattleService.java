package com.sbeam.gameserver.service.pve;

import com.sbeam.gameserver.battle.Combatant;
import com.sbeam.gameserver.entity.HunterAttribute;
import com.sbeam.gameserver.entity.HunterProfile;
import com.sbeam.gameserver.entity.Monster;
import com.sbeam.gameserver.entity.PveBattleStatus;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.battle.request.BattleRequest;
import com.sbeam.gameserver.pojo.DTO.battle.response.BattleResponse;
import com.sbeam.gameserver.pojo.DTO.pve.PveBattleSession;
import com.sbeam.gameserver.pojo.DTO.pve.request.PveBattleAttackRequest;
import com.sbeam.gameserver.pojo.DTO.pve.request.PveBattleStartRequest;
import com.sbeam.gameserver.pojo.DTO.pve.response.PveBattleResponse;
import com.sbeam.gameserver.repository.HunterAttributeRepository;
import com.sbeam.gameserver.repository.HunterProfileRepository;
import com.sbeam.gameserver.service.battle.BattleService;
import com.sbeam.gameserver.service.battle.HunterCombatSkillResolver;
import com.sbeam.gameserver.service.battle.ResolvedHunterSkill;
import com.sbeam.gameserver.service.monster.MonsterAiService;
import com.sbeam.gameserver.service.monster.MonsterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * @Description:戦闘サーバー（战斗业务编排层）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:40
 * @Version: 1.0
 */

@Service
public class PveBattleService {

    private static final Duration BATTLE_DURATION = Duration.ofMinutes(50);

    private final HunterProfileRepository hunterProfileRepository;
    private final HunterAttributeRepository hunterAttributeRepository;
    private final MonsterService monsterService;
    private final MonsterAiService monsterAiService;
    private final HunterCombatSkillResolver hunterCombatSkillResolver;
    private final BattleService battleService;
    private final PveBattleSessionService sessionService;

    public PveBattleService(HunterProfileRepository hunterProfileRepository,
                            HunterAttributeRepository hunterAttributeRepository,
                            MonsterService monsterService,
                            MonsterAiService monsterAiService,
                            HunterCombatSkillResolver hunterCombatSkillResolver,
                            BattleService battleService,
                            PveBattleSessionService sessionService) {
        this.hunterProfileRepository = hunterProfileRepository;
        this.hunterAttributeRepository = hunterAttributeRepository;
        this.monsterService = monsterService;
        this.monsterAiService = monsterAiService;
        this.hunterCombatSkillResolver = hunterCombatSkillResolver;
        this.battleService = battleService;
        this.sessionService = sessionService;
    }

    @Transactional(readOnly = true)
    public PveBattleResponse startBattle(Long playerId, PveBattleStartRequest request) {
        HunterProfile hunter = hunterProfileRepository.findByPlayerIdAndSlotId(playerId, request.slotId())
                .orElseThrow(() -> new BusinessException("猎人存档不存在"));
        HunterAttribute attribute = hunterAttributeRepository.findById(hunter.getHunterId())
                .orElseThrow(() -> new BusinessException("猎人属性不存在"));
        if (attribute.getCurrentHp() <= 0) {
            throw new BusinessException("猎人当前 HP 为 0，无法开始战斗");
        }
        Monster monster = monsterService.getEnabledMonsterEntity(request.monsterId());
        PveBattleSession session = new PveBattleSession(
                UUID.randomUUID().toString(),
                playerId,
                hunter.getHunterId(),
                monster.getId(),
                monster.getMonsterCode(),
                monster.getMonsterName(),
                attribute.getMaxHp(),
                attribute.getCurrentHp(),
                attribute.getAttack(),
                attribute.getDefense(),
                monster.getMaxHp(),
                monster.getMaxHp(),
                monster.getAttack(),
                monster.getDefense(),
                monster.getExperienceReward(),
                monster.getGoldReward(),
                Instant.now().plus(BATTLE_DURATION)
        );
        sessionService.save(session);
        sessionService.appendEvent(session.battleId(), "status=IN_PROGRESS");
        return response(session, PveBattleStatus.IN_PROGRESS, null, null, null, null, null);
    }

    public PveBattleResponse getBattle(Long playerId, String battleId) {
        PveBattleSession session = sessionService.getActive(battleId, playerId);
        return response(session, PveBattleStatus.IN_PROGRESS, null, null, null, null, null);
    }

    @Transactional
    public PveBattleResponse attack(Long playerId, String battleId, PveBattleAttackRequest request) {
        PveBattleSession session = sessionService.getActive(battleId, playerId);
        ResolvedHunterSkill resolvedSkill = hunterCombatSkillResolver.resolve(
                session.hunterId(),
                request.skillId(),
                request.equipmentMoveId()
        );
        BattleResponse hunterHit = battleService.resolve(new BattleRequest(
                hunter(session),
                monster(session),
                resolvedSkill.skillId()
        ));
        PveBattleSession afterHunter = updateMonsterHp(session, hunterHit.targetCurrentHp());
        if (hunterHit.targetDead()) {
            grantRewards(afterHunter);
            sessionService.complete(
                    afterHunter,
                    PveBattleStatus.HUNTER_WON,
                    afterHunter.experienceReward(),
                    afterHunter.goldReward()
            );
            return response(
                    afterHunter,
                    PveBattleStatus.HUNTER_WON,
                    resolvedSkill.skillId(),
                    resolvedSkill.equipmentMoveId(),
                    null,
                    hunterHit.damage(),
                    null
            );
        }

        Long monsterSkillId = monsterAiService.chooseSkillId(session.monsterId());
        BattleResponse monsterHit = battleService.resolve(new BattleRequest(
                monster(afterHunter),
                hunter(afterHunter),
                monsterSkillId
        ));
        PveBattleSession afterRound = updateHunterHp(afterHunter, monsterHit.targetCurrentHp());
        PveBattleStatus status = monsterHit.targetDead()
                ? PveBattleStatus.HUNTER_LOST
                : PveBattleStatus.IN_PROGRESS;
        if (status == PveBattleStatus.IN_PROGRESS) {
            sessionService.save(afterRound);
        } else {
            sessionService.complete(afterRound, status, null, null);
        }
        sessionService.appendEvent(
                afterRound.battleId(),
                "hunterSkill=" + resolvedSkill.skillId()
                        + ", equipmentMove=" + resolvedSkill.equipmentMoveId()
                        + ", monsterSkill=" + monsterSkillId
                        + ", hunterDamage=" + hunterHit.damage()
                        + ", monsterDamage=" + monsterHit.damage()
        );
        return response(
                afterRound,
                status,
                resolvedSkill.skillId(),
                resolvedSkill.equipmentMoveId(),
                monsterSkillId,
                hunterHit.damage(),
                monsterHit.damage()
        );
    }
    public PveBattleResponse abandonBattle(Long playerId, String battleId) {
        PveBattleSession session = sessionService.getActive(battleId, playerId);
        sessionService.complete(session, PveBattleStatus.ABANDONED, null, null);
        return response(session, PveBattleStatus.ABANDONED, null, null, null, null, null);
    }

    private void grantRewards(PveBattleSession session) {
        HunterProfile hunter = hunterProfileRepository.findById(session.hunterId())
                .orElseThrow(() -> new BusinessException("猎人存档不存在"));
        hunter.setGold((hunter.getGold() == null ? 0L : hunter.getGold()) + session.goldReward());
        hunter.setHunterRankExp(
                (hunter.getHunterRankExp() == null ? 0L : hunter.getHunterRankExp())
                        + session.experienceReward()
        );
    }

    private Combatant hunter(PveBattleSession session) {
        return new Combatant(
                "hunter-" + session.hunterId(),
                session.hunterCurrentHp(),
                session.hunterAttack(),
                session.hunterDefense()
        );
    }

    private Combatant monster(PveBattleSession session) {
        return new Combatant(
                "monster-" + session.battleId(),
                session.monsterCurrentHp(),
                session.monsterAttack(),
                session.monsterDefense()
        );
    }

    private PveBattleSession updateMonsterHp(PveBattleSession session, Long hp) {
        return new PveBattleSession(
                session.battleId(), session.playerId(), session.hunterId(), session.monsterId(),
                session.monsterCode(), session.monsterName(), session.hunterMaxHp(),
                session.hunterCurrentHp(), session.hunterAttack(), session.hunterDefense(),
                session.monsterMaxHp(), hp, session.monsterAttack(), session.monsterDefense(),
                session.experienceReward(), session.goldReward(), session.expiresAt()
        );
    }

    private PveBattleSession updateHunterHp(PveBattleSession session, Long hp) {
        return new PveBattleSession(
                session.battleId(), session.playerId(), session.hunterId(), session.monsterId(),
                session.monsterCode(), session.monsterName(), session.hunterMaxHp(), hp,
                session.hunterAttack(), session.hunterDefense(), session.monsterMaxHp(),
                session.monsterCurrentHp(), session.monsterAttack(), session.monsterDefense(),
                session.experienceReward(), session.goldReward(), session.expiresAt()
        );
    }

    private PveBattleResponse response(PveBattleSession session,
                                       PveBattleStatus status,
                                       Long hunterSkillId,
                                       Long hunterEquipmentMoveId,
                                       Long monsterSkillId,
                                       Long hunterDamage,
                                       Long monsterDamage) {
        boolean hunterWon = status == PveBattleStatus.HUNTER_WON;
        return new PveBattleResponse(
                session.battleId(),
                session.hunterId(),
                session.monsterId(),
                session.monsterCode(),
                session.monsterName(),
                session.hunterCurrentHp(),
                session.hunterMaxHp(),
                session.monsterCurrentHp(),
                session.monsterMaxHp(),
                status,
                hunterSkillId,
                hunterEquipmentMoveId,
                monsterSkillId,
                hunterDamage,
                monsterDamage,
                hunterWon ? session.experienceReward() : 0L,
                hunterWon ? session.goldReward() : 0L
        );
    }
}