package com.imly.xmusic.server.common;

import com.imly.xmusic.server.common.enums.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 自定义基础异常类
 */
@Getter
@RequiredArgsConstructor
public class BusinessException extends RuntimeException {
    private final int code;
    private final String message;

    /**
     * 接收 ResultCodeEnum 的构造方法
     */
    public BusinessException(ErrorCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 接收 ResultCodeEnum 和自定义消息的构造方法
     */
    public BusinessException(ErrorCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }

    /**
     * 接收 ResultCodeEnum 和异常的构造方法
     */
    public BusinessException(ErrorCode resultCode, Throwable cause) {
        super(resultCode.getMessage(), cause);
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }
}
