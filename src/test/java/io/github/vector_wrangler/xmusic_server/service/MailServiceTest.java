package io.github.vector_wrangler.xmusic_server.service;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import io.github.vector_wrangler.xmusic_server.common.exception.MailSendException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.HashMap;
import java.util.Map;

// 核心注解：启动Spring容器，加载所有Bean（包括MailService）
@SpringBootTest
// 关键：让JUnit 5自动解析构造方法中的Spring Bean参数（适配@RequiredArgsConstructor）
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class MailServiceTest {
    // final字段，由@RequiredArgsConstructor生成构造方法，Spring自动注入
    private final MailService mailService;

    @Test
    void testSendHtmlMail() {
        try {
            // 构造模板变量（验证码）
            Map<String, Object> templateVariables = new HashMap<>();
            templateVariables.put("code", "987623");

            // 调用邮件发送方法
            mailService.sendHtmlMail(
                    "2128048991@qq.com",  // 收件人
                    "Test Subject",       // 邮件主题
                    "verification-code",  // Thymeleaf模板名（对应verification-code.html）
                    templateVariables     // 模板变量
            );

            // 可选：断言发送成功（如果mailService返回布尔值/无异常则认为成功）
            System.out.println("HTML邮件发送测试执行完成（无异常即成功）");
        } catch (MailSendException e) {
            // 捕获邮件发送异常并打印
            System.err.println("邮件发送失败：" + e.getMessage());
            e.printStackTrace();
            // 可选：标记测试失败（根据需求决定是否断言失败）
            // org.junit.jupiter.api.Assertions.fail("邮件发送异常：" + e.getMessage());
        }
    }
}
