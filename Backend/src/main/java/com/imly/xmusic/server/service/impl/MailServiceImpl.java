package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.service.MailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty("spring.mail.host")
public class MailServiceImpl implements MailService {
    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.from}")
    private String fromMail;
    @Value("${spring.mail.from-name}")
    private String fromName;

    @Override
    public void sendHtmlMail(String to, String subject, String templateName, Map<String, Object> templateVariables) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromMail);
            helper.setFrom(new InternetAddress(fromMail, fromName, "UTF-8"));
            helper.setTo(to);
            helper.setSubject(subject);

            Context context = new Context();
            if (templateVariables != null) {
                context.setVariables(templateVariables);
            }
            String html = templateEngine.process(templateName, context);
            helper.setText(html, true);

            javaMailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new BusinessException(ErrorCode.MAIL_SEND_ERROR);
        }
    }
}
