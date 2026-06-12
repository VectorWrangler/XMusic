package com.imly.xmusic.server.service;

import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.VerifyCodeTypeEnum;
import com.imly.xmusic.server.dto.AuthCodeDTO;
import com.imly.xmusic.server.dto.VerifyCodeDTO;

public interface VerificationCodeService {
    /**
     * 发送验证码
     * @param authCodeDTO 获取验证码请求DTO
     * @throws BusinessException 请求过于频繁
     */
    void sendCode(AuthCodeDTO authCodeDTO) throws BusinessException;

    /**
     *
     * @param verifyCodeDTO 前端传入的验证码信息
     * @return 验证码是否正确
     */
    boolean verifyCode(VerifyCodeDTO verifyCodeDTO, VerifyCodeTypeEnum codeTypeEnum) throws BusinessException;

}
