package io.github.vector_wrangler.xmusic_server.thymeleaf;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试thymeleaf验证码渲染功能
 */
@SpringBootTest
public class VerificationCodeTemplateTest {

    @Autowired
    private TemplateEngine templateEngine;

    @Test
    void testTemplateRenderWithCode() {
        // 1. 准备测试数据
        String testCode = "123456";
        Context context = new Context();
        context.setVariable("code", testCode);

        // 2. 渲染模板（直接用容器的TemplateEngine，无需手动初始化）
        String renderedHtml = templateEngine.process("verification-code", context);

        // 3. 验证结果
        assertNotNull(renderedHtml);
        assertTrue(renderedHtml.contains(testCode));
        assertTrue(renderedHtml.contains("5分钟内有效，请勿泄露"));
        assertTrue(renderedHtml.contains("123456"));
    }
}