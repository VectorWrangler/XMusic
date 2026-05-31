package com.imly.xmusic.server.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 * <p>
 * 基于 Redis 的固定窗口限流，按用户维度计数。
 * 标注在 Controller 方法上即可生效。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * Redis Key 前缀（不含 userId），如 "recent:rate:record:"
     */
    String key();

    /**
     * 时间窗口内允许的最大请求数
     */
    int maxRequests();

    /**
     * 时间窗口大小（秒）
     */
    int windowSeconds();
}
