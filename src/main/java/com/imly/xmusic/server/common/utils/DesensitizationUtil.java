package com.imly.xmusic.server.common.utils;

import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;

/**
 * 敏感信息脱敏工具类
 */
public final class DesensitizationUtil {

    private DesensitizationUtil() {}

    /**
     * Token 脱敏：显示前10位和后10位
     */
    public static String maskToken(String token) {
        if (StringUtils.isBlank(token)) {
            return "null";
        }
        if (token.length() <= 20) {
            return "***";
        }
        return token.substring(0, 10) + "****" + token.substring(token.length() - 10);
    }

    /**
     * 用户名脱敏：显示第一位 + *** + 最后一位
     */
    public static String maskUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return "null";
        }
        if (username.length() <= 3) {
            return username.charAt(0) + "***";
        }
        return username.charAt(0) + "***" + username.charAt(username.length() - 1);
    }

    /**
     * IP 地址脱敏
     * - IPv4: 192.168.1.* 或 192.168.*.*
     * - IPv6: 显示前4段，其余用 * 代替
     */
    public static String maskIp(String ip) {
        if (StringUtils.isBlank(ip)) {
            return "null";
        }

        // IPv6 地址处理
        if (ip.contains(":")) {
            return maskIpv6(ip);
        }

        // IPv4 地址处理
        return maskIpv4(ip);
    }

    /**
     * 邮箱脱敏：显示前3位 + *** + @ + 域名
     */
    public static String maskEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return "null";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) {
            return maskUsername(email);
        }
        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex);

        if (localPart.length() <= 3) {
            return "***" + domain;
        }
        return localPart.substring(0, 3) + "***" + domain;
    }

    /**
     * IPv4 脱敏：保留前三段，最后一段用 * 代替
     */
    private static String maskIpv4(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return ip;
        }
        return parts[0] + "." + parts[1] + "." + parts[2] + ".*";
    }

    /**
     * IPv6 脱敏：保留前4段，其余用 * 代替
     */
    private static String maskIpv6(String ip) {
        // 压缩格式简化
        String normalized = ip;
        if (normalized.contains("::")) {
            // 处理 :: 压缩格式，补全为完整格式
            normalized = expandIpv6(normalized);
        }

        String[] parts = normalized.split(":");
        if (parts.length < 4) {
            return ip.substring(0, Math.min(8, ip.length())) + ":***";
        }

        // 保留前4段
        return parts[0] + ":" + parts[1] + ":" + parts[2] + ":" + parts[3] + ":***";
    }

    /**
     * 展开 IPv6 的 :: 格式（简单处理，用于显示）
     */
    private static String expandIpv6(String ip) {
        if (!ip.contains("::")) {
            return ip;
        }
        // 计算需要补充的组数
        String[] parts = ip.split("::");
        String left = parts[0];
        String right = parts.length > 1 ? parts[1] : "";

        int leftCount = left.isEmpty() ? 0 : left.split(":").length;
        int rightCount = right.isEmpty() ? 0 : right.split(":").length;
        int missing = 8 - leftCount - rightCount;

        StringBuilder builder = getStringBuilder(left, missing, right);
        return builder.toString();
    }

    /**
     * 构建带填充的 IPv6 地址
     * @param left 左半部分（:: 之前）
     * @param missing 缺失的段数
     * @param right 右半部分（:: 之后）
     * @return 填充后的 IPv6 地址
     */
    private static @NonNull StringBuilder getStringBuilder(String left, int missing, String right) {
        StringBuilder builder = new StringBuilder();
        if (!left.isEmpty()) {
            builder.append(left);
        }
        for (int i = 0; i < missing; i++) {
            if (!builder.isEmpty() && builder.charAt(builder.length() - 1) != ':') {
                builder.append(":");
            }
            builder.append("0");
        }
        if (!right.isEmpty()) {
            if (!builder.isEmpty() && builder.charAt(builder.length() - 1) != ':') {
                builder.append(":");
            }
            builder.append(right);
        }
        return builder;
    }
}