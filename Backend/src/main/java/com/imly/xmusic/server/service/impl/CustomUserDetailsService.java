package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.enums.user.UserStatus;
import com.imly.xmusic.server.entity.CustomUser;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @NonNull
    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        // 支持用户名或邮箱登录
        User user = userService.getByIdentifier(username);

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查用户状态
        if (UserStatus.BANNED.equals(user.getStatus())) {
            log.warn("用户已被封禁: {}", username);
            throw new UsernameNotFoundException("用户已被封禁");
        }

        if (UserStatus.DISABLED.equals(user.getStatus())) {
            log.warn("用户已被禁用: {}", username);
            throw new UsernameNotFoundException("用户已被禁用");
        }

        // 获取用户角色列表
        List<String> roleCodes = userService.getUserRoleCodes(user.getId());

        log.debug("用户 {} 登录，角色: {}", username, roleCodes);

        return CustomUser.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .password(user.getPassword() != null ? user.getPassword() : "")
                .avatarUrl(user.getAvatarUrl())
                .roleCodes(roleCodes)
                .lastLoginTime(user.getLastLoginTime())
                .status(user.getStatus())
                .build();
    }
}