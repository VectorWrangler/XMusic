package com.imly.xmusic.server.service;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.HashMap;
import java.util.Map;

// 核心注解：启动Spring容器，加载所有Bean（包括MailService）
@SpringBootTest
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class MailServiceTest {

    private final MailService mailService;


    @Test
    void testSendHtmlMailSuccess() {
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("code", "987623");

        // 不抛出异常即成功
        mailService.sendHtmlMail(
                "2128048991@qq.com",
                "XMusic 验证码",
                "verification-code",
                templateVariables
        );

        System.out.println("HTML邮件发送成功");
    }
}
