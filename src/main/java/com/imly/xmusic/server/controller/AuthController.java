package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.dto.R;
import com.imly.xmusic.server.dto.*;
import com.imly.xmusic.server.service.AuthService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.service.VerificationCodeService;
import com.imly.xmusic.server.vo.LoginVO;
import com.imly.xmusic.server.vo.RefreshTokenVO;
import com.imly.xmusic.server.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "认证接口", description = "用户登录注册等接口")
public class AuthController {
    private final AuthService authService;
    private final VerificationCodeService verificationCodeService;
    private final UserService userService;

    @PostMapping("/code")
    @Operation(summary = "验证码获取")
    public R<String> requestVerificationCode(@Valid @RequestBody AuthCodeDTO codeReqDTO) {
        verificationCodeService.sendCode(codeReqDTO);
        return R.success("验证码已发送成功");
    }

    @PostMapping("/register")
    @Operation(summary = "邮箱注册", description = "通过邮箱及验证码注册账号")
    public R<String> regWithMail(@Valid @RequestBody RegisterByMailDTO regDTO) {
        authService.registerByMail(regDTO);
        return R.success("注册成功");
    }

    @PostMapping("/login")
    @Operation(summary = "统一登录")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        System.out.println("=== LoginDTO ===");
        System.out.println(loginDTO);
        LoginVO loginVO = authService.login(loginDTO);
        return R.success("登录成功", loginVO);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新访问令牌")
    public R<RefreshTokenVO> refresh(@RequestBody @Valid RefreshTokenDTO refreshTokenDTO) {
        return R.success(authService.refreshToken(refreshTokenDTO));
    }



    @GetMapping("/userinfo")
    @Operation(summary = "获取当前登录用户信息")
    public R<UserInfoVO> getUserInfo(){
        return R.success(userService.getCurrentUserInfo());
    }

    @PostMapping("/password")
    public R<String> setPassword() {
        return null;
    }


}
