package io.github.vector_wrangler.xmusic_server.controller;

import io.github.vector_wrangler.xmusic_server.common.Result;
import io.github.vector_wrangler.xmusic_server.dto.AuthCodeReqDTO;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "认证接口", description = "用户登录注册等接口")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/code")
    @Operation(summary = "验证码获取")
    public Result<String> requestVerificationCode(@Valid @RequestBody AuthCodeReqDTO codeReqDTO) {
        authService.sendVerificationCode(codeReqDTO.email(), "用户注册验证");
        return Result.success("验证码已发送成功");
    }


    @PostMapping("/reg-mail")
    @Operation(summary = "邮箱注册", description = "通过邮箱及验证码注册账号")
    public Result<String> regWithMail(@Valid @RequestBody VerifyCodeDTO codeDTO) {
        authService.regWithMail(codeDTO);
        return Result.success("注册成功");
    }

}
