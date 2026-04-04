package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.enums.user.UserStatusEnum;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        // 支持用户名或邮箱登录
        User user = userService.getByIdentifier(username);

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查用户状态
        if (UserStatusEnum.BANNED.getValue().equals(user.getStatus())) {
            log.warn("用户已被封禁: {}", username);
            throw new UsernameNotFoundException("用户已被封禁");
        }

        if (UserStatusEnum.DISABLED.getValue().equals(user.getStatus())) {
            log.warn("用户已被禁用: {}", username);
            throw new UsernameNotFoundException("用户已被禁用");
        }

        // 获取用户角色列表
        List<String> roleCodes = userService.getUserRoleCodes(user.getId());

        // 构建权限列表
        List<SimpleGrantedAuthority> authorities = roleCodes.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());

        log.debug("用户 {} 登录，角色: {}", username, roleCodes);

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword() != null ? user.getPassword() : "")
                .authorities(authorities)
                .accountLocked(UserStatusEnum.BANNED.getValue().equals(user.getStatus()))
                .disabled(UserStatusEnum.DISABLED.getValue().equals(user.getStatus()))
                .build();
    }
}