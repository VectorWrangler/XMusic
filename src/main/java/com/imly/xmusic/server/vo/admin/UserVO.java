package com.imly.xmusic.server.vo.admin;

import com.imly.xmusic.server.common.enums.user.UserStatus;
import com.imly.xmusic.server.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Schema(description = "用户管理视图对象")
public record UserVO(
        @Schema(description = "用户唯一标识ID", example = "1001")
        Long id,

        @Schema(description = "用户登录名", example = "xmusic_1001")
        String username,

        @Schema(description = "用户昵称", example = "音乐爱好者")
        String nickname,

        @Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
        String avatarUrl,

        @Schema(description = "用户状态")
        UserStatus status,

        @Schema(description = "用户邮箱", example = "123@a.com")
        String email,

        @Schema(description = "用户角色列表", example = "[\"user\"]")
        List<String> roleCodes,

        @Schema(description = "用户注册时间", example = "2020-01-15 10:30:00")
        LocalDateTime registerTime,

        @Schema(description = "最后登录时间", example = "2024-01-15 10:30:00")
        LocalDateTime lastLoginTime
) {
    public static UserVO from(User user) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getEmail(),
                Collections.emptyList(),
                user.getRegisterTime(),
                user.getLastLoginTime()
        );
    }

    public static UserVO fromWithRoles(User user, List<String> roleCodes) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getEmail(),
                roleCodes,
                user.getRegisterTime(),
                user.getLastLoginTime()
        );
    }

    // 批量转换
    public static List<UserVO> from(List<User> users) {
        return users.stream()
                .map(UserVO::from)
                .toList();
    }
}
