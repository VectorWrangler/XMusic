package com.imly.xmusic.server.common.constants;

import com.imly.xmusic.server.common.enums.VerifyCodeTypeEnum;

import java.time.LocalDate;

/**
 * Redis 缓存键定义
 * 所有 Redis 键集中管理，便于维护和避免冲突
 */
public class RedisKeys {

    /**
     * 验证码存储键前缀
     * 完整格式：verify:code:{email}:{type}
     * 存储内容：验证码（6位数字）
     * 过期时间：5分钟
     *
     * 示例：verify:code:user@example.com:REGISTER
     */
    public static final String VERIFY_CODE = "verify:code:";

    /**
     * 验证码发送频率锁前缀
     * 完整格式：verify:lock:{email}:{type}
     * 存储内容："1"（作为锁标识）
     * 过期时间：60秒（60秒内只能发送一次）
     *
     * 示例：verify:lock:user@example.com:REGISTER
     */
    public static final String SEND_LOCK = "verify:lock:";

    /**
     * 每日发送次数计数前缀
     * 完整格式：verify:count:{email}:{date}
     * 存储内容：当日已发送次数
     * 过期时间：次日0点自动过期
     * 限制：单日最多发送5次
     *
     * 示例：verify:count:user@example.com:2024-01-15
     */
    public static final String DAILY_COUNT = "verify:count:";

    /**
     * 登录失败次数键前缀
     * 完整格式：login:fail:{identifier}
     * 存储内容：连续失败次数
     * 过期时间：15分钟（超过次数锁定15分钟）
     * 限制：连续失败5次后锁定
     *
     * 示例：login:fail:user@example.com
     *      login:fail:admin
     */
    public static final String LOGIN_FAIL = "login:fail:";

    /**
     * Refresh Token 存储键前缀
     * 完整格式：refresh:token:{userId}
     * 存储内容：Refresh Token 字符串
     * 过期时间：7天（与 Refresh Token 有效期一致）
     * 用途：登出时删除，刷新时校验
     *
     * 示例：refresh:token:1001
     */
    public static final String REFRESH_TOKEN = "refresh:token:";

    public static final String REFRESH_LOCK = "refresh:lock:";
    /**
     * 用户临时令牌前缀
     * 完整格式：temp:token:{token}
     * 存储内容：用户ID及相关信息
     * 过期时间：根据业务场景动态设置
     * 用途：找回密码、绑定手机等临时操作
     *
     * 示例：temp:token:eyJhbGciOiJIUzI1NiJ9.xxx
     */
    public static final String TEMP_TOKEN = "temp:token:";

    /**
     * 获取验证码的完整 Redis Key
     *
     * @param email 邮箱地址
     * @param type  验证码类型（注册、登录、找回密码等）
     * @return 完整的 Redis Key
     */
    public static String getVerifyCodeKey(String email, VerifyCodeTypeEnum type) {
        return String.format("%s:%s:%s", VERIFY_CODE, email, type.name());
    }

    /**
     * 获取发送频率锁的完整 Redis Key
     *
     * @param email 邮箱地址
     * @param type  验证码类型
     * @return 完整的 Redis Key
     */
    public static String getSendLockKey(String email, VerifyCodeTypeEnum type) {
        return SEND_LOCK + email + ":" + type.name();
    }

    /**
     * 获取每日发送计数的完整 Redis Key
     *
     * @param email 邮箱地址
     * @return 完整的 Redis Key（自动包含当天日期）
     */
    public static String getDailyCountKey(String email) {
        return DAILY_COUNT + email + ":" + LocalDate.now();
    }

    // ==================== 最近播放限流键 ====================

    /**
     * 最近播放-上报记录限流键
     * 格式：recent:rate:record:{userId}
     */
    public static final String RECENT_RATE_RECORD = "recent:rate:record:";

    /**
     * 最近播放-列表查询限流键
     * 格式：recent:rate:list:{userId}
     */
    public static final String RECENT_RATE_LIST = "recent:rate:list:";

    /**
     * 最近播放-清空记录限流键
     * 格式：recent:rate:clear:{userId}
     */
    public static final String RECENT_RATE_CLEAR = "recent:rate:clear:";

    /**
     * 最近播放-播放进度 Hash
     * 格式：recent:progress:{userId}  field=songId  value=progress（毫秒）
     */
    public static final String RECENT_PROGRESS = "recent:progress:";
}