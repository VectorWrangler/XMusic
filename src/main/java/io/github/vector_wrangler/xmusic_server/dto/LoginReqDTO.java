package io.github.vector_wrangler.xmusic_server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "登录请求")
public record LoginReqDTO (
        @Schema(description = "用户名或邮箱")
        @NotBlank(message = "账号不能为空")
        String identifier,

        @Schema(description = "密码（与验证码二选一）")
        String password,

        @Schema(description = "验证码（与密码二选一）")
        String code
) {
}
