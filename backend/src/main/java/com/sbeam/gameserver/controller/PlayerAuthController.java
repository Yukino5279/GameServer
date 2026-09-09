package com.sbeam.gameserver.controller;

import com.sbeam.gameserver.pojo.DTO.authentication.request.*;
import com.sbeam.gameserver.pojo.DTO.authentication.response.*;
import com.sbeam.gameserver.service.authentication.PlayerAuthService;

import com.sbeam.gameserver.utils.GetPlayerIdUtils;
import com.sbeam.gameserver.utils.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
public class PlayerAuthController {

    private final PlayerAuthService playerAuthService;

    public PlayerAuthController(PlayerAuthService playerAuthService) {
        this.playerAuthService = playerAuthService;
    }

    @PostMapping("/register")
    public AuthResponseDTO register(@Valid @RequestBody PlayerRegisterRequest request) {
        PlayerResponseDTO player = playerAuthService.register(request);
        return new AuthResponseDTO("注册成功", player, null, null, null, null);
    }

    @PostMapping("/register/verification-code")
    public MessageResponseDTO sendRegisterVerificationCode(@Valid @RequestBody EmailVerificationCodeRequest codeRequest, HttpServletRequest request) {
        String clientIp = RequestUtils.getClientIp(request);
        playerAuthService.sendRegisterVerificationCode(codeRequest.getEmail(), clientIp);
        return new MessageResponseDTO("验证码发送成功");
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody PlayerLoginRequest request) {
        PlayerLoginResponseDTO loginResult = playerAuthService.login(request);
        return new AuthResponseDTO(
                "登录成功",
                loginResult.player(),
                loginResult.accessToken(),
                loginResult.accessTokenExpireAt(),
                loginResult.refreshToken(),
                loginResult.refreshTokenExpireAt()
        );
    }

    @PostMapping("/refresh-token")
    public AuthResponseDTO refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        PlayerLoginResponseDTO refreshResult = playerAuthService.refreshToken(request.getRefreshToken());
        return new AuthResponseDTO(
                "Token 刷新成功",
                refreshResult.player(),
                refreshResult.accessToken(),
                refreshResult.accessTokenExpireAt(),
                refreshResult.refreshToken(),
                refreshResult.refreshTokenExpireAt()
        );
    }


    @PostMapping("/logout")
    public MessageResponseDTO logout(@RequestHeader("Authorization") String authorization) {
        Long playerId = GetPlayerIdUtils.getCurrentPlayerId();
        playerAuthService.logout(playerId, authorization.substring(7));
        return new MessageResponseDTO("退出登录成功，已清除该设备登录信息");
    }

    @GetMapping("/me")
    public PlayerResponseDTO currentPlayer() {
        return playerAuthService.currentPlayer(GetPlayerIdUtils.getCurrentPlayerId());
    }

    @PostMapping("/delete-account")
    public MessageResponseDTO deleteAccount(@Valid @RequestBody PlayerDeleteAccountRequest request) {
        playerAuthService.deleteAccount(request);
        return new MessageResponseDTO("账号注销成功");
    }

    @PostMapping("/nickname")
    public AuthResponseDTO updateNickname(@Valid @RequestBody PlayerNicknameUpdateRequest request) {
        PlayerResponseDTO player = playerAuthService.updateNickname(request);
        return new AuthResponseDTO("用户名修改成功", player, null, null, null, null);
    }

    @PostMapping("/verification-code")
    public MessageResponseDTO sendVerificationCode(@Valid @RequestBody EmailVerificationCodeRequest codeRequest, HttpServletRequest request) {
        String clientIp = RequestUtils.getClientIp(request);
        playerAuthService.sendVerificationCode(codeRequest.getEmail(),clientIp);
        return new MessageResponseDTO("验证码发送成功");
    }

    @PostMapping("/password")
    public MessageResponseDTO updatePassword(@Valid @RequestBody PlayerPasswordUpdateRequest request) {
        playerAuthService.updatePassword(request);
        return new MessageResponseDTO("密码修改成功");
    }

    @PostMapping("/qrcode-login")
    public QrLoginCreateResponseDTO createQrLoginSession() {
        return playerAuthService.createQrLoginSession();
    }

    @PostMapping("/qrcode-login/confirm")
    public MessageResponseDTO confirmQrLogin(@Valid @RequestBody QrLoginConfirmRequest request) {
        Long playerId = GetPlayerIdUtils.getCurrentPlayerId();
        playerAuthService.confirmQrLogin(request.getQrToken(), playerId);
        return new MessageResponseDTO("QR login confirmed successfully");
    }

    //用户已扫描，未确认
    @PostMapping("/qrcode-login/scan")
    //authentication就是带有token的数据
    public MessageResponseDTO scanQrLogin(@Valid @RequestBody QrLoginScanRequest request) {
        Long playerId = GetPlayerIdUtils.getCurrentPlayerId();
        playerAuthService.scanQrLogin(request.getQrToken(),playerId);
        return new MessageResponseDTO("QR login Scan successfully");
    }

    @PostMapping("/qrcode-login/poll")
    public QrLoginPollResponseDTO pollQrLogin(@Valid @RequestBody QrLoginPollRequest request) {
        return playerAuthService.pollQrLogin(request.getQrToken(), request.getPollToken());
    }

    @PostMapping("/qrcode-login/cancel")
    public MessageResponseDTO cancelQrLogin(@Valid @RequestBody QrLoginConfirmRequest request) {
        playerAuthService.cancelQrLogin(request.getQrToken(), GetPlayerIdUtils.getCurrentPlayerId());
        return new MessageResponseDTO("QR login cancelled");
    }


}
