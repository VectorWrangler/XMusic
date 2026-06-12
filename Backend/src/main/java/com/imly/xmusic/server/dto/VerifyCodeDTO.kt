package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class VerifyCodeDTO(
    @field:Schema(description = "待验证的邮箱", example = "user@example.com")
    @field:Email(message = "邮箱格式不正确")
    @field:NotBlank(message = "邮箱不能为空")
    val email: String,

    @field:Schema(description = "待验证的验证码", example = "123456")
    @field:NotBlank(message = "验证码不能为空")
    val code: String
)
