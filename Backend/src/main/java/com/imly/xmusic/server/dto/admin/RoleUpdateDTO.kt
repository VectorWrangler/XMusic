package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "更新角色请求")
data class RoleUpdateDTO(
    @field:Schema(description = "角色名称", example = "超级管理员")
    @field:NotBlank(message = "角色名称不能为空")
    val name: String
)
