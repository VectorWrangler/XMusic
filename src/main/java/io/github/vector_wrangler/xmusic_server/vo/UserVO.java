package io.github.vector_wrangler.xmusic_server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 *
 * @param id
 * @param username
 * @param nickname
 * @param role
 * @param avatarUrl
 */
@Schema(description = "用户视图对象，包含前端展示所需的核心用户信息")
public record UserVO(
        @Schema(
                description = "用户唯一标识ID",
                example = "1001",
                requiredMode = Schema.RequiredMode.REQUIRED // 标记为必返字段
        )
        Long id,

        @Schema(
                description = "用户登录名（唯一不可修改）",
                example = "xmusic_1001",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String username,

        @Schema(
                description = "用户昵称（前端展示优先）",
                example = "音乐爱好者",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String nickname,

        @Schema(
                description = "用户角色（用于前端权限控制）",
                example = "user",
                allowableValues = {"user", "admin"}, // 限定可选值
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String role,

        @Schema(
                description = "用户头像URL（为空时使用默认头像）",
                example = "https://xmusic.com/avatar/default_1001.jpg",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED // 非必返字段
        )
        String avatarUrl,

        @Schema(
                description = "最后登录时间",
                example = "2024-01-15 10:30:00",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        LocalDateTime lastLoginTime

) {

}