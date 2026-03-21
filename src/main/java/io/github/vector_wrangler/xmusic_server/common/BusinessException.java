package io.github.vector_wrangler.xmusic_server.common;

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
}
