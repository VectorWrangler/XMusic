package io.github.vector_wrangler.xmusic_server.common.exception;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;

public class CodeVerifyException extends BaseException {
    public CodeVerifyException() {
        super(ResultCodeEnum.USER_CODE_ERROR.getCode(), ResultCodeEnum.USER_CODE_ERROR.getMessage());
    }
}
