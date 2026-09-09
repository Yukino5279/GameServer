package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.exception.BusinessException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import static org.assertj.core.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "LOGIN_TEST_REDIS_PORT", matches = "[0-9]+")
class QrRedisIntegrationTest {
    private static LettuceConnectionFactory connection;
    private StringRedisTemplate redis;
    private QrLoginSessionService qr;
    private JwtTokenStoreService tokens;
    private final String email = UUID.randomUUID() + "@login-test.invalid";

    @BeforeAll
    static void connect() {
        connection = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("LOGIN_TEST_REDIS_PORT")));
        connection.afterPropertiesSet();
    }

    @AfterAll
    static void disconnect() { connection.destroy(); }

    @BeforeEach
    void setUp() {
        redis = new StringRedisTemplate(connection);
        qr = new QrLoginSessionService(redis, "http://192.168.1.10:5173");
        tokens = new JwtTokenStoreService(redis);
    }

    @AfterEach
    void cleanSessions() { tokens.deleteAllTokens(email); }

    @Test
    void onlyCreatingBrowserCanPollAndOnlyScanningUserCanConfirm() {
        var created = qr.createSession();
        assertThat(created.qrContent()).startsWith("http://192.168.1.10:5173/scan#token=");
        assertThat(created.qrContent()).doesNotContain(created.pollToken());
        assertThat(qr.pollSession(created.qrToken(), created.pollToken()).status()).isEqualTo("PENDING");
        assertThatThrownBy(() -> qr.confirmSession(created.qrToken(), email)).isInstanceOf(BusinessException.class);
        qr.scanSession(created.qrToken(), email);
        qr.scanSession(created.qrToken(), email);
        assertThatThrownBy(() -> qr.scanSession(created.qrToken(), "other")).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> qr.confirmSession(created.qrToken(), "other")).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> qr.cancelSession(created.qrToken(), "other")).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> qr.pollSession(created.qrToken(), "x".repeat(43))).isInstanceOf(BusinessException.class);
        qr.confirmSession(created.qrToken(), email);
        qr.confirmSession(created.qrToken(), email);
        var result = qr.pollSession(created.qrToken(), created.pollToken());
        assertThat(result.email()).isEqualTo(email);
        assertThat(qr.pollSession(created.qrToken(), created.pollToken()).status()).isEqualTo("EXPIRED");
    }

    @Test
    void concurrentPollHasOnlyOneWinner() {
        var created = qr.createSession();
        qr.scanSession(created.qrToken(), email);
        qr.confirmSession(created.qrToken(), email);
        var requests = IntStream.range(0, 8).mapToObj(index -> CompletableFuture.supplyAsync(
                () -> qr.pollSession(created.qrToken(), created.pollToken()).status())).toList();
        assertThat(requests.stream().map(CompletableFuture::join).filter("CONFIRMED"::equals).count()).isEqualTo(1);
    }

    @Test
    void cancelledAndExpiredQrCannotBeConfirmed() {
        var created = qr.createSession();
        qr.scanSession(created.qrToken(), email);
        qr.cancelSession(created.qrToken(), email);
        assertThat(qr.pollSession(created.qrToken(), created.pollToken()).status()).isEqualTo("CANCELLED");
        assertThatThrownBy(() -> qr.confirmSession(created.qrToken(), email)).isInstanceOf(BusinessException.class);
        redis.delete("auth:qrcode-login:v2:" + created.qrToken());
        assertThat(qr.pollSession(created.qrToken(), created.pollToken()).status()).isEqualTo("EXPIRED");
        assertThatThrownBy(() -> qr.scanSession(created.qrToken(), email)).isInstanceOf(BusinessException.class);
    }

    @Test
    void deviceLogoutRefreshReplayAndAccountRevocation() {
        String phone = UUID.randomUUID().toString();
        String desktop = UUID.randomUUID().toString();
        tokens.saveSession(email, phone, "phone-access", "phone-refresh", Duration.ofMinutes(5));
        tokens.saveSession(email, desktop, "desktop-access", "desktop-refresh", Duration.ofMinutes(5));
        assertThat(tokens.getAccessToken(email, phone)).isEqualTo("phone-access");
        assertThat(tokens.rotateSession(email, desktop, "desktop-refresh", "new-access", "new-refresh", Duration.ofMinutes(5))).isTrue();
        assertThat(tokens.rotateSession(email, desktop, "desktop-refresh", "bad-access", "bad-refresh", Duration.ofMinutes(5))).isFalse();
        tokens.deleteSession(email, phone);
        assertThat(tokens.getAccessToken(email, phone)).isNull();
        assertThat(tokens.getAccessToken(email, desktop)).isEqualTo("new-access");
        tokens.deleteAllTokens(email);
        assertThat(tokens.getAccessToken(email, desktop)).isNull();
        assertThat(tokens.rotateSession(email, desktop, "new-refresh", "bad", "bad", Duration.ofMinutes(5))).isFalse();
    }
}

