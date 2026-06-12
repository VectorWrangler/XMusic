package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "登录请求")
data class LoginDTO(
    @field:Schema(description = "用户名或邮箱")
    @field:NotBlank(message = "账号不能为空")
    val identifier: String,

    @field:Schema(description = "密码（与验证码二选一）")
    val password: String? = null,

    @field:Schema(description = "验证码（与密码二选一）")
    val code: String? = null
)
