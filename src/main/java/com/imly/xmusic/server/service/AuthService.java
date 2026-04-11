package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.LoginReqDTO;
import com.imly.xmusic.server.dto.RefreshTokenDTO;
import com.imly.xmusic.server.dto.RegisterByMailDTO;
import com.imly.xmusic.server.dto.VerifyCodeDTO;
import com.imly.xmusic.server.dto.admin.AdminPWDLoginDTO;
import com.imly.xmusic.server.vo.LoginVO;
import com.imly.xmusic.server.vo.RefreshTokenVO;
import jakarta.validation.constraints.NotBlank;

public interface AuthService {
    /**
     * 邮箱注册（带密码）
     */
    void registerByMail(RegisterByMailDTO registerDTO);

    /**
     * 登录
     */
    LoginVO login(LoginReqDTO loginDTO);

    /**
     * 登录
     */
    LoginVO adminLoginWithPWD(AdminPWDLoginDTO loginDTO);

    /**
     * 刷新 Token
     */
    RefreshTokenVO refreshToken(RefreshTokenDTO refreshTokenDTO);

    /**
     * 退出登录
     */
    void logout(Long userId);

}
