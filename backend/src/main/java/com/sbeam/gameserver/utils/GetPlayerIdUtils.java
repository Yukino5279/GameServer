package com.sbeam.gameserver.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * @Description:    从
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/07/13 0:46
 * @Version: 1.0
 */
public class GetPlayerIdUtils {

    public static Long getCurrentPlayerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }
        return (Long) authentication.getPrincipal();
    }
}