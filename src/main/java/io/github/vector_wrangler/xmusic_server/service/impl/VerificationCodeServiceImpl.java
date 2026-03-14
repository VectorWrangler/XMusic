package io.github.vector_wrangler.xmusic_server.service.impl;

import io.github.vector_wrangler.xmusic_server.common.AppConstants;
import io.github.vector_wrangler.xmusic_server.common.exception.CodeVerifyException;
import io.github.vector_wrangler.xmusic_server.common.exception.TooFrequentRequestException;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.service.VerificationCodeService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    // 使用 ConcurrentHashMap 保证线程安全
    private static final Map<String, Date> requestTimestamps = new ConcurrentHashMap<>();
    private static final Map<String, String> verificationCodes = new ConcurrentHashMap<>();
    private static final Map<String, Date> expirationDates = new ConcurrentHashMap<>();

    @Override
    public void checkRequestFrequency(String email) {
        Date lastRequest = requestTimestamps.get(email);
        if (lastRequest != null) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastRequest.getTime() < AppConstants.ONE_MINUTE) {
                throw new TooFrequentRequestException();
            }
        }
    }

    @Override
    public void saveVerificationCode(String email, String code, Date expiration) {
        requestTimestamps.put(email, new Date());
        verificationCodes.put(email, code);
        expirationDates.put(email, expiration);
    }

    @Override
    public void verifyCode(VerifyCodeDTO codeDTO) {
        String email = codeDTO.email();
        String inputCode = codeDTO.code();

        // 1. 先获取存储的验证码信息
        String storedCode = verificationCodes.get(email);
        Date expiration = expirationDates.get(email);

        // 2. 验证验证码是否存在或过期
        if (storedCode == null || expiration == null || new Date().after(expiration) || !storedCode.equals(inputCode)) {
            throw new CodeVerifyException();
        }

        // 5. 验证成功后清除验证码（一次性使用）
        clearVerificationCode(email);
    }

    @Override
    public String generateVerificationCode() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        return String.format("%06d", random.nextInt(1000000)); // 改为1000000确保6位数
    }

    /**
     * 清除验证码相关数据
     */
    private void clearVerificationCode(String email) {
        verificationCodes.remove(email);
        expirationDates.remove(email);
        // 注意：不要清除 requestTimestamps，保留发送记录用于频率检查
    }
}