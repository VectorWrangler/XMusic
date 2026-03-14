package io.github.vector_wrangler.xmusic_server.common.exception;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;

public class UserAlreadyExistsException extends BaseException {

    public UserAlreadyExistsException() {
        super(ResultCodeEnum.USER_ALREADY_EXIST.getCode(), ResultCodeEnum.USER_ALREADY_EXIST.getMessage());
    }

}
