package com.imly.xmusic.server.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "登录请求")
public record AdminPWDLoginDTO (
        @Schema(description = "用户名")
        @NotBlank(message = "账号不能为空")
        String userName,

        @Schema(description = "密码")
        String password
) {
}
