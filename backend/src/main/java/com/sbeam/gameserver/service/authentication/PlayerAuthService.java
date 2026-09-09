package com.sbeam.gameserver.service.authentication;

import com.sbeam.gameserver.entity.Player;
import com.sbeam.gameserver.exception.BusinessException;
import com.sbeam.gameserver.pojo.DTO.authentication.request.*;
import com.sbeam.gameserver.pojo.DTO.authentication.response.*;
import com.sbeam.gameserver.repository.PlayerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class PlayerAuthService {
    //声明构造函数
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final JwtService jwtService;
    private final JwtTokenStoreService jwtTokenStoreService;
    private final QrLoginSessionService qrLoginSessionService;

    public PlayerAuthService(PlayerRepository playerRepository,
                             PasswordEncoder passwordEncoder,
                             EmailVerificationService emailVerificationService,
                             JwtService jwtService,
                             JwtTokenStoreService jwtTokenStoreService,
                             QrLoginSessionService qrLoginSessionService) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.jwtService = jwtService;
        this.jwtTokenStoreService = jwtTokenStoreService;
        this.qrLoginSessionService = qrLoginSessionService;
    }

    //验证账号是否已注册
    public void sendRegisterVerificationCode(String email, String clientIp) {

        emailVerificationService.checkRateLimits(email, clientIp);

        if (playerRepository.existsByEmail(email)) {
            throw new BusinessException("邮箱已被注册");
        }
        emailVerificationService.sendCode(email, clientIp);
    }

    //创建完账号后的的校验邮箱
    public void sendVerificationCode(String email,String clientIp) {
        emailVerificationService.checkRateLimits(email, clientIp);
        if (!playerRepository.existsByEmail(email)) {
            throw new BusinessException("账号不存在");
        }
        emailVerificationService.sendCode(email,clientIp);
    }

    // 开启事务，确保数据库操作的原子性（要么全成功，要么全回滚）
    @Transactional
    public PlayerResponseDTO register(PlayerRegisterRequest request) {
        if (playerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }

        emailVerificationService.verifyCodeOrThrow(request.getEmail(), request.getVerificationCode());

        // 创建新玩家实体并设置属性
        Player player = new Player();
        player.setEmail(request.getEmail());
        player.setNickname(request.getNickname());
        // 对密码进行加密存储，不保存明文密码
        player.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        // 设置玩家状态为0（正常状态）
        player.setStatus((byte) 0);
        // 保存到数据库并返回响应DTO
        Player savedPlayer = playerRepository.save(player);
        return new PlayerResponseDTO(savedPlayer.getId(), savedPlayer.getEmail(), savedPlayer.getNickname());
    }

    // 用户登录
    @Transactional
    public PlayerLoginResponseDTO login(PlayerLoginRequest request) {
        Player player = playerRepository.findByEmail(request.getEmail()) //理解成else，当为空的时候才执行->。这样做可以节省内存空间
                .orElseThrow(() -> new BusinessException("账号或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), player.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        return issueTokenPair(player);
    }

    //Token刷新
    @Transactional
    public PlayerLoginResponseDTO refreshToken(String refreshToken) {
        String email;
        String sessionId;
        try {
            email = jwtService.extractEmail(refreshToken);
            sessionId = jwtService.extractSessionId(refreshToken);
            if (!jwtService.isRefreshTokenValid(refreshToken, email)) {
                throw new IllegalArgumentException("Invalid refresh token");
            }
        } catch (Exception e) {
            throw new BusinessException("refreshToken 非法或已过期");
        }
        Player player = playerRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("账号不存在"));

        PlayerLoginResponseDTO result = createTokenPair(player, sessionId);
        if (!jwtTokenStoreService.rotateSession(email, sessionId, refreshToken,
                result.accessToken(), result.refreshToken(), jwtService.getRefreshTokenTtl())) {
            throw new BusinessException("refreshToken 无效，请重新登录");
        }
        return result;
    }

    //登出账号
    @Transactional
    public void logout(Long playerId, String accessToken) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("账号不存在"));

        jwtTokenStoreService.deleteSession(player.getEmail(), jwtService.extractSessionId(accessToken));
    }

    @Transactional(readOnly = true)
    public PlayerResponseDTO currentPlayer(Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("账号不存在"));
        return new PlayerResponseDTO(player.getId(), player.getEmail(), player.getNickname());
    }


    //注销账号
    @Transactional
    public void deleteAccount(PlayerDeleteAccountRequest request) {
        Player player = playerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("账号不存在"));
        if (!passwordEncoder.matches(request.getPassword(), player.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        emailVerificationService.verifyCodeOrThrow(request.getEmail(), request.getVerificationCode());
        playerRepository.delete(player);
        jwtTokenStoreService.deleteAllTokens(player.getEmail());
    }



    //更新昵称
    @Transactional
    public PlayerResponseDTO updateNickname(PlayerNicknameUpdateRequest request) {
        Player player = playerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("账号不存在"));

        if (!passwordEncoder.matches(request.getPassword(), player.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }

        player.setNickname(request.getNewNickname());
        Player updatedPlayer = playerRepository.save(player);
        return new PlayerResponseDTO(updatedPlayer.getId(), updatedPlayer.getEmail(), updatedPlayer.getNickname());
    }

    //更新密码
    @Transactional
    public void updatePassword(PlayerPasswordUpdateRequest request) {
        Player player = playerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("账号不存在"));

        if (!passwordEncoder.matches(request.getOldPassword(), player.getPasswordHash())) {
            throw new BusinessException("原密码错误");
        }

        emailVerificationService.verifyCodeOrThrow(request.getEmail(), request.getVerificationCode());
        player.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        playerRepository.save(player);
        jwtTokenStoreService.deleteAllTokens(player.getEmail());
    }
    //发行令牌
    private PlayerLoginResponseDTO issueTokenPair(Player player) {
        String sessionId = UUID.randomUUID().toString();
        PlayerLoginResponseDTO result = createTokenPair(player, sessionId);
        jwtTokenStoreService.saveSession(player.getEmail(), sessionId,
                result.accessToken(), result.refreshToken(), jwtService.getRefreshTokenTtl());
        return result;
    }

    private PlayerLoginResponseDTO createTokenPair(Player player, String sessionId) {
        //生成
        String accessToken = jwtService.generateAccessToken(player.getEmail(), player.getId(), sessionId);
        String refreshToken = jwtService.generateRefreshToken(player.getEmail(), player.getId(), sessionId);
        //解析
        Instant accessExpireAt = jwtService.extractExpiration(accessToken);
        Instant refreshExpireAt = jwtService.extractExpiration(refreshToken);
        //返回前端
        PlayerResponseDTO playerResponseDTO = new PlayerResponseDTO(player.getId(), player.getEmail(), player.getNickname());
        return new PlayerLoginResponseDTO(playerResponseDTO, accessToken, accessExpireAt, refreshToken, refreshExpireAt);
    }

    //二维码流程：创建二维码，查询二维码是否存在并获取当前状态，用户扫码后更新二维码状态，核对token，登录成功，生成用户会话

    //默认只传递状态，方便后续验证状态
    private QrLoginPollResponseDTO emptyQrLoginPollResponse(String status) {
        return new QrLoginPollResponseDTO(status, null, null, null, null, null);
    }

    //创建二维码
    public QrLoginCreateResponseDTO createQrLoginSession() {
        return qrLoginSessionService.createSession();
    }

    //轮询状态
    @Transactional
    public QrLoginPollResponseDTO pollQrLogin(String qrToken, String pollToken) {
        QrLoginSessionService.QrLoginSessionState state = qrLoginSessionService.pollSession(qrToken, pollToken);

        if (QrLoginSessionService.STATUS_CANCELLED.equals(state.status())) {
            return emptyQrLoginPollResponse(QrLoginSessionService.STATUS_CANCELLED);
        }

        if (QrLoginSessionService.STATUS_PENDING.equals(state.status())) {
            return emptyQrLoginPollResponse(QrLoginSessionService.STATUS_PENDING);
        }

        if (QrLoginSessionService.STATUS_SCAN.equals(state.status())) {
            return emptyQrLoginPollResponse(QrLoginSessionService.STATUS_SCAN);
        }

        if (QrLoginSessionService.STATUS_EXPIRED.equals(state.status())) {
            return emptyQrLoginPollResponse(QrLoginSessionService.STATUS_EXPIRED);
        }

        //如果不是PENDING，SCAN，EXPIRED状态，就代表手机扫描完毕且已确认，进入下一步
        Player player = playerRepository.findByEmail(state.email())
                .orElseThrow(() -> new BusinessException("Player not found"));
        //签发token
        PlayerLoginResponseDTO loginResult = issueTokenPair(player);

        //生成用户会话
        return new QrLoginPollResponseDTO(
                QrLoginSessionService.STATUS_CONFIRMED,
                loginResult.player(),
                loginResult.accessToken(),
                loginResult.accessTokenExpireAt(),
                loginResult.refreshToken(),
                loginResult.refreshTokenExpireAt()
        );
    }

    //更新二维码完成状态
    @Transactional
    public void confirmQrLogin(String qrToken, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("確認失敗"));
        qrLoginSessionService.confirmSession(qrToken, player.getEmail());
    }


    @Transactional
    public void scanQrLogin(String qrToken, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("Scan失敗"));
        qrLoginSessionService.scanSession(qrToken, player.getEmail());
    }

    @Transactional(readOnly = true)
    public void cancelQrLogin(String qrToken, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("账号不存在"));
        qrLoginSessionService.cancelSession(qrToken, player.getEmail());
    }


}
