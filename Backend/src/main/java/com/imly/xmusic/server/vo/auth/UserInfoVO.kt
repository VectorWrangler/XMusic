package com.imly.xmusic.server.vo.auth

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "用户信息视图对象")
data class UserInfoVO(
    @field:Schema(description = "用户唯一标识ID", example = "1001")
    val userId: Long? = null,

    @field:Schema(description = "用户登录名", example = "xmusic_1001")
    val userName: String? = null,

    @field:Schema(description = "用户昵称", example = "音乐爱好者")
    val nickname: String? = null,

    @field:Schema(description = "用户角色列表", example = "[\"user\"]")
    val roles: List<String>? = null,

    @field:Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
    val avatarUrl: String? = null,

    @field:Schema(description = "最后登录时间", example = "2024-01-15 10:30:00")
    val lastLoginTime: LocalDateTime? = null
)
