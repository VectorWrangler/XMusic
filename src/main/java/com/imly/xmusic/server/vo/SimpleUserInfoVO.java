package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户信息视图对象")
public record SimpleUserInfoVO(
        @Schema(description = "用户唯一标识ID", example = "1001")
        Long userId,

        @Schema(description = "用户登录名", example = "xmusic_1001")
        String userName,

        @Schema(description = "用户昵称", example = "音乐爱好者")
        String nickname,

        @Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
        String avatarUrl
) {}