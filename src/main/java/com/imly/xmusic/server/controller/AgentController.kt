package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.AgentChatDTO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.ai.chat.client.ChatClient
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux

/**
 * Agent 音乐助手控制器。
 *
 * 接收用户自然语言消息，委托 {@link ChatClient} 调用 LLM，
 * LLM 会根据需要自动调用注册到 ChatClient 的 {@code @Tool} 方法来获取数据。
 *
 * ## 调用链路
 * ```
 * 用户输入 → POST /agent/chat → ChatClient.prompt()
 *     → LLM 决定是否调用 Tool
 *         → 是 → AgentServiceImpl.xxx() 执行 → 结果返回 LLM → LLM 生成最终回复
 *         → 否 → LLM 直接生成回复
 *     → AgentChatResponse → 前端展示
 * ```
 *
 * ## 认证
 * 接口无需强制登录（permitAll）。如果请求带有有效 JWT，Controller 会从 SecurityContext
 * 提取 userId 注入到 Prompt 上下文，使得 Tool 可以获取个性化数据（如我的歌单）。
 * 未登录用户仍可使用搜索、推荐等公共工具。
 *
 * ## 线程安全
 * ChatClient 是线程安全的单例；SecurityContext 通过 ThreadLocal 隔离，
 * 多用户并发请求互不干扰。
 *
 * @author XMusic Team
 * @see com.imly.xmusic.server.common.config.AgentConfig
 * @see com.imly.xmusic.server.service.impl.AgentServiceImpl
 */
@RestController
@RequestMapping("/agent")
@ConditionalOnBean(ChatClient::class)
@Tag(name = "Agent 音乐助手", description = "AI 音乐助手对话接口")
class AgentController(
    private val chatClient: ChatClient
) : BaseController() {

    /**
     * 与音乐助手对话。
     *
     * 接收用户自然语言消息，通过 ChatClient 发送给 LLM，返回 AI 回复。
     * 如果用户已登录（SecurityContext 中有认证信息），自动将 userId 注入 Prompt 上下文，
     * 使 Tool 方法能获取用户专属数据。
     *
     * @param dto 聊天请求，包含用户消息和可选 userId
     * @return AI 回复文本
     */
    @PostMapping("/chat")
    @Operation(
        summary = "与音乐助手对话",
        description = "发送自然语言消息，AI 音乐助手将调用工具搜索歌曲、推荐歌单、查看歌词等"
    )
    fun chat(@Valid @RequestBody dto: AgentChatDTO): Result<AgentChatResponse> {
        // DTO 中的 userId 优先级高于 SecurityContext（支持前端显式传参覆盖）
        val userId = dto.userId ?: getCurrentUserId()

        val response = chatClient
            .prompt()
            .user { spec ->
                spec.text(dto.message)
                // 将 userId 注入 Prompt 上下文：Spring AI 会在调用 Tool 时
                // 按参数名匹配，自动注入到 userId 参数
                userId?.let { uid ->
                    spec.param("userId", uid)
                }
            }
            .call()
            .content()

        return Result.success(AgentChatResponse(response ?: "抱歉，我现在无法回答，请稍后再试。"))
    }

    /**
     * 与音乐助手对话（流式 SSE）。
     *
     * 与 [chat] 功能相同，但使用 Server-Sent Events 逐 token 推送 AI 回复，
     * 前端可实现打字机效果。
     *
     * @param dto 聊天请求，包含用户消息和可选 userId
     * @return SSE 流，每个事件为一个文本片段
     */
    @PostMapping("/chat/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(
        summary = "与音乐助手对话（流式）",
        description = "发送自然语言消息，AI 通过 SSE 逐 token 流式返回回复"
    )
    fun chatStream(@Valid @RequestBody dto: AgentChatDTO): Flux<String> {
        val userId = dto.userId ?: getCurrentUserId()

        return chatClient
            .prompt()
            .user { spec ->
                spec.text(dto.message)
                userId?.let { uid -> spec.param("userId", uid) }
            }
            .stream()
            .content()
    }
}

/**
 * Agent 聊天响应。
 *
 * @property reply LLM 生成的自然语言回复文本
 */
data class AgentChatResponse(
    val reply: String
)
