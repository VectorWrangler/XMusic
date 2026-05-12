package com.imly.xmusic.server.vo.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 刷新令牌返回视图对象
 */
@Schema(description = "刷新令牌返回结果")
public record RefreshTokenVO(
        @Schema(description = "新的访问令牌")
        String accessToken,

        @Schema(description = "新的刷新令牌")
        String refreshToken,

        @Schema(description = "新的访问令牌过期时间（秒）", example = "900")
        Long expiresIn
) {}
