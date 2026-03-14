package io.github.vector_wrangler.xmusic_server.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 全局响应状态码枚举
 * 规范：
 * 1. 2xx：成功（200 通用成功）
 * 2. 5xx：系统异常（500 通用系统异常）
 * 3. 10xx：业务异常（1001 通用业务异常，1002 权限异常，1003 参数异常...）
 * 4. 20xx：模块专属异常（2001 用户模块，2002 歌曲模块...）
 */
@Getter // 生成属性 getter，无需手动写
@Schema(description = "响应状态码枚举")
public enum ResultCodeEnum {
    // ========== 通用成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 系统异常 ==========
    SYSTEM_ERROR(500, "系统异常，请稍后重试"),

    // ========== 业务异常 ==========
    BUSINESS_ERROR(1001, "业务逻辑异常"),
    INVALID_PARAMETER(1002, "请求参数无效"),
    PERMISSION_ERROR(1003, "权限不足，无法操作"),
    RESOURCE_NOT_FOUND(1004, "请求资源不存在"),
    TOO_FREQUENT_REQUEST(1005, "请求过于频繁，请稍后再试"),

    // ========== 用户模块专属 ==========
    USER_NOT_EXIST(2001, "用户不存在"),
    USER_ALREADY_EXIST(2002, "用户已存在"),
    MAIL_ALREADY_EXIST(2003, "邮箱已存在"),
    USER_CODE_ERROR(2004, "验证码错误或已过期"),
    USER_PASSWORD_ERROR(2005, "用户名或密码错误"),
    USER_TOKEN_EXPIRED(2006, "登录令牌已过期，请重新登录"),
    MAIL_SEND_ERROR(2007, "邮件发送失败"),

    // ========== 歌曲模块专属 ==========
    SONG_NOT_EXIST(3001, "歌曲不存在"),
    SONG_COLLECT_FAILED(3002, "歌曲收藏失败");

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

    // 枚举构造器（私有，仅内部使用）
    ResultCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    // ========== 可选：扩展方法，适配复杂场景 ==========
    /**
     * 根据状态码获取枚举实例（用于全局异常处理/动态匹配）
     */
    public static ResultCodeEnum getByCode(int code) {
        for (ResultCodeEnum enumItem : ResultCodeEnum.values()) {
            if (enumItem.getCode() == code) {
                return enumItem;
            }
        }
        return SYSTEM_ERROR; // 未匹配到默认返回系统异常
    }
}
