package com.imly.xmusic.server.vo.auth;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户信息视图对象")
public record UserInfoVO(
        @Schema(description = "用户唯一标识ID", example = "1001")
        Long userId,

        @Schema(description = "用户登录名", example = "xmusic_1001")
        String userName,

        @Schema(description = "用户昵称", example = "音乐爱好者")
        String nickname,

        @Schema(description = "用户角色列表", example = "[\"user\"]")
        List<String> roles,

        @Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
        String avatarUrl,

        @Schema(description = "最后登录时间", example = "2024-01-15 10:30:00")
        LocalDateTime lastLoginTime
) {}