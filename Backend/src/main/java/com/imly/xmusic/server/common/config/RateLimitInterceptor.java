package com.imly.xmusic.server.common.config;

import com.imly.xmusic.server.common.annotation.RateLimit;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.entity.CustomUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * 限流拦截器
 * <p>
 * 读取方法上的 @RateLimit 注解，基于 Redis INCR 实现固定窗口限流。
 * 未登录用户使用 IP 地址作为标识。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);
        if (rateLimit == null) {
            return true;
        }

        // 构建限流 Key：prefix + userId（或 IP）
        String identifier = getCurrentUserIdOrIp(request);
        String redisKey = rateLimit.key() + identifier;

        // Redis INCR：不存在时自动初始化为 0 再 +1
        Long count = stringRedisTemplate.opsForValue().increment(redisKey);
        if (count != null && count == 1) {
            // 首次计数，设置过期时间
            stringRedisTemplate.expire(redisKey, rateLimit.windowSeconds(), TimeUnit.SECONDS);
        }

        if (count != null && count > rateLimit.maxRequests()) {
            log.warn("限流触发: key={}, count={}, max={}",
                    redisKey, count, rateLimit.maxRequests());
            throw new BusinessException(ErrorCode.RECENT_PLAY_RATE_LIMITED);
        }

        return true;
    }

    /**
     * 获取当前用户 ID，未登录则使用 IP
     */
    private String getCurrentUserIdOrIp(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUser user) {
            return String.valueOf(user.getId());
        }
        return request.getRemoteAddr();
    }
}
