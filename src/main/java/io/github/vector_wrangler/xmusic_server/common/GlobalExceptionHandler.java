package io.github.vector_wrangler.xmusic_server.common;

import io.github.vector_wrangler.xmusic_server.common.enums.ResultCodeEnum;
import io.github.vector_wrangler.xmusic_server.common.exception.MailAlreadyExistsException;
import io.github.vector_wrangler.xmusic_server.common.exception.MailSendException;
import io.github.vector_wrangler.xmusic_server.common.exception.TooFrequentRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理邮件发送异常
     */
    @ExceptionHandler(MailSendException.class)
    public ResponseEntity<Result<Object>> handleMailSendException(MailSendException e) {
        log.error("邮件发送异常: {}", e.getMessage());

        Result<Object> result = Result.error(ResultCodeEnum.MAIL_SEND_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }

    @ExceptionHandler(MailAlreadyExistsException.class)
    public ResponseEntity<Result<Object>> handleMailAlreadyExistsException(MailAlreadyExistsException e) {
        log.warn("邮箱已存在：{}", e.getMessage());

        Result<Object> result = Result.error(ResultCodeEnum.MAIL_ALREADY_EXIST);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(result);
    }

    @ExceptionHandler(TooFrequentRequestException.class)
    public ResponseEntity<Result<Object>> handleTooFrequentRequestException(TooFrequentRequestException e) {
        log.warn("请求频率异常: {}", e.getMessage());

        Result<Object> result = Result.error(ResultCodeEnum.TOO_FREQUENT_REQUEST);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(result);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {

        FieldError fieldError = ex.getBindingResult().getFieldError();
        String errorMessage = fieldError != null? fieldError.getDefaultMessage() : "参数验证失败";
        log.warn("请求参数无效：{}", errorMessage);

        Result<Object> result = Result.error(ResultCodeEnum.INVALID_PARAMETER);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    /**
     * 处理其他所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> handleOtherException(Exception e) {
        log.error("系统异常: {}", e.getMessage());

        Result<Object> result = Result.error(ResultCodeEnum.SYSTEM_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
}
