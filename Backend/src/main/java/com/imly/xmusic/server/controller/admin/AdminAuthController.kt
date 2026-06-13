package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.LoginDTO
import com.imly.xmusic.server.dto.RefreshTokenDTO
import com.imly.xmusic.server.entity.CustomUser
import com.imly.xmusic.server.service.AuthService
import com.imly.xmusic.server.service.UserService
import com.imly.xmusic.server.vo.auth.LoginVO
import com.imly.xmusic.server.vo.auth.RefreshTokenVO
import com.imly.xmusic.server.vo.auth.UserInfoVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/auth")
@Tag(name = "管理员认证接口", description = "管理员登录注册等接口")
class AdminAuthController(
    private val authService: AuthService,
    private val userService: UserService
) {

    @PostMapping("/login")
    @Operation(summary = "管理员统一登录")
    fun login(@Valid @RequestBody loginDTO: LoginDTO): Result<LoginVO> {
        val loginVO = authService.adminLoginWithPWD(loginDTO)
        return Result.success("登录成功", loginVO)
    }

    @GetMapping("/userinfo")
    @Operation(summary = "获取当前登录用户信息")
    fun getUserInfo(@AuthenticationPrincipal user: CustomUser): Result<UserInfoVO> {
        return Result.success(userService.getUserInfo(user.getId()))
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新管理员访问令牌")
    fun refresh(@Valid @RequestBody refreshTokenDTO: RefreshTokenDTO): Result<RefreshTokenVO> {
        return Result.success(authService.refreshToken(refreshTokenDTO))
    }
}
