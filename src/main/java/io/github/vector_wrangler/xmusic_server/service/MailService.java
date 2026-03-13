package io.github.vector_wrangler.xmusic_server.service;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 邮件服务接口，定义了发送HTML邮件的方法。
 * 提供统一契约，方便不同实现类按需求实现邮件发送逻辑，
 * 利于不同场景下（如注册邮件、验证码邮件等）发送邮件，同时便于单元测试。
 */
public interface MailService {
    /**
     * 发送HTML格式邮件的方法。
     *
     * @param to 邮件接收者的邮箱地址。
     * @param subject 邮件主题。
     * @param templateName 要使用的Thymeleaf模板名称。
     * @param templateVariables 用于填充HTML模板的变量集合。
     */
    void sendHtmlMail(String to, String subject, String templateName, Map<String, Object> templateVariables);
}
