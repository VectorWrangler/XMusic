package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

/** 前端传来的历史消息条目 */
data class HistoryMessage(
    val role: String,   // "user" | "assistant"
    val content: String
)

/** Agent 聊天请求：message 必填，history 和 userId 可选 */
@Schema(description = "Agent 聊天请求")
data class AgentChatDTO(
    @field:NotBlank(message = "消息不能为空")
    @field:Schema(description = "用户消息", example = "推荐一些好听的歌")
    val message: String,

    @field:Schema(description = "对话历史（最近 N 轮），每项含 role 和 content")
    val history: List<HistoryMessage>? = null,

    @field:Schema(description = "当前用户ID（可选）")
    val userId: Long? = null
)
