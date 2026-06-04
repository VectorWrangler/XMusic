package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "用户信息视图对象")
data class SimpleUserInfoVO(
    @field:Schema(description = "用户唯一标识ID", example = "1001")
    val userId: Long? = null,

    @field:Schema(description = "用户登录名", example = "xmusic_1001")
    val userName: String? = null,

    @field:Schema(description = "用户昵称", example = "音乐爱好者")
    val nickname: String? = null,

    @field:Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
    val avatarUrl: String? = null
)
