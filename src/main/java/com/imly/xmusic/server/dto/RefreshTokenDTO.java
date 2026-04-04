package com.imly.xmusic.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 刷新令牌请求DTO
 */
@Schema(description = "刷新令牌请求")
public record RefreshTokenDTO(
        @Schema(description = "刷新令牌", example = "eyJhbGciOiJIUzI1NiJ9.yyy")
        @NotBlank(message = "刷新令牌不能为空")
        String refreshToken
) {}
