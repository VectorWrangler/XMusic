package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

/**
 * Agent 聊天请求 DTO。
 *
 * 前端将用户输入的消息发送到 {@code POST /agent/chat}，后端基于此 DTO 构建 Spring AI Prompt。
 *
 * ## 字段说明
 * - {@code message} — 必填，用户输入的自然语言文本。
 * - {@code userId} — 可选，显式指定用户身份。未传时后端从 JWT SecurityContext 自动提取。
 *   前端在用户已登录状态下建议传入，避免依赖 Cookie/Header 认证链路。
 *
 * @see com.imly.xmusic.server.controller.AgentController
 */
@Schema(description = "Agent 聊天请求")
data class AgentChatDTO(
    @field:NotBlank(message = "消息不能为空")
    @field:Schema(description = "用户消息", example = "推荐一些好听的歌")
    val message: String,

    @field:Schema(description = "当前用户ID（可选，登录后传入以获取个性化推荐；未传时后端尝试从 JWT 获取）")
    val userId: Long? = null
)
