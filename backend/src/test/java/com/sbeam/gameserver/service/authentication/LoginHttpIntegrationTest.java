package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.entity.Player;
import com.sbeam.gameserver.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:login-http;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.mail.host=127.0.0.1", "spring.mail.username=test@login.invalid",
        "jwt.secret=test-only-secret-at-least-thirty-two-bytes-long",
        "jwt.access-expiration-seconds=3600", "jwt.refresh-expiration-seconds=7200",
        "app.frontend-base-url=http://192.168.1.10:5173",
        "spring.data.redis.host=127.0.0.1"
})
@EnabledIfEnvironmentVariable(named = "LOGIN_TEST_REDIS_PORT", matches = "[0-9]+")
class LoginHttpIntegrationTest {
    @LocalServerPort
    private int port;
    @Autowired
    private PlayerRepository players;
    @Autowired
    private PasswordEncoder passwords;
    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @DynamicPropertySource
    static void redisPort(DynamicPropertyRegistry properties) {
        properties.add("spring.data.redis.port", () -> System.getenv("LOGIN_TEST_REDIS_PORT"));
    }

    @Test
    void phoneAndDesktopLoginThroughRealHttpWithSingleUseQr() throws Exception {
        Player player = new Player();
        player.setEmail(UUID.randomUUID() + "@http-login.invalid");
        player.setNickname("Login test");
        player.setPasswordHash(passwords.encode("password"));
        players.save(player);
        assertThat(call("GET", "/me", null, null).status()).isEqualTo(401);
        assertThat(call("POST", "/qrcode-login/confirm", Map.of("qrToken", "x".repeat(43)), null).status()).isEqualTo(401);

        var login = call("POST", "/login", Map.of("email", player.getEmail(), "password", "password"), null);
        assertThat(login.status()).isEqualTo(200);
        String phone = login.body().get("accessToken").asText();
        var created = call("POST", "/qrcode-login", Map.of(), null);
        String qrToken = created.body().get("qrToken").asText();
        String pollToken = created.body().get("pollToken").asText();
        assertThat(call("POST", "/qrcode-login/poll", Map.of("qrToken", qrToken), null).status()).isEqualTo(400);
        assertThat(call("POST", "/qrcode-login/scan", Map.of("qrToken", qrToken), phone).status()).isEqualTo(200);
        assertThat(call("POST", "/qrcode-login/confirm", Map.of("qrToken", qrToken), phone).status()).isEqualTo(200);
        var polled = call("POST", "/qrcode-login/poll", Map.of("qrToken", qrToken, "pollToken", pollToken), null);
        assertThat(polled.body().get("status").asText()).isEqualTo("CONFIRMED");
        String desktop = polled.body().get("accessToken").asText();
        assertThat(call("GET", "/me", null, phone).status()).isEqualTo(200);
        assertThat(call("GET", "/me", null, desktop).status()).isEqualTo(200);
        assertThat(call("POST", "/qrcode-login/poll", Map.of("qrToken", qrToken, "pollToken", pollToken), null)
                .body().get("status").asText()).isEqualTo("EXPIRED");

        String oldRefresh = polled.body().get("refreshToken").asText();
        var refreshed = call("POST", "/refresh-token", Map.of("refreshToken", oldRefresh), null);
        assertThat(refreshed.status()).isEqualTo(200);
        assertThat(call("POST", "/refresh-token", Map.of("refreshToken", oldRefresh), null).status()).isEqualTo(400);
        assertThat(call("GET", "/me", null, desktop).status()).isEqualTo(401);
        desktop = refreshed.body().get("accessToken").asText();
        assertThat(call("POST", "/logout", null, desktop).status()).isEqualTo(200);
        assertThat(call("GET", "/me", null, desktop).status()).isEqualTo(401);
        assertThat(call("GET", "/me", null, phone).status()).isEqualTo(200);
        assertThat(call("POST", "/logout", null, phone).status()).isEqualTo(200);
        players.delete(player);
    }

    private Result call(String method, String path, Object body, String token) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/players" + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        if (token != null) request.header("Authorization", "Bearer " + token);
        var response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new Result(response.statusCode(), json.readTree(response.body()));
    }

    private record Result(int status, JsonNode body) {}
}

