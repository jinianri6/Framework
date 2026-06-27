package com.lite.framework.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * IP 地址工具类
 */
public class IpUtils {

    private static final String UNKNOWN = "unknown";
    private static final String LOCAL_IP_V6 = "0:0:0:0:0:0:0:1";
    private static final String LOCAL_IP_V4 = "127.0.0.1";

    /**
     * 获取客户端真实 IP（考虑代理、负载均衡）
     */
    public static String getIpAddr(HttpServletRequest request) {
        if (request == null) return UNKNOWN;

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 多级代理时取第一个非 unknown 的 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        if (LOCAL_IP_V6.equals(ip)) {
            ip = LOCAL_IP_V4;
        }

        return ip;
    }
}
