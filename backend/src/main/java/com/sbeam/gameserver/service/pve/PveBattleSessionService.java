package com.sbeam.gameserver.service.pve;

import com.sbeam.gameserver.entity.PveBattleStatus;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.pve.PveBattleSession;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: Redis Sessionを扱う（Redis 会话存储层。）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/31 17:38
 * @Version: 1.0
 */

@Service
public class PveBattleSessionService {

    private static final Duration SESSION_TTL = Duration.ofMinutes(55);    //会话有效期55分
    private static final Duration RESULT_TTL = Duration.ofHours(24);    //
    private static final String SESSION_PREFIX = "pve:battle:session:"; //战斗会话
    private static final String RESULT_PREFIX = "pve:battle:result:";   //每次攻击结果,保留 24 小时。
    private static final String EVENT_PREFIX = "pve:battle:events:";    //战斗日志 ,保留 24 小时。
    private final StringRedisTemplate redisTemplate;

    public PveBattleSessionService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    //写入/更新会话
    public void save(PveBattleSession session) {
        redisTemplate.opsForHash().putAll(sessionKey(session.battleId()), toMap(session));
        redisTemplate.expire(sessionKey(session.battleId()), SESSION_TTL);
    }

    //读取会话，校验 playerId，并检查 expiresAt。
    public PveBattleSession getActive(String battleId, Long playerId) {
        Map<Object, Object> values = redisTemplate.opsForHash().entries(sessionKey(battleId));
        if (values.isEmpty()) {
            throw new BusinessException("战斗不存在或已结束");
        }
        PveBattleSession session = fromMap(battleId, values);
        if (!session.playerId().equals(playerId)) {
            throw new BusinessException("无权操作该战斗");
        }
        if (Instant.now().isAfter(session.expiresAt())) {
            complete(session, PveBattleStatus.ABANDONED, null, null);
            throw new BusinessException("任务超时，已强制取消");
        }
        return session;
    }

    //把结束状态写入结果 Hash，记录事件，再删除活跃会话。
    public void complete(PveBattleSession session, PveBattleStatus status, Long experienceReward, Long goldReward) {
        Map<String, String> result = new HashMap<>(toMap(session));
        result.put("status", status.name());
        result.put("experienceReward", String.valueOf(experienceReward == null ? 0 : experienceReward));
        result.put("goldReward", String.valueOf(goldReward == null ? 0 : goldReward));
        redisTemplate.opsForHash().putAll(resultKey(session.battleId()), result);
        redisTemplate.expire(resultKey(session.battleId()), RESULT_TTL);
        appendEvent(session.battleId(), "status=" + status.name());
        redisTemplate.delete(sessionKey(session.battleId()));
    }

    //记录开始、攻击、结束等简要事件。
    public void appendEvent(String battleId, String event) {
        String key = EVENT_PREFIX + battleId;
        redisTemplate.opsForList().rightPush(key, Instant.now() + " " + event);
        redisTemplate.expire(key, RESULT_TTL);
    }

    // Redis Hash 只能保存字段和值；将类型安全的会话 Record 展开为字符串键值对。
    private Map<String, String> toMap(PveBattleSession session) {
        Map<String, String> values = new HashMap<>();
        values.put("playerId", session.playerId().toString()); values.put("hunterId", session.hunterId().toString());
        values.put("monsterId", session.monsterId().toString()); values.put("monsterCode", session.monsterCode());
        values.put("monsterName", session.monsterName()); values.put("hunterMaxHp", session.hunterMaxHp().toString());
        values.put("hunterCurrentHp", session.hunterCurrentHp().toString()); values.put("hunterAttack", session.hunterAttack().toString());
        values.put("hunterDefense", session.hunterDefense().toString()); values.put("monsterMaxHp", session.monsterMaxHp().toString());
        values.put("monsterCurrentHp", session.monsterCurrentHp().toString()); values.put("monsterAttack", session.monsterAttack().toString());
        values.put("monsterDefense", session.monsterDefense().toString()); values.put("experienceReward", session.experienceReward().toString());
        values.put("goldReward", session.goldReward().toString()); values.put("expiresAt", session.expiresAt().toString());
        return values;
    }

    // 从 Redis Hash 读取字符串字段，并恢复为业务层使用的不可变会话对象。
    private PveBattleSession fromMap(String battleId, Map<Object, Object> values) {
        return new PveBattleSession(battleId, longValue(values, "playerId"), longValue(values, "hunterId"),
                longValue(values, "monsterId"), stringValue(values, "monsterCode"), stringValue(values, "monsterName"),
                longValue(values, "hunterMaxHp"), longValue(values, "hunterCurrentHp"), longValue(values, "hunterAttack"),
                longValue(values, "hunterDefense"), longValue(values, "monsterMaxHp"), longValue(values, "monsterCurrentHp"),
                longValue(values, "monsterAttack"), longValue(values, "monsterDefense"), longValue(values, "experienceReward"),
                longValue(values, "goldReward"), Instant.parse(stringValue(values, "expiresAt")));
    }

    private Long longValue(Map<Object, Object> values, String key) { return Long.valueOf(stringValue(values, key)); }   //满足单一职责
    private String stringValue(Map<Object, Object> values, String key) { return String.valueOf(values.get(key)); }
    private String sessionKey(String battleId) { return SESSION_PREFIX + battleId; }
    private String resultKey(String battleId) { return RESULT_PREFIX + battleId; }
}
