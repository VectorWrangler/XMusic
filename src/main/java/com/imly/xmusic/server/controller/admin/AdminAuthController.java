package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.result.R;
import com.imly.xmusic.server.dto.admin.AdminPWDLoginDTO;
import com.imly.xmusic.server.service.AuthService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.vo.auth.LoginVO;
import com.imly.xmusic.server.vo.auth.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/auth")
@Tag(name = "管理员认证接口", description = "管理员登录注册等接口")
public class AdminAuthController {
    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "管理员统一登录")
    public R<LoginVO> login(@Valid @RequestBody AdminPWDLoginDTO loginDTO) {
        LoginVO loginVO = authService.adminLoginWithPWD(loginDTO);
        return R.success("登录成功", loginVO);
    }

    @GetMapping("/userinfo")
    @Operation(summary = "获取当前登录用户信息")
    public R<UserInfoVO> getUserInfo(){
        return R.success(userService.getCurrentUserInfo());
    }
}
