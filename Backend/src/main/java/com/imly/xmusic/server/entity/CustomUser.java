package com.imly.xmusic.server.entity;


import com.imly.xmusic.server.common.enums.user.UserStatus;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义用户详情（用于 Spring Security 认证）
 * 注意：这不是数据库实体类，仅用于安全上下文
 */
@Data
@Builder
public class CustomUser implements UserDetails {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String password;
    private String avatarUrl;
    private List<String> roleCodes;
    private LocalDateTime lastLoginTime;
    private UserStatus status;

    // 显式声明 getId()，供 Kotlin 编译器可见（Lombok @Data 生成的 getter Kotlin 无法识别）
    public Long getId() {
        return id;
    }

    @NonNull
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return List.of();
        }
        return roleCodes.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return password;
    }

    @NonNull
    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return !UserStatus.BANNED.equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return !UserStatus.DISABLED.equals(status);
    }

    public boolean isNormal() {
        return UserStatus.NORMAL.equals(status);
    }
}
