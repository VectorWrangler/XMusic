package io.github.vector_wrangler.xmusic_server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录返回视图对象
 * 封装登录成功后的令牌、过期时间和用户基础信息
 */
@Schema(description = "登录返回结果，包含令牌、过期时间和用户基础信息")
public record LoginVO(
        @Schema(
                description = "登录令牌（JWT），前端需携带该令牌发起后续请求",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoieG11c2ljIn0.xxx",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String token,

        @Schema(
                description = "令牌过期时间（单位：秒），前端可据此提前刷新令牌",
                example = "7200",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        Long expireTime,

        @Schema(
                description = "用户基础信息（屏蔽敏感字段）",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        UserVO user
) {

}