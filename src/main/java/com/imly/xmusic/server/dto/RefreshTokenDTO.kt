package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

/**
 * 刷新令牌请求DTO
 */
@Schema(description = "刷新令牌请求")
data class RefreshTokenDTO(
    @field:Schema(description = "刷新令牌", example = "eyJhbGciOiJIUzI1NiJ9.yyy")
    @field:NotBlank(message = "刷新令牌不能为空")
    val refreshToken: String
)
