package io.github.vector_wrangler.xmusic_server.common.exception;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;

public class TooFrequentRequestException extends BaseException {

    public TooFrequentRequestException() {
        super(ResultCodeEnum.TOO_FREQUENT_REQUEST.getCode(), ResultCodeEnum.TOO_FREQUENT_REQUEST.getMessage());
    }

}
