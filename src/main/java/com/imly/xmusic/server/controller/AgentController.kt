package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.AgentChatDTO
import com.imly.xmusic.server.dto.HistoryMessage
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.UserMessage
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux

/** Agent 对话接口：接收用户消息，委托 ChatClient 调用 LLM（支持非流式和 SSE 流式） */
@RestController
@RequestMapping("/agent")
@ConditionalOnBean(ChatClient::class)
@Tag(name = "Agent 音乐助手", description = "AI 音乐助手对话接口")
class AgentController(
    private val chatClient: ChatClient
) : BaseController() {

    @PostMapping("/chat")
    @Operation(summary = "与音乐助手对话")
    fun chat(@Valid @RequestBody dto: AgentChatDTO): Result<AgentChatResponse> {
        val userId = dto.userId ?: getCurrentUserId()
        val historyMessages = toMessages(dto.history)

        val response = chatClient
            .prompt()
            .messages(historyMessages)
            .user { spec ->
                spec.text(dto.message)
                userId?.let { uid -> spec.param("userId", uid) }
            }
            .call()
            .content()

        return Result.success(AgentChatResponse(response ?: "抱歉，我现在无法回答，请稍后再试。"))
    }

    @PostMapping("/chat/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(summary = "与音乐助手对话（流式）")
    fun chatStream(@Valid @RequestBody dto: AgentChatDTO): Flux<String> {
        val userId = dto.userId ?: getCurrentUserId()
        val historyMessages = toMessages(dto.history)

        return chatClient
            .prompt()
            .messages(historyMessages)
            .user { spec ->
                spec.text(dto.message)
                userId?.let { uid -> spec.param("userId", uid) }
            }
            .stream()
            .content()
    }

    /** 将前端传来的历史消息转换为 Spring AI Message 列表 */
    private fun toMessages(history: List<HistoryMessage>?): List<Message> {
        if (history == null) return emptyList()
        return history.mapNotNull { h ->
            when (h.role) {
                "user" -> UserMessage(h.content)
                "assistant" -> AssistantMessage(h.content)
                else -> null
            }
        }
    }
}

data class AgentChatResponse(val reply: String)
