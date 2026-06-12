package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "登录请求")
data class AdminPWDLoginDTO(
    @field:Schema(description = "用户名")
    @field:NotBlank(message = "账号不能为空")
    val userName: String,

    @field:Schema(description = "密码")
    val password: String? = null
)
