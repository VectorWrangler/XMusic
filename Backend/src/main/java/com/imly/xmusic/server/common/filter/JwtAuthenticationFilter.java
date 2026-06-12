package com.imly.xmusic.server.common.filter;

import com.imly.xmusic.server.common.utils.DesensitizationUtil;
import com.imly.xmusic.server.common.utils.JwtUtil;
import com.imly.xmusic.server.entity.CustomUser;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {

        String token = extractToken(request);
        log.info("Token：{}", DesensitizationUtil.maskToken(token));
        log.info("客户端IP: {}",DesensitizationUtil.maskIp(request.getRemoteAddr()));

        if (token != null) {
            boolean validate = jwtUtil.validateAccessToken(token);
            log.info("Token校验结果：{}", validate);

            if (validate) {
                String username = jwtUtil.getUsernameFromToken(token);
                log.info("用户名：{}", DesensitizationUtil.maskUsername(username));

                // 查询数据库业务用户
                User dbUser = userService.getByIdentifier(username);
                if (dbUser == null) {
                    chain.doFilter(request, response);
                    return;
                }

                // 封装安全认证用户CustomUser
                List<String> roleCodes = userService.getUserRoleCodes(dbUser.getId());
                CustomUser customUser = CustomUser.builder()
                        .id(dbUser.getId())
                        .username(dbUser.getUsername())
                        .nickname(dbUser.getNickname())
                        .email(dbUser.getEmail())
                        .password(dbUser.getPassword() != null ? dbUser.getPassword() : "")
                        .avatarUrl(dbUser.getAvatarUrl())
                        .roleCodes(roleCodes)
                        .lastLoginTime(dbUser.getLastLoginTime())
                        .status(dbUser.getStatus())
                        .build();

                List<SimpleGrantedAuthority> authorities = roleCodes.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                        .collect(Collectors.toList());

                // 存入CustomUser作为认证主体
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(customUser, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}