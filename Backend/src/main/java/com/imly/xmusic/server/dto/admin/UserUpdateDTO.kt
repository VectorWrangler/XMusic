package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "用户更新请求（所有字段可选，只更新非 null 字段）")
data class UserUpdateDTO(
    @field:Schema(description = "用户名")
    val username: String? = null,

    @field:Schema(description = "昵称")
    val nickname: String? = null,

    @field:Schema(description = "邮箱")
    val email: String? = null,

    @field:Schema(description = "用户状态")
    val status: String? = null,

    @field:Schema(description = "角色代码列表（传 null 表示不修改角色）")
    val roleCodes: List<String>? = null
)
