package com.imly.xmusic.server.common;

import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.dto.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常 - 核心方法
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<R<Object>> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());

        // 根据错误码获取对应的枚举
        ErrorCode errorCode = getResultCodeEnum(e.getCode());

        // 直接使用枚举中定义的HTTP状态码
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(R.error(errorCode, e.getMessage()));
    }

    /**
     * 处理方法参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String errorMessage = fieldError != null ? fieldError.getDefaultMessage() : "参数验证失败";
        log.warn("请求参数无效：{}", errorMessage);

        return handleBusinessException(
                new BusinessException(
                        ErrorCode.INVALID_PARAMETER.getCode(),
                        errorMessage
                )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("参数错误：", ex);

        return handleBusinessException(
                new BusinessException(
                        ErrorCode.INVALID_PARAMETER.getCode(),
                        ErrorCode.INVALID_PARAMETER.getMessage()
                )
        );
    }

    /**
     * 处理其他所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Object>> handleOtherException(Exception e) {
        log.error("系统异常: ", e);

        return handleBusinessException(
                new BusinessException(
                        ErrorCode.SYSTEM_ERROR.getCode(),
                        ErrorCode.SYSTEM_ERROR.getMessage()
                )
        );
    }

    /**
     * 根据错误码获取对应的ResultCodeEnum
     */
    private ErrorCode getResultCodeEnum(int code) {
        for (ErrorCode enumItem : ErrorCode.values()) {
            if (enumItem.getCode() == code) {
                return enumItem;
            }
        }
        return ErrorCode.SYSTEM_ERROR;
    }
}