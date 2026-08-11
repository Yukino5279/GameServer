package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.authentication.response.QrLoginCreateResponseDTO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @Description:向Redis存储二维码
 *  RedisにQRコードのステータスを保存する
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/06/25 20:02
 * @Version: 1.0
 */
@Service
public class QrLoginSessionService {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SCAN = "SCAN";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_EXPIRED = "EXPIRED";

    private static final String QR_LOGIN_KEY_PREFIX = "auth:qrcode-login:";
    private static final String SCAN_VALUE_PREFIX = "SCAN:";
    private static final String CONFIRMED_VALUE_PREFIX = "CONFIRMED:";
    private static final Duration SESSION_TTL = Duration.ofMinutes(5);      //使用相对时间，以防时区不一样导致的二维码失效(相対時間を使用して、タイムゾーンが異なることによるQRコードの障害を防ぐ)

    private final StringRedisTemplate stringRedisTemplate;

    public QrLoginSessionService(StringRedisTemplate stringRedisTemplate){
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public String buildKey(String qrToken){
        return QR_LOGIN_KEY_PREFIX+qrToken;
    }

    public record QrLoginSessionState(String status, String email) {
    }

    public void deleteSession(String qrToken){
        stringRedisTemplate.delete(buildKey(qrToken));
    }


    //创建二维码返回给前端(QRコードを作成してフロントエンドに戻る)
    public QrLoginCreateResponseDTO createSession() {
        String qrToken = UUID.randomUUID().toString().replace("-", "");
        String qrContent = "gameserver://qrcode-login?token=" + qrToken;
        Instant expireAt = Instant.now().plus(SESSION_TTL);

        stringRedisTemplate.opsForValue().set(buildKey(qrToken), STATUS_PENDING, SESSION_TTL);

        return new QrLoginCreateResponseDTO(qrToken, qrContent, expireAt);
    }


    //更新二维码状态Scan(QRコードのステータスを更新する)
    public void scanSession(String qrToken, String email) {
        String key = buildKey(qrToken);
        String value = stringRedisTemplate.opsForValue().get(key);

        if (value == null) {
            throw new BusinessException("QR login session expired");
        }
        if (!STATUS_PENDING.equals(value)) {
            throw new BusinessException("QR login session is not pending");
        }

        Long secondsToLive = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        if (secondsToLive == null || secondsToLive <= 0) {
            throw new BusinessException("QR login session expired");
        }

        //有效的话就更新状态为已扫描（有効であれば更新ステータスはSCAN）
        String scanedValue = SCAN_VALUE_PREFIX + email;
        stringRedisTemplate.opsForValue().set(key, scanedValue, Duration.ofSeconds(secondsToLive));
    }

    //更新二维码状态confirm(QRコードのステータスを更新する)
    public void confirmSession(String qrToken, String email) {
        String key = buildKey(qrToken);
        String value = stringRedisTemplate.opsForValue().get(key);

        if (value == null) {
            throw new BusinessException("QR login session expired");
        }
        if (!value.startsWith(SCAN_VALUE_PREFIX)) {
            throw new BusinessException("QR login session is not scan");
        }

        Long secondsToLive = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        if (secondsToLive == null || secondsToLive <= 0) {
            throw new BusinessException("QR login session expired");
        }

        //有效的话就更新状态为已完成（有効であれば更新ステータスは完了）
        String confirmedValue = CONFIRMED_VALUE_PREFIX + email;
        stringRedisTemplate.opsForValue().set(key, confirmedValue, Duration.ofSeconds(secondsToLive));
    }

    //获取当前QR码状态（QRコードのステータスを獲得する）
    public QrLoginSessionState getSessionState(String qrToken) {
        String value = stringRedisTemplate.opsForValue().get(buildKey(qrToken));

        if (value == null) {
            return new QrLoginSessionState(STATUS_EXPIRED, null);
        }
        if (STATUS_PENDING.equals(value)) {
            return new QrLoginSessionState(STATUS_PENDING, null);
        }

        if (value.startsWith(SCAN_VALUE_PREFIX)) {
            String email = value.substring(SCAN_VALUE_PREFIX.length());
            return new QrLoginSessionState(STATUS_SCAN, email);
        }

        //确认状态为已确认后，获得该玩家邮箱
        if (value.startsWith(CONFIRMED_VALUE_PREFIX)) {
            String email = value.substring(CONFIRMED_VALUE_PREFIX.length());
            return new QrLoginSessionState(STATUS_CONFIRMED, email);
        }
        return new QrLoginSessionState(STATUS_EXPIRED, null);

    }






}