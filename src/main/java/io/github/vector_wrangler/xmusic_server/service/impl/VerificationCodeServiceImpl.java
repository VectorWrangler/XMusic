package io.github.vector_wrangler.xmusic_server.service.impl;

import io.github.vector_wrangler.xmusic_server.common.BusinessException;
import io.github.vector_wrangler.xmusic_server.common.RedisKeys;
import io.github.vector_wrangler.xmusic_server.common.enums.VerifyCodeTypeEnum;
import io.github.vector_wrangler.xmusic_server.utils.BusinessExceptionFactory;
import io.github.vector_wrangler.xmusic_server.dto.AuthCodeReqDTO;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.service.MailService;
import io.github.vector_wrangler.xmusic_server.service.VerificationCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationCodeServiceImpl implements VerificationCodeService {
    private final StringRedisTemplate redisTemplate;
    private final MailService mailService;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    // 验证码有效期：5分钟
    private static final long CODE_EXPIRE = 5 * 60;

    // 发送频率限制：1分钟
    private static final long SEND_LIMIT = 60;

    // 每日发送上限：10次
    private static final long DAILY_LIMIT = 10;

    // 验证码长度
    private static final int CODE_LENGTH = 6;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void sendCode(@NonNull AuthCodeReqDTO codeReqDTO) throws BusinessException {
        String email = codeReqDTO.email();
        String type = codeReqDTO.type().name();

        log.info("发送验证码：{} - {}", email, type);

        // 检查发送频率
        String lockKey = RedisKeys.getSendLockKey(email, codeReqDTO.type());
        Boolean hasLock = redisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(hasLock)) {
            long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            throw BusinessExceptionFactory.sendCodeTooFrequent((int) ttl);
        }

        // 检查每日发送次数
        String countKey = RedisKeys.getDailyCountKey(email);
        String countStr = redisTemplate.opsForValue().get(countKey);
        long count = countStr == null ? 0L : Long.parseLong(countStr);
        if (count >= DAILY_LIMIT) {
            throw BusinessExceptionFactory.sendVarifyCodeDailyLimitExceeded(email);
        }

        // 生成验证码
        String code = generateCode();

        // 存储到Redis
        String codeKey = RedisKeys.getVerifyCodeKey(email, codeReqDTO.type());
        redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE, TimeUnit.SECONDS);
        log.info("验证码已发送并存储到redis：{} = {}", codeKey, code);

        // 设置发送频率锁
        redisTemplate.opsForValue().set(lockKey, "1", SEND_LIMIT, TimeUnit.SECONDS);

        // 更新每日计数
        long newCount = redisTemplate.opsForValue().increment(countKey, 1);
        redisTemplate.expire(countKey, getSecondsUntilEndOfDay(), TimeUnit.SECONDS);
        if (newCount > DAILY_LIMIT) {
            throw BusinessExceptionFactory.sendVarifyCodeDailyLimitExceeded(email);
        }

        if (!activeProfile.equals("dev")) {
            // 发送邮件
            Map<String, Object> templateVariables = new HashMap<>();
            templateVariables.put("typeTitle", codeReqDTO.type().getMailTitle());
            templateVariables.put("code", code);
            mailService.sendHtmlMail(email, codeReqDTO.type().getDescription(), "verification-code", templateVariables);
        }
    }


    @Override
    public boolean verifyCode(VerifyCodeDTO verifyCodeDTO, VerifyCodeTypeEnum codeTypeEnum) throws BusinessException {
        String email = verifyCodeDTO.email();
        String code = verifyCodeDTO.code();
        String key = RedisKeys.getVerifyCodeKey(email, codeTypeEnum);
        String storedCode = redisTemplate.opsForValue().get(key);

        if (code.equals(storedCode)) {
            redisTemplate.delete(key);
            log.info("验证码使用成功：{} - {}", email, codeTypeEnum.getMailTitle());
            return true;
        }
        log.warn("验证码使用失败：{} - {}，输入：{}，正确：{}", email, codeTypeEnum.getMailTitle(), code, storedCode);
        return false;
    }

    /**
     * @return 6位随机数字验证码
     */
    private @NonNull String generateCode() {
        int max = (int) Math.pow(10, CODE_LENGTH);
        return String.format("%0" + CODE_LENGTH + "d", secureRandom.nextInt(max));
    }

    // 获取当天还有多少秒
    private long getSecondsUntilEndOfDay() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
        return ChronoUnit.SECONDS.between(now, endOfDay);
    }

}