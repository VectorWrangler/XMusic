package io.github.vector_wrangler.xmusic_server.common;

import io.github.vector_wrangler.xmusic_server.common.constant.ResultCodeEnum;
import io.github.vector_wrangler.xmusic_server.common.exception.MailSendException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
        log.error("系统异常: {}", e.getMessage(), e);

        Result<Object> response = Result.error(ResultCodeEnum.MAIL_SEND_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * 处理其他所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> handleOtherException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);

        Result<Object> response = Result.error(ResultCodeEnum.SYSTEM_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
