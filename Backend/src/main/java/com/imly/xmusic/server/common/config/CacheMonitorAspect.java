package com.imly.xmusic.server.common.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class CacheMonitorAspect {

    @Around("@annotation(cacheable)")
    public Object monitorCache(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        String cacheName = cacheable.value().length > 0 ? cacheable.value()[0] : "unknown";
        String key = joinPoint.getArgs().length > 0
                ? String.valueOf(joinPoint.getArgs()[0])
                : String.join(",", cacheable.key());

        log.info("🔍 缓存调用检查 - 方法: {}, 缓存名: {}, 键: {}", methodName, cacheName, key);

        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - start;

        if (result == null) {
            log.info("❌ 缓存结果为空 - 方法: {}, 耗时: {}ms", methodName, duration);
        } else {
            log.info("✅ 缓存方法执行完成 - 方法: {}, 耗时: {}ms, 结果类型: {}",
                    methodName, duration, result.getClass().getSimpleName());
        }

        return result;
    }
}