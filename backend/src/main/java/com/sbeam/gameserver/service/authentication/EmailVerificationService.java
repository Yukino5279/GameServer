package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * @Description: 邮箱验证码（メール認証コード）
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/05/27 0:43
 * @Version: 1.0
 */

@Service
public class EmailVerificationService {

    private static final Duration CODE_TTL = Duration.ofMinutes(5);        // 验证码有效期 5 分钟
    private static final SecureRandom RANDOM = new SecureRandom();          // 密码学安全的随机数生成器

    //限流时间（送り間隔）
    private static final Duration RESEND_INTERVAL = Duration.ofSeconds(60); // 重发冷却 60 秒
    private static final Duration IP_WINDOW    = Duration.ofMinutes(10);
    private static final int      IP_MAX_COUNT = 5;  // 同一IP 10分钟内最多发5次

    private final EmailService emailService;
    private final StringRedisTemplate stringRedisTemplate;

    public EmailVerificationService(EmailService emailService,
                                    StringRedisTemplate stringRedisTemplate) {
        this.emailService = emailService;
        this.stringRedisTemplate = stringRedisTemplate;

    }

    // ── 新增：单独暴露限流检查，给 PlayerAuthService 提前调用 ──────
    public void checkRateLimits(String email, String clientIp) {

        // IP 限流
        String ipKey = "email:ip:" + clientIp;
        Long ipCount = stringRedisTemplate.opsForValue().increment(ipKey);
        Long remainSeconds = stringRedisTemplate.getExpire(ipKey, TimeUnit.SECONDS);
        if (ipCount == 1) {
            // 第一次请求时设置过期时间
            stringRedisTemplate.expire(ipKey, IP_WINDOW);
        }
        if (ipCount > IP_MAX_COUNT) {
            System.out.println("IP 限流触发: {"+clientIp+"}");
            throw new BusinessException("操作过于频繁，请在"+remainSeconds+"秒后再试");
        }

        String resendCooldownKey = buildResendCooldownKey(email);
        Boolean canSend = stringRedisTemplate.opsForValue()                     //如果100个用户同时发送，redis会不会有100个验证码,通过缓存IP限流已解决
                .setIfAbsent(resendCooldownKey, "1", RESEND_INTERVAL);    // setIfAbsent = "如果 key 不存在才写入"，存在的话返回false
        if (Boolean.FALSE.equals(canSend)) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");         //单次点击也会出现这个报错，已解决。原因：AuthService中已经调用了checkRateLimits，但是在sendCode中又调用了一次，导致触发限流
        }
    }

    // 生成验证码（コードを生成する）
    public void sendCode(String email, String clientIp) {

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        stringRedisTemplate.opsForValue().set(buildCodeKey(email), code, CODE_TTL);
        emailService.sendVerificationCode(email, code);
    }

    //校验验证码（メールコードを検証する）
    public void verifyCodeOrThrow(String email, String code) {
        String redisCode = stringRedisTemplate.opsForValue().get(buildCodeKey(email));
        if (redisCode == null) {
            throw new BusinessException("请先获取邮箱验证码");
        }
        if (!redisCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }
        stringRedisTemplate.delete(buildCodeKey(email));
    }
    private String buildCodeKey(String email) {     //存入验证码
        return "email:verification:code:" + email;
    }


    private String buildResendCooldownKey(String email) {   //存入验证码状态
        return "email:verification:resend:" + email;
    }
}