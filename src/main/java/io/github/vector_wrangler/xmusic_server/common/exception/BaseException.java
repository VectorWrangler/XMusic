package io.github.vector_wrangler.xmusic_server.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 自定义基础异常类
 */
@Getter
@RequiredArgsConstructor
public class BaseException extends RuntimeException {
    private final int code;
    private final String message;

    public BaseException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
