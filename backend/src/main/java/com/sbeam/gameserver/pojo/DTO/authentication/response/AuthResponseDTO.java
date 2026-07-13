package com.sbeam.gameserver.pojo.DTO.authentication.response;

import java.time.Instant;

public record AuthResponseDTO(
        String message,
        PlayerResponseDTO player,
        String accessToken,
        Instant accessTokenExpireAt,
        String refreshToken,
        Instant refreshTokenExpireAt
) {
}