package io.github.vector_wrangler.xmusic_server.service.impl;

import io.github.vector_wrangler.xmusic_server.common.RedisKeys;
import io.github.vector_wrangler.xmusic_server.common.enums.VerifyCodeTypeEnum;
import io.github.vector_wrangler.xmusic_server.utils.BusinessExceptionFactory;
import io.github.vector_wrangler.xmusic_server.utils.JwtUtil;
import io.github.vector_wrangler.xmusic_server.utils.NicknameGenerator;
import io.github.vector_wrangler.xmusic_server.utils.UsernameGenerator;
import io.github.vector_wrangler.xmusic_server.dto.LoginReqDTO;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.entity.User;
import io.github.vector_wrangler.xmusic_server.service.AuthService;
import io.github.vector_wrangler.xmusic_server.service.MailService;
import io.github.vector_wrangler.xmusic_server.service.UserService;
import io.github.vector_wrangler.xmusic_server.service.VerificationCodeService;
import io.github.vector_wrangler.xmusic_server.vo.LoginVO;
import io.github.vector_wrangler.xmusic_server.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // 登录失败限制
    private static final int MAX_LOGIN_FAIL = 5;
    // 锁定15分钟
    private static final int LOCK_TIME = 15;

    @Value("${jwt.expiration:604800000}")
    private long jwtExpiration;

    /**
     * 邮箱注册（无密码）
     *
     * @param codeDTO 邮箱及验证码
     */
    @Override
    public void regWithMail(VerifyCodeDTO codeDTO) {
        log.info("邮箱注册：{}", codeDTO.email());

        if (userService.isEmailExists(codeDTO.email())) {
            throw BusinessExceptionFactory.mailAlreadyExist(codeDTO.email());
        }

        boolean valid = codeService.verifyCode(codeDTO, VerifyCodeTypeEnum.REGISTER);
        if (!valid) {
            throw BusinessExceptionFactory.codeError();
        }

        User user = new User();
        user.setEmail(codeDTO.email());
        user.setUsername(usernameGenerator.generate());
        user.setNickname(nicknameGenerator.generate());
        userService.save(user);

        log.info("用户注册成功：{}，email：{}", user.getUsername(), user.getEmail());
    }


    @Override
    public LoginVO login(LoginReqDTO loginDTO) {
        String identifier = loginDTO.identifier();
        String password = loginDTO.password();
        String code = loginDTO.code();

        // 检查登录失败次数
        checkLoginFail(loginDTO.identifier());

        try {
            User user;
            String loginMethod;

            if (isEmail(identifier) && code != null) {
                user = loginWithEmailAndCode(identifier, code);
                loginMethod = "邮箱验证码";
            } else if (isEmail(identifier) && password != null) {
                user = loginWithEmailAndPassword(identifier, password);
                loginMethod = "邮箱密码";
            } else if (!isEmail(identifier) && password != null) {
                user = loginWithUsernameAndPassword(identifier, password);
                loginMethod = "用户名密码";
            } else if (!isEmail(identifier) && code != null) {
                user = loginWithUsernameAndCode(identifier, code);
                loginMethod = "用户名验证码";
            } else {
                throw BusinessExceptionFactory.invalidParameter("登录信息不完整");
            }

            clearLoginFail(identifier);

            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

            log.info("登录成功：{}，方式{}", identifier, loginMethod);

            UserVO userVO = new UserVO(
                    user.getId(),
                    user.getUsername(),
                    user.getNickname(),
                    user.getRole().name(),
                    null,
                    user.getLastLoginTime()
            );
            return new LoginVO(token, jwtExpiration, userVO);
        } catch (Exception e) {
            recordLoginFail(identifier);
            log.warn("登录失败：{}，原因：{}",identifier,e.getMessage());
            throw BusinessExceptionFactory.loginFail();
        }
    }


    private User loginWithEmailAndCode(String identifier, String code) {
        VerifyCodeDTO codeDTO = new VerifyCodeDTO(identifier, code);
        boolean valid = codeService.verifyCode(codeDTO, VerifyCodeTypeEnum.LOGIN);
        if (!valid) {
            throw BusinessExceptionFactory.codeError();
        }

        User user = userService.lambdaQuery().eq(User::getEmail, identifier).one();
        if (user == null) {
            throw BusinessExceptionFactory.userNotExist(identifier);
        }
        return user;
    }

    private User loginWithEmailAndPassword(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return userService.lambdaQuery().eq(User::getEmail, email).one();
    }

    private User loginWithUsernameAndPassword(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return userService.lambdaQuery().eq(User::getUsername, username).one();
    }

    private User loginWithUsernameAndCode(String username, String code) {
        User user = userService.lambdaQuery().eq(User::getUsername, username).one();
        if (user == null) {
            throw BusinessExceptionFactory.userNotExist(username);
        }
        return loginWithEmailAndCode(user.getEmail(), code);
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
                throw BusinessExceptionFactory.loginFailTooManyTimes("登录失败次数过多，请" + ttl + "分钟后再试");
            }
        }
    }

    /**
     * 记录登录失败次数
     *
     * @param identifier 账号
     */
    private void recordLoginFail(String identifier) {
        String key = RedisKeys.LOGIN_FAIL + identifier;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            // 若是第一次失败，设置锁定时间
            redisTemplate.expire(key, LOCK_TIME, TimeUnit.MINUTES);
        }
    }

    /**
     * 清除登录失败记录
     *
     * @param identifier 账号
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
