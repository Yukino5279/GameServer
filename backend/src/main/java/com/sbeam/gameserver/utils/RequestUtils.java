package com.sbeam.gameserver.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @Description:对request进行提取等(リクエストの抽出など)
 * @ProjectName: GameServer
 * @Author: Yukino (ラ)
 * @Date: 2026/05/27 1:42
 * @Version: 1.0
 */
public class RequestUtils {

    private RequestUtils() {}

    //获取用户IP（ユーザーのIPを取得する）
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return ip.split(",")[0].trim();
    }

}