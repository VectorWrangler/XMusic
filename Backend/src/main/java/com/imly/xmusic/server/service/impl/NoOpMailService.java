package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.service.MailService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 邮件未配置时的空实现，避免 VerificationCodeServiceImpl 注入失败。
 * 开发环境下验证码只存 Redis，不实际发送邮件。
 */
@Service
@ConditionalOnMissingBean(MailServiceImpl.class)
public class NoOpMailService implements MailService {

    @Override
    public void sendHtmlMail(String to, String subject, String templateName,
                             Map<String, Object> templateVariables) {
        // no-op: 邮件未配置，跳过发送
    }
}
