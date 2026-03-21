package io.github.vector_wrangler.xmusic_server.common;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;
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
    public ResponseEntity<Result<Object>> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());

        // 根据错误码获取对应的枚举
        ResultCodeEnum resultCodeEnum = getResultCodeEnum(e.getCode());

        // 直接使用枚举中定义的HTTP状态码
        return ResponseEntity
                .status(resultCodeEnum.getHttpStatus())
                .body(Result.error(resultCodeEnum, e.getMessage()));
    }

    /**
     * 处理方法参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String errorMessage = fieldError != null ? fieldError.getDefaultMessage() : "参数验证失败";
        log.warn("请求参数无效：{}", errorMessage);

        return handleBusinessException(
                new BusinessException(
                        ResultCodeEnum.INVALID_PARAMETER.getCode(),
                        errorMessage
                )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("参数错误：", ex);

        return handleBusinessException(
                new BusinessException(
                        ResultCodeEnum.INVALID_PARAMETER.getCode(),
                        ResultCodeEnum.INVALID_PARAMETER.getMessage()
                )
        );
    }

    /**
     * 处理其他所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> handleOtherException(Exception e) {
        log.error("系统异常: ", e);

        return handleBusinessException(
                new BusinessException(
                        ResultCodeEnum.SYSTEM_ERROR.getCode(),
                        ResultCodeEnum.SYSTEM_ERROR.getMessage()
                )
        );
    }

    /**
     * 根据错误码获取对应的ResultCodeEnum
     */
    private ResultCodeEnum getResultCodeEnum(int code) {
        for (ResultCodeEnum enumItem : ResultCodeEnum.values()) {
            if (enumItem.getCode() == code) {
                return enumItem;
            }
        }
        return ResultCodeEnum.SYSTEM_ERROR;
    }
}