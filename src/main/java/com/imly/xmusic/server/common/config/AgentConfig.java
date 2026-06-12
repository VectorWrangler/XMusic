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

/**
 * Agent / Spring AI 配置。
 * <p>
 * 职责：
 * </p>
 * <ol>
 *   <li>创建 {@link ChatClient} Bean — 整个 Agent 模块的核心入口。</li>
 *   <li>注册 {@link com.imly.xmusic.server.service.impl.AgentServiceImpl} 中所有
 *       {@code @Tool} 方法为可调用工具。</li>
 *   <li>配置 System Prompt — 定义 Agent 的人格、能力和行为边界。</li>
 * </ol>
 *
 * <h3>ChatClient 生命周期</h3>
 * <p>
 * ChatClient 是无状态、线程安全的单例，由 Spring 容器管理。
 * 每次 {@code POST /agent/chat} 请求通过 {@code chatClient.prompt().user(...).call()}
 * 创建独立的对话上下文，不会跨请求共享对话历史。
 * </p>
 *
 * <h3>System Prompt 设计原则</h3>
 * <ul>
 *   <li>定义人格（热情的音乐发烧友）而非列出所有工具 — LLM 会从 Tool 注解自动读取能力。</li>
 *   <li>设置硬约束（不编造数据、登录提示）— 减少幻觉。</li>
 *   <li>中文 System Prompt 确保中文对话质量。</li>
 * </ul>
 *
 * @author XMusic Team
 * @see com.imly.xmusic.server.service.impl.AgentServiceImpl
 * @see com.imly.xmusic.server.controller.AgentController
 */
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
