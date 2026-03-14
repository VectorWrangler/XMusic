package io.github.vector_wrangler.xmusic_server.common.exception;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;

public class MailAlreadyExistsException extends BaseException {
    public MailAlreadyExistsException() {
        super(ResultCodeEnum.MAIL_ALREADY_EXIST.getCode(), ResultCodeEnum.MAIL_ALREADY_EXIST.getMessage());
    }
}
