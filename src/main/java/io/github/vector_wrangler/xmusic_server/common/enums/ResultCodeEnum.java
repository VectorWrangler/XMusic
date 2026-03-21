package io.github.vector_wrangler.xmusic_server.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 全局响应状态码枚举
 * 规范：
 * 1. 2xx：成功（200 通用成功）
 * 2. 5xx：系统异常（500 通用系统异常）
 * 3. 10xx：业务异常（1001 通用业务异常，1002 权限异常，1003 参数异常...）
 * 4. 20xx：模块专属异常（2001 用户模块，2002 歌曲模块...）
 */
@Getter
@Schema(description = "响应状态码枚举")
public enum ResultCodeEnum {
    // 通用成功
    SUCCESS(200, "操作成功", HttpStatus.OK),

    // 系统异常
    SYSTEM_ERROR(500, "系统异常，请稍后重试" , HttpStatus.INTERNAL_SERVER_ERROR),
    UPLOAD_ERROR(501, "上传失败",HttpStatus.INTERNAL_SERVER_ERROR),

    // 业务异常
    BUSINESS_ERROR(1001, "业务逻辑异常",HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER(1002, "请求参数无效",HttpStatus.BAD_REQUEST),
    PERMISSION_ERROR(1003, "权限不足，无法操作",HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND(1004, "请求资源不存在", HttpStatus.NOT_FOUND),
    TOO_FREQUENT_REQUEST(1005, "请求过于频繁，请稍后再试", HttpStatus.TOO_MANY_REQUESTS),
    VERIFY_CODE_LIMIT_EXCEEDED(2008, "今日验证码发送次数已达上限", HttpStatus.TOO_MANY_REQUESTS),

    // 用户模块专属
    USER_NOT_EXIST(2001, "用户不存在", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXIST(2002, "用户已存在", HttpStatus.CONFLICT),
    MAIL_ALREADY_EXIST(2003, "邮箱已存在", HttpStatus.CONFLICT),
    USER_CODE_ERROR(2004, "验证码错误或已过期", HttpStatus.BAD_REQUEST),
    USER_PASSWORD_ERROR(2005, "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    USER_TOKEN_EXPIRED(2006, "登录令牌已过期，请重新登录", HttpStatus.UNAUTHORIZED),
    MAIL_SEND_ERROR(2007, "邮件发送失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LOGIN_FAIL(2008, "登录失败", HttpStatus.UNAUTHORIZED),;

    /**
     * 响应状态码
     */
    @Schema(description = "响应状态码", example = "200")
    private final int code;

    /**
     * 响应提示信息
     */
    @Schema(description = "响应提示信息", example = "操作成功")
    private final String message;

    @Schema(description = "响应Http状态码")
    private final HttpStatus httpStatus;

    // 枚举构造器（私有，仅内部使用）
    ResultCodeEnum(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
