package com.sbeam.gameserver.pojo.DTO.authentication.response;

public record PlayerResponseDTO(
        Long id,
        String email,
        String nickname
) {
}
