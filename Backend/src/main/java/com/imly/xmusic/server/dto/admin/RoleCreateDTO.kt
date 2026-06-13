package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "创建角色请求")
data class RoleCreateDTO(
    @field:Schema(description = "角色名称", example = "普通用户")
    @field:NotBlank(message = "角色名称不能为空")
    val name: String,

    @field:Schema(description = "角色代码", example = "user")
    @field:NotBlank(message = "角色代码不能为空")
    val code: String
)
