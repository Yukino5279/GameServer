package com.sbeam.gameserver.service.authentication;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

@Service
public class JwtTokenStoreService {
    private static final DefaultRedisScript<Long> SAVE = new DefaultRedisScript<>("""
            if ARGV[5] ~= '' and redis.call('HGET', KEYS[1], 'refresh') ~= ARGV[5] then return 0 end
            redis.call('HSET', KEYS[1], 'access', ARGV[1], 'refresh', ARGV[2])
            redis.call('EXPIRE', KEYS[1], ARGV[3])
            redis.call('ZREMRANGEBYSCORE', KEYS[2], '-inf', ARGV[6])
            redis.call('ZADD', KEYS[2], ARGV[4], KEYS[1])
            if redis.call('TTL', KEYS[2]) < tonumber(ARGV[3]) then
                redis.call('EXPIRE', KEYS[2], ARGV[3])
            end
            return 1
            """, Long.class);
    private static final DefaultRedisScript<Long> DELETE = new DefaultRedisScript<>("""
            redis.call('DEL', KEYS[1])
            return redis.call('ZREM', KEYS[2], KEYS[1])
            """, Long.class);
    private static final DefaultRedisScript<Long> DELETE_ALL = new DefaultRedisScript<>("""
            local sessions = redis.call('ZRANGE', KEYS[1], 0, -1)
            for _, key in ipairs(sessions) do redis.call('DEL', key) end
            redis.call('DEL', KEYS[1])
            return #sessions
            """, Long.class);
    private final StringRedisTemplate redis;

    public JwtTokenStoreService(StringRedisTemplate redis) { this.redis = redis; }

    public void saveSession(String email, String sessionId, String access, String refresh, Duration ttl) {
        writeSession(email, sessionId, access, refresh, ttl, "");
    }

    public boolean rotateSession(String email, String sessionId, String previousRefresh,
                                 String access, String refresh, Duration ttl) {
        return writeSession(email, sessionId, access, refresh, ttl, previousRefresh);
    }

    public String getAccessToken(String email, String sessionId) {
        Object token = redis.opsForHash().get(sessionKey(email, sessionId), "access");
        return token == null ? null : token.toString();
    }

    public void deleteSession(String email, String sessionId) {
        redis.execute(DELETE, List.of(sessionKey(email, sessionId), indexKey(email)));
    }

    public void deleteAllTokens(String email) {
        redis.execute(DELETE_ALL, List.of(indexKey(email)));
        redis.delete(List.of("auth:jwt:access:" + email, "auth:jwt:refresh:" + email));
    }

    private boolean writeSession(String email, String sessionId, String access,
                                 String refresh, Duration ttl, String previousRefresh) {
        long now = java.time.Instant.now().getEpochSecond();
        Long result = redis.execute(SAVE, List.of(sessionKey(email, sessionId), indexKey(email)),
                access, refresh, Long.toString(ttl.toSeconds()),
                Long.toString(now + ttl.toSeconds()), previousRefresh, Long.toString(now));
        return Long.valueOf(1).equals(result);
    }

    private String indexKey(String email) {
        String owner = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(email.getBytes(StandardCharsets.UTF_8));
        return "auth:v2:{" + owner + "}:sessions";
    }

    private String sessionKey(String email, String sessionId) {
        return indexKey(email) + ":" + sessionId;
    }
}
