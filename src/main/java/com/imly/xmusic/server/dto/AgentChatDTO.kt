package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

/** Agent 聊天请求：message 必填，userId 可选（未传时从 JWT 自动提取） */
@Schema(description = "Agent 聊天请求")
data class AgentChatDTO(
    @field:NotBlank(message = "消息不能为空")
    @field:Schema(description = "用户消息", example = "推荐一些好听的歌")
    val message: String,

    @field:Schema(description = "当前用户ID（可选）")
    val userId: Long? = null
)
