package io.github.vector_wrangler.xmusic_server.service;

import io.github.vector_wrangler.xmusic_server.common.BusinessException;
import io.github.vector_wrangler.xmusic_server.common.enums.VerifyCodeTypeEnum;
import io.github.vector_wrangler.xmusic_server.dto.AuthCodeReqDTO;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;

public interface VerificationCodeService {
    /**
     * 发送验证码
     * @param authCodeReqDTO 获取验证码请求DTO
     * @throws BusinessException 请求过于频繁
     */
    void sendCode(AuthCodeReqDTO authCodeReqDTO) throws BusinessException;

    /**
     *
     * @param verifyCodeDTO 前端传入的验证码信息
     * @return 验证码是否正确
     */
    boolean verifyCode(VerifyCodeDTO verifyCodeDTO, VerifyCodeTypeEnum codeTypeEnum) throws BusinessException;

}
