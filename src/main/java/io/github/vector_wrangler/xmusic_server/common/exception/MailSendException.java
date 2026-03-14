package io.github.vector_wrangler.xmusic_server.common.exception;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;

public class MailSendException extends BaseException {

    public MailSendException() {
        super(ResultCodeEnum.MAIL_SEND_ERROR.getCode(), ResultCodeEnum.MAIL_SEND_ERROR.getMessage());
    }

}
