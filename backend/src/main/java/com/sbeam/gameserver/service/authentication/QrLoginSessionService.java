package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.authentication.response.QrLoginCreateResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
public class QrLoginSessionService {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SCAN = "SCAN";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    private static final Duration SESSION_TTL = Duration.ofMinutes(5);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DefaultRedisScript<Long> CREATE = new DefaultRedisScript<>("""
            redis.call('HSET', KEYS[1], 'status', 'PENDING', 'pollHash', ARGV[1])
            redis.call('EXPIRE', KEYS[1], ARGV[2])
            return 1
            """, Long.class);
    private static final DefaultRedisScript<Long> TRANSITION = new DefaultRedisScript<>("""
            local status = redis.call('HGET', KEYS[1], 'status')
            if not status then return -1 end
            local owner = redis.call('HGET', KEYS[1], 'email')
            if ARGV[1] == 'SCAN' and status == 'PENDING' then
                redis.call('HSET', KEYS[1], 'email', ARGV[2], 'status', 'SCAN')
                return 1
            end
            if owner ~= ARGV[2] then return -2 end
            if status == ARGV[1] then return 1 end
            if status == 'SCAN' and (ARGV[1] == 'CONFIRMED' or ARGV[1] == 'CANCELLED') then
                redis.call('HSET', KEYS[1], 'status', ARGV[1])
                return 1
            end
            return -3
            """, Long.class);
    private static final DefaultRedisScript<String> POLL = new DefaultRedisScript<>("""
            local status = redis.call('HGET', KEYS[1], 'status')
            if not status then return 'EXPIRED' end
            if redis.call('HGET', KEYS[1], 'pollHash') ~= ARGV[1] then return 'DENIED' end
            if status == 'CONFIRMED' then
                local email = redis.call('HGET', KEYS[1], 'email')
                redis.call('DEL', KEYS[1])
                return 'CONFIRMED:' .. email
            end
            return status
            """, String.class);
    private final StringRedisTemplate redis;
    private final String frontendBaseUrl;

    public QrLoginSessionService(StringRedisTemplate redis,
            @Value("${app.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
        this.redis = redis;
        URI uri = URI.create(frontendBaseUrl);
        if (!List.of("http", "https").contains(uri.getScheme()) || uri.getHost() == null
                || uri.getRawQuery() != null || uri.getRawFragment() != null || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("app.frontend-base-url 必须是 HTTP(S) 网页地址");
        }
        this.frontendBaseUrl = frontendBaseUrl.replaceAll("/+$", "");
    }

    public QrLoginCreateResponseDTO createSession() {
        String qrToken = randomToken();
        String pollToken = randomToken();
        redis.execute(CREATE, List.of(buildKey(qrToken)), digest(pollToken),
                Long.toString(SESSION_TTL.toSeconds()));
        return new QrLoginCreateResponseDTO(qrToken, frontendBaseUrl + "/scan#token=" + qrToken,
                Instant.now().plus(SESSION_TTL), pollToken);
    }

    public void scanSession(String qrToken, String email) { transition(qrToken, email, STATUS_SCAN); }
    public void confirmSession(String qrToken, String email) { transition(qrToken, email, STATUS_CONFIRMED); }
    public void cancelSession(String qrToken, String email) { transition(qrToken, email, STATUS_CANCELLED); }

    public QrLoginSessionState pollSession(String qrToken, String pollToken) {
        if (pollToken == null || !pollToken.matches("[A-Za-z0-9_-]{43}")) {
            throw new BusinessException("二维码轮询凭据无效");
        }
        String result = redis.execute(POLL, List.of(buildKey(qrToken)), digest(pollToken));
        if ("DENIED".equals(result)) { throw new BusinessException("二维码轮询凭据无效"); }
        if (result != null && result.startsWith("CONFIRMED:")) {
            return new QrLoginSessionState(STATUS_CONFIRMED, result.substring("CONFIRMED:".length()));
        }
        return new QrLoginSessionState(result == null ? STATUS_EXPIRED : result, null);
    }

    private void transition(String qrToken, String email, String status) {
        Long result = redis.execute(TRANSITION, List.of(buildKey(qrToken)), status, email);
        if (Long.valueOf(-1).equals(result)) {
            throw new BusinessException("二维码已过期或已使用，请在电脑端刷新");
        }
        if (Long.valueOf(-2).equals(result)) {
            throw new BusinessException("请使用扫码时的账号确认或取消");
        }
        if (!Long.valueOf(1).equals(result)) {
            throw new BusinessException("二维码状态已变化，请在电脑端刷新");
        }
    }

    private String buildKey(String qrToken) {
        if (qrToken == null || !qrToken.matches("[A-Za-z0-9_-]{43}")) {
            throw new BusinessException("二维码无效");
        }
        return "auth:qrcode-login:v2:" + qrToken;
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public record QrLoginSessionState(String status, String email) {}
}
