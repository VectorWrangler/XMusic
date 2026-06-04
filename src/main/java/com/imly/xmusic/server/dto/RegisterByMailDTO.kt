package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * 邮箱注册请求DTO
 */
@Schema(description = "邮箱注册请求")
data class RegisterByMailDTO(
    @field:Schema(description = "邮箱", example = "user@example.com")
    @field:NotBlank(message = "邮箱不能为空")
    @field:Email(message = "邮箱格式不正确")
    val email: String,

    @field:Schema(description = "验证码", example = "123456")
    @field:NotBlank(message = "验证码不能为空")
    @field:Size(min = 6, max = 6, message = "验证码必须为6位")
    val code: String,

    @field:Schema(description = "密码", example = "Password@123")
    @field:NotBlank(message = "密码不能为空")
    @field:Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,20}\$",
        message = "密码必须包含字母、数字和特殊符号，长度8-20位"
    )
    val password: String
)
