package io.github.vector_wrangler.xmusic_server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerifyCodeDTO(

        @Schema(description = "待验证的邮箱", example = "user@example.com")
        @Email(message = "邮箱格式不正确")
        @NotBlank(message = "邮箱不能为空")
        String email,

        @Schema(description = "待验证的验证码", example = "123456")
        @NotBlank(message = "验证码不能为空")
        String code
) {
}
