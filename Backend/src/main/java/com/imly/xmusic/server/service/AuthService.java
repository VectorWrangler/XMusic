package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.LoginDTO;
import com.imly.xmusic.server.dto.RefreshTokenDTO;
import com.imly.xmusic.server.dto.RegisterByMailDTO;
import com.imly.xmusic.server.dto.admin.AdminPWDLoginDTO;
import com.imly.xmusic.server.vo.auth.LoginVO;
import com.imly.xmusic.server.vo.auth.RefreshTokenVO;

public interface AuthService {
    /**
     * 邮箱注册（带密码）
     */
    void registerByMail(RegisterByMailDTO registerDTO);

    /**
     * 登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 管理员登录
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
