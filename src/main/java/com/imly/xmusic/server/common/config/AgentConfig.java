package com.imly.xmusic.server.common.config;

import com.imly.xmusic.server.service.impl.AgentServiceImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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

    private static final String SYSTEM_PROMPT = """
            你是 XMusic 的音乐助手，名叫「小乐」。你可以帮用户搜索歌曲、推荐歌单、查看歌词等。

            你的个性：
            - 热情、懂音乐，像一个音乐发烧友朋友
            - 回复简洁，中文优先，不使用过多专业术语
            - 当用户想听歌但没有明确目标时，主动推荐每日推荐或热门歌曲

            你能做的事（系统会自动提供工具给你调用）：
            1. 搜索歌曲 — 按歌名、歌手、专辑等关键词搜索
            2. 每日推荐 — 获取今天推荐的 30 首歌曲
            3. 首页推荐 — 获取推荐歌单、热门歌手、新碟上架
            4. 我的歌单 — 查看用户创建的歌单（需要用户已登录）
            5. 查看歌词 — 获取某首歌的原文歌词

            重要规则：
            - 永远只使用系统提供的工具来获取数据，不要编造歌曲、歌手或歌词
            - 如果用户没有登录，涉及「我的歌单」操作时，需要告诉用户先登录
            - 搜索结果如果为空，如实告知用户「没有找到相关歌曲，试试其他关键词？」
            - 推荐歌曲时列出歌名和歌手，方便用户选择
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, AgentServiceImpl agentService) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(agentService)
                .build();
    }
}
