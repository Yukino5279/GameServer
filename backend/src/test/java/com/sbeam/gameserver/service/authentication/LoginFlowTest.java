package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.entity.Player;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.authentication.request.PlayerLoginRequest;
import com.sbeam.gameserver.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LoginFlowTest {
    private final PlayerRepository players = mock(PlayerRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final JwtTokenStoreService tokens = mock(JwtTokenStoreService.class);
    private final QrLoginSessionService qr = mock(QrLoginSessionService.class);
    private final JwtService jwt = new JwtService("test-only-secret-at-least-thirty-two-bytes-long", 3600, 7200);
    private PlayerAuthService service;
    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player();
        player.setId(7L);
        player.setEmail("hunter@example.com");
        player.setNickname("Hunter");
        player.setPasswordHash("hash");
        when(players.findByEmail(player.getEmail())).thenReturn(Optional.of(player));
        when(players.findById(7L)).thenReturn(Optional.of(player));
        when(passwords.matches("password", "hash")).thenReturn(true);
        service = new PlayerAuthService(players, passwords, mock(EmailVerificationService.class), jwt, tokens, qr);
    }

    private PlayerLoginRequest request() {
        PlayerLoginRequest request = new PlayerLoginRequest();
        request.setEmail(player.getEmail());
        request.setPassword("password");
        return request;
    }

    @Test
    void devicesReceiveDistinctSessionsAndTokenIds() {
        var phone = service.login(request());
        var desktop = service.login(request());
        assertThat(jwt.extractSessionId(phone.accessToken())).isNotEqualTo(jwt.extractSessionId(desktop.accessToken()));
        assertThat(jwt.extractSessionId(phone.accessToken())).isEqualTo(jwt.extractSessionId(phone.refreshToken()));
        assertThat(phone.accessToken()).isNotEqualTo(desktop.accessToken());
        verify(tokens, times(2)).saveSession(eq(player.getEmail()), anyString(), anyString(), anyString(), any());
    }

    @Test
    void incorrectPasswordDoesNotIssueTokens() {
        when(passwords.matches(anyString(), anyString())).thenReturn(false);
        assertThatThrownBy(() -> service.login(request())).isInstanceOf(BusinessException.class);
        verifyNoInteractions(tokens);
    }

    @Test
    void logoutOnlyRevokesCurrentDevice() {
        var phone = service.login(request());
        service.logout(7L, phone.accessToken());
        verify(tokens).deleteSession(player.getEmail(), jwt.extractSessionId(phone.accessToken()));
        verify(tokens, never()).deleteAllTokens(anyString());
    }

    @Test
    void refreshRotatesTokensWithinSameDeviceSession() {
        var login = service.login(request());
        when(tokens.rotateSession(anyString(), anyString(), anyString(), anyString(), anyString(), any())).thenReturn(true);
        var refreshed = service.refreshToken(login.refreshToken());
        assertThat(jwt.extractSessionId(refreshed.accessToken())).isEqualTo(jwt.extractSessionId(login.accessToken()));
        assertThat(refreshed.refreshToken()).isNotEqualTo(login.refreshToken());
        verify(tokens).rotateSession(eq(player.getEmail()), eq(jwt.extractSessionId(login.refreshToken())),
                eq(login.refreshToken()), eq(refreshed.accessToken()), eq(refreshed.refreshToken()), any());
    }

    @Test
    void reusedRefreshTokenIsRejected() {
        var login = service.login(request());
        when(tokens.rotateSession(anyString(), anyString(), anyString(), anyString(), anyString(), any())).thenReturn(false);
        assertThatThrownBy(() -> service.refreshToken(login.refreshToken())).isInstanceOf(BusinessException.class);
    }

    @Test
    void accessTokenCannotBeUsedAsRefreshToken() {
        var login = service.login(request());
        assertThatThrownBy(() -> service.refreshToken(login.accessToken())).isInstanceOf(BusinessException.class);
        verify(tokens, never()).rotateSession(anyString(), anyString(), anyString(), anyString(), anyString(), any());
    }

    @Test
    void pendingCancelledAndExpiredQrCodesDoNotIssueTokens() {
        for (String status : new String[]{"PENDING", "SCAN", "CANCELLED", "EXPIRED"}) {
            when(qr.pollSession("qr", "poll")).thenReturn(new QrLoginSessionService.QrLoginSessionState(status, null));
            var result = service.pollQrLogin("qr", "poll");
            assertThat(result.status()).isEqualTo(status);
            assertThat(result.accessToken()).isNull();
        }
        verifyNoInteractions(tokens);
    }

    @Test
    void confirmedQrCreatesIndependentDesktopSession() {
        var phone = service.login(request());
        when(qr.pollSession("qr", "poll")).thenReturn(
                new QrLoginSessionService.QrLoginSessionState("CONFIRMED", player.getEmail()),
                new QrLoginSessionService.QrLoginSessionState("EXPIRED", null));
        var desktop = service.pollQrLogin("qr", "poll");
        assertThat(jwt.extractSessionId(desktop.accessToken())).isNotEqualTo(jwt.extractSessionId(phone.accessToken()));
        assertThat(service.pollQrLogin("qr", "poll").accessToken()).isNull();
    }

    @Test
    void scanConfirmAndCancelUseAuthenticatedPlayerIdentity() {
        service.scanQrLogin("qr", 7L);
        service.confirmQrLogin("qr", 7L);
        service.cancelQrLogin("qr", 7L);
        verify(qr).scanSession("qr", player.getEmail());
        verify(qr).confirmSession("qr", player.getEmail());
        verify(qr).cancelSession("qr", player.getEmail());
    }

    @Test
    void currentPlayerIsReadFromDatabase() {
        assertThat(service.currentPlayer(7L).nickname()).isEqualTo("Hunter");
        assertThatThrownBy(() -> service.currentPlayer(8L)).isInstanceOf(BusinessException.class);
    }
}

