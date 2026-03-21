package io.github.vector_wrangler.xmusic_server.common;

import io.github.vector_wrangler.xmusic_server.common.enums.VerifyCodeTypeEnum;

import java.time.LocalDate;

/**
 * 暂时只有邮箱验证方面的key
 */
public class RedisKeys {
    /**
     * 验证码：verify:code:{email}:{type}
     */
    public static final String VERIFY_CODE = "verify:code:";
    /**
     * 发送频率锁：verify:lock:{email}:{type}
     */
    public static final String SEND_LOCK = "verify:lock:";

    /**
     * 每日发送计数：verify:count:{email}:{date}
     */
    public static final String DAILY_COUNT = "verify:count:";

    /**
     * 登录失败次数：login:fail:{identifier}
     */
    public static final String LOGIN_FAIL = "login:fail:";

    /**
     * 用户临时令牌：temp:token:{token}
     */
    public static final String TEMP_TOKEN = "temp:token:";

    public static String getVerifyCodeKey(String email, VerifyCodeTypeEnum type) {
        return String.format("%s:%s:%s", VERIFY_CODE, email, type.name());
    }

    public static String getSendLockKey(String email, VerifyCodeTypeEnum type) {
        return SEND_LOCK + email + ":" + type.name();
    }

    public static String getDailyCountKey(String email) {
        return DAILY_COUNT + email + ":" + LocalDate.now();
    }
}
