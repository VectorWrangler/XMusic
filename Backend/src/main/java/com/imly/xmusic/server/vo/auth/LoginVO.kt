package com.imly.xmusic.server.vo.auth

import io.swagger.v3.oas.annotations.media.Schema

/**
 * 登录返回视图对象
 */
@Schema(description = "登录返回结果，包含访问令牌、刷新令牌、过期时间和用户基础信息")
data class LoginVO(
    @field:Schema(
        description = "访问令牌（Access Token），用于API请求鉴权，有效期较短",
        example = "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoieG11c2ljIn0.xxx",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val accessToken: String,

    @field:Schema(
        description = "刷新令牌（Refresh Token），用于获取新的Access Token，有效期较长",
        example = "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInR5cGUiOiJyZWZyZXNoIn0.yyy",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val refreshToken: String,

    @field:Schema(
        description = "访问令牌过期时间（单位：秒）",
        example = "900",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val expiresIn: Long
)
