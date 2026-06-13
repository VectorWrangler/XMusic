package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.constants.RedisKeys;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.VerifyCodeTypeEnum;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.common.enums.user.UserStatus;
import com.imly.xmusic.server.dto.RefreshTokenDTO;
import com.imly.xmusic.server.dto.RegisterByMailDTO;
import com.imly.xmusic.server.common.utils.JwtUtil;
import com.imly.xmusic.server.common.utils.NicknameGenerator;
import com.imly.xmusic.server.common.utils.UsernameGenerator;
import com.imly.xmusic.server.dto.LoginDTO;
import com.imly.xmusic.server.dto.VerifyCodeDTO;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.service.AuthService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.service.VerificationCodeService;
import com.imly.xmusic.server.vo.auth.LoginVO;
import com.imly.xmusic.server.vo.auth.RefreshTokenVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final StringRedisTemplate redisTemplate;
    private final UsernameGenerator usernameGenerator;
    private final NicknameGenerator nicknameGenerator;
    private final VerificationCodeService codeService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    // 登录失败限制
    private static final int MAX_LOGIN_FAIL = 5;
    // 锁定15分钟
    private static final int LOCK_TIME = 15;

    @Value("${jwt.access-token-expiration:900000}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration:604800000}")
    private long refreshTokenExpiration;

    /**
     * 邮箱注册（带密码）
     */
    @Override
    public void registerByMail(RegisterByMailDTO registerDTO) {
        log.info("邮箱注册：{}", registerDTO.getEmail());

        if (userService.isEmailExists(registerDTO.getEmail())) {
            throw new BusinessException(ErrorCode.MAIL_ALREADY_EXIST);
        }

        VerifyCodeDTO codeDTO = new VerifyCodeDTO(registerDTO.getEmail(), registerDTO.getCode());
        boolean valid = codeService.verifyCode(codeDTO, VerifyCodeTypeEnum.REGISTER);
        if (!valid) {
            throw new BusinessException(ErrorCode.USER_CODE_ERROR);
        }

        User user = new User();
        user.setEmail(registerDTO.getEmail());
        user.setUsername(usernameGenerator.generate());
        user.setNickname(nicknameGenerator.generate());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

        userService.saveWithDefaultRole(user);

        log.info("用户注册成功：{}，email：{}", user.getUsername(), user.getEmail());
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String identifier = loginDTO.getIdentifier();
        String password = loginDTO.getPassword();
        String code = loginDTO.getCode();

        // 检查登录失败次数
        checkLoginFail(identifier);

        try {
            User user;
            String loginMethod;
            boolean isEmailLogin = isEmail(identifier);
            boolean hasPassword = password != null && !password.isBlank();
            boolean hasCode = code != null && !code.isBlank();

            if (isEmailLogin && hasCode) {
                user = loginWithEmailAndCode(identifier, code);
                loginMethod = "邮箱验证码";
            } else if (isEmailLogin && hasPassword) {
                user = loginWithEmailAndPassword(identifier, password);
                loginMethod = "邮箱密码";
            } else if (!isEmailLogin && hasPassword) {
                user = loginWithUsernameAndPassword(identifier, password);
                loginMethod = "用户名密码";
            } else if (!isEmailLogin && hasCode) {
                user = loginWithUsernameAndCode(identifier, code);
                loginMethod = "用户名验证码";
            } else {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER, "登录信息不完整");
            }

            clearLoginFail(identifier);

            // 获取用户角色列表
            List<String> roleCodes = userService.getUserRoleCodes(user.getId());
            List<UserRoleEnum> userRoles = roleCodes.stream()
                    .map(UserRoleEnum::getByValue)
                    .toList();

            // 生成 Access Token 和 Refresh Token
            String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), userRoles);
            String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

            // 存储 Refresh Token 到 Redis
            storeRefreshToken(refreshToken, user.getId());

            // 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userService.updateById(user);

            log.info("登录成功：{}，方式：{}，角色：{}", identifier, loginMethod, roleCodes);

            long expiresIn = accessTokenExpiration / 1000;
            return new LoginVO(accessToken, refreshToken, expiresIn);

        } catch (Exception e) {
            recordLoginFail(identifier);
            log.warn("登录失败：{}，原因：{}", identifier, e.getMessage());
            throw new BusinessException(ErrorCode.LOGIN_FAIL);
        }
    }

    @Override
    public LoginVO adminLoginWithPWD(LoginDTO loginDTO) {
        String identifier = loginDTO.getIdentifier();
        String password = loginDTO.getPassword();

        checkLoginFail(identifier);

        try {
            // 1. 密码登录校验
            if (password == null || password.isBlank()) {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER, "管理员登录需要密码");
            }

            // 2. 用户名/邮箱密码认证（兼容邮箱登录）
            User user;
            if (isEmail(identifier)) {
                user = loginWithEmailAndPassword(identifier, password);
            } else {
                user = loginWithUsernameAndPassword(identifier, password);
            }

            // 2. 获取用户角色
            List<String> roleCodes = userService.getUserRoleCodes(user.getId());
            List<UserRoleEnum> userRoles = roleCodes.stream()
                    .map(UserRoleEnum::getByValue)
                    .toList();

            // 3. 管理员权限校验
            if (!userRoles.contains(UserRoleEnum.ADMIN)) {
                log.warn("非管理员用户尝试登录后台：{}", identifier);
                throw new BusinessException(ErrorCode.PERMISSION_ERROR, "无管理员权限");
            }

            // 4. 清除失败记录
            clearLoginFail(identifier);

            // 5. 生成 Token
            String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), userRoles);
            String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

            // 6. 存储 Refresh Token
            storeRefreshToken(refreshToken, user.getId());

            // 7. 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userService.updateById(user);

            log.info("管理员登录成功：{}，角色：{}", identifier, roleCodes);

            long expiresIn = accessTokenExpiration / 1000;
            return new LoginVO(accessToken, refreshToken, expiresIn);

        } catch (BusinessException e) {
            // 业务异常直接抛出，同时记录失败次数（非认证失败类异常是否需要记录可酌情调整）
            recordLoginFail(identifier);
            log.warn("管理员登录失败（业务异常）：{}，原因：{}", identifier, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 其他未知异常包装为登录失败
            recordLoginFail(identifier);
            log.error("管理员登录异常：{}", identifier, e);
            throw new BusinessException(ErrorCode.LOGIN_FAIL);
        }
    }

    @Override
    public RefreshTokenVO refreshToken(RefreshTokenDTO refreshTokenDTO) {
        String refreshToken = refreshTokenDTO.getRefreshToken();

        // 1. 验证 Refresh Token
        Long userId = jwtUtil.validateRefreshToken(refreshToken);
        if (userId == null) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 2. 并发控制（使用 Redis 分布式锁）
        String lockKey = RedisKeys.REFRESH_LOCK + userId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new BusinessException(ErrorCode.OPERATION_TOO_FREQUENT);
        }

        try {
            // 3. 检查 Redis 中存储的 Refresh Token
            String storedToken = getRefreshToken(userId);
            if (storedToken == null || !storedToken.equals(refreshToken)) {
                throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
            }
            // 4. 获取用户信息并检查状态
            User user = userService.getById(userId);
            if (user == null) {
                throw new BusinessException(ErrorCode.USER_NOT_EXIST);
            }
            // 检查用户状态
            if (user.getStatus() != UserStatus.NORMAL) {
                throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
            }
            // 5. 获取用户角色
            List<String> roleCodes = userService.getUserRoleCodes(userId);
            List<UserRoleEnum> userRoles = roleCodes.stream()
                    .map(UserRoleEnum::getByValue)
                    .toList();

            // 6. 生成新的Token（Refresh Token 轮换）
            String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), userRoles);
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

            // 7. 存储新的 Refresh Token
            storeRefreshToken(newRefreshToken, userId);
            log.info("刷新 Token 成功，用户ID：{}", userId);

            return new RefreshTokenVO(newAccessToken, newRefreshToken, accessTokenExpiration / 1000);
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public void logout(Long userId) {
        removeRefreshToken(userId);
        log.info("用户退出登录，用户ID：{}", userId);
    }

    private User loginWithEmailAndCode(String email, String code) {
        VerifyCodeDTO codeDTO = new VerifyCodeDTO(email, code);
        boolean valid = codeService.verifyCode(codeDTO, VerifyCodeTypeEnum.LOGIN);
        if (!valid) {
            throw new BusinessException(ErrorCode.USER_CODE_ERROR);
        }

        User user = userService.getByEmail(email);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }
        return user;
    }

    private User loginWithEmailAndPassword(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userService.getByEmail(email);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }
        return user;
    }

    private User loginWithUsernameAndPassword(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userService.getByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }
        return user;
    }

    private User loginWithUsernameAndCode(String username, String code) {
        User user = userService.getByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }
        return loginWithEmailAndCode(user.getEmail(), code);
    }

    /**
     * 存储 Refresh Token
     */
    private void storeRefreshToken(String refreshToken, Long userId) {
        String key = RedisKeys.REFRESH_TOKEN + userId;
        redisTemplate.opsForValue().set(key, refreshToken, refreshTokenExpiration, TimeUnit.MILLISECONDS);
        log.info("Refresh Token 已存储，用户ID：{}", userId);
    }

    /**
     * 获取 Refresh Token
     */
    private String getRefreshToken(Long userId) {
        String key = RedisKeys.REFRESH_TOKEN + userId;
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除 Refresh Token
     */
    private void removeRefreshToken(Long userId) {
        String key = RedisKeys.REFRESH_TOKEN + userId;
        redisTemplate.delete(key);
        log.info("Refresh Token 已删除，用户ID：{}", userId);
    }

    /**
     * 检查登录失败次数
     */
    private void checkLoginFail(String identifier) {
        String key = RedisKeys.LOGIN_FAIL + identifier;
        String countStr = redisTemplate.opsForValue().get(key);

        if (countStr != null) {
            long count = Long.parseLong(countStr);
            if (count >= MAX_LOGIN_FAIL) {
                long ttl = redisTemplate.getExpire(key, TimeUnit.MINUTES);
                throw new BusinessException(ErrorCode.TOO_FREQUENT_REQUEST, "登录失败次数过多，请" + ttl + "分钟后再试");
            }
        }
    }

    /**
     * 记录登录失败次数
     */
    private void recordLoginFail(String identifier) {
        String key = RedisKeys.LOGIN_FAIL + identifier;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            redisTemplate.expire(key, LOCK_TIME, TimeUnit.MINUTES);
        }
    }

    /**
     * 清除登录失败记录
     */
    private void clearLoginFail(String identifier) {
        String key = RedisKeys.LOGIN_FAIL + identifier;
        redisTemplate.delete(key);
    }

    private boolean isEmail(String identifier) {
        return identifier != null &&
                identifier.contains("@") &&
                identifier.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}