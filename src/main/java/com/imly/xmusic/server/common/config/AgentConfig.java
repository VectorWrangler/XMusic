package com.imly.xmusic.server.common.config;

import com.imly.xmusic.server.service.impl.AgentServiceImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** ChatClient Bean 配置：加载 System Prompt、注册 @Tool 方法，未配置 API key 时自动降级 */
@Configuration
@ConditionalOnProperty(name = "spring.ai.openai.api-key")
public class AgentConfig {

    @Value("classpath:prompts/system-prompt.md")
    private Resource systemPromptResource;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, AgentServiceImpl agentService) throws IOException {
        String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        return builder
                .defaultSystem(systemPrompt)
                .defaultTools(agentService)
                .build();
    }
}
