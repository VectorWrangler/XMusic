package com.imly.xmusic.server.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 全局错误响应状态码枚举
 * 规范：
 * 1. 5xx：系统异常（500 通用系统异常）
 * 2. 10xx：业务异常（1001 通用业务异常，1002 权限异常，1003 参数异常...）
 * 3. 20xx：模块专属异常（2001 用户模块，2002 歌曲模块...）
 */
@Getter
@Schema(description = "响应状态码枚举")
public enum ErrorCode {

    // ==================== 系统异常 ====================
    SYSTEM_ERROR(500, "系统异常，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR),
    UPLOAD_ERROR(501, "上传失败", HttpStatus.INTERNAL_SERVER_ERROR),

    // ==================== 业务异常 ====================
    BUSINESS_ERROR(1001, "业务逻辑异常", HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER(1002, "请求参数无效", HttpStatus.BAD_REQUEST),
    PERMISSION_ERROR(1003, "权限不足，无法操作", HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND(1004, "请求资源不存在", HttpStatus.NOT_FOUND),
    TOO_FREQUENT_REQUEST(1005, "请求过于频繁，请稍后再试", HttpStatus.TOO_MANY_REQUESTS),
    OPERATION_TOO_FREQUENT(1006, "操作过于频繁", HttpStatus.TOO_MANY_REQUESTS),
    UPLOAD_TYPE_UNSUPPORTED(1007, "上传文件类型无效", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    FILE_NOT_FOUND(1008, "文件不存在", HttpStatus.NOT_FOUND),

    // ==================== 用户模块专属 ====================
    USER_NOT_EXIST(2001, "用户不存在", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXIST(2002, "用户已存在", HttpStatus.CONFLICT),
    MAIL_ALREADY_EXIST(2003, "邮箱已存在", HttpStatus.CONFLICT),
    USER_CODE_ERROR(2004, "验证码错误或已过期", HttpStatus.BAD_REQUEST),
    USER_PASSWORD_ERROR(2005, "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    USER_TOKEN_INVALID(2006, "令牌无效或已失效", HttpStatus.UNAUTHORIZED),
    USER_TOKEN_EXPIRED(2007, "令牌已过期，请重新登录", HttpStatus.UNAUTHORIZED),
    MAIL_SEND_ERROR(2008, "邮件发送失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LOGIN_FAIL(2009, "登录失败", HttpStatus.UNAUTHORIZED),
    VERIFY_CODE_LIMIT_EXCEEDED(2010, "今日验证码发送次数已达上限", HttpStatus.TOO_MANY_REQUESTS),
    REFRESH_TOKEN_INVALID(2011, "Refresh Token 无效或已过期", HttpStatus.UNAUTHORIZED),
    ACCOUNT_BANNED(2012, "账号已被封禁", HttpStatus.FORBIDDEN),
    ACCOUNT_DISABLED(2013, "账号已被禁用", HttpStatus.FORBIDDEN),
    USER_DELETE_FAILED(2014, "删除用户失败", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_BATCH_DELETE_FAILED(2015, "批量删除用户失败", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_IDS_EMPTY(2016, "请选择要删除的用户", HttpStatus.BAD_REQUEST),

    // ==================== 验证码模块 ====================
    VERIFY_CODE_SEND_FAILED(2101, "验证码发送失败", HttpStatus.INTERNAL_SERVER_ERROR),

    // ==================== 歌曲模块 ====================
    SONG_NOT_FOUND(3001, "歌曲不存在", HttpStatus.NOT_FOUND),
    SONG_ALREADY_EXIST(3002, "歌曲已存在", HttpStatus.CONFLICT),

    // ==================== 专辑模块 ====================
    ALBUM_NOT_FOUND(3501, "专辑不存在", HttpStatus.NOT_FOUND),
    ALBUM_ALREADY_EXIST(3502, "专辑已存在", HttpStatus.CONFLICT),

    // ==================== 艺人模块 ====================
    ARTIST_NOT_FOUND(3601, "艺人不存在", HttpStatus.NOT_FOUND),
    ARTIST_ALREADY_EXIST(3602, "艺人已存在", HttpStatus.CONFLICT),

    // ==================== 歌单模块 ====================
    PLAYLIST_NOT_FOUND(4001, "歌单不存在",HttpStatus.NOT_FOUND),


    // ==================== 评论模块预留 ====================
    COMMENT_NOT_FOUND(5001, "评论不存在", HttpStatus.NOT_FOUND),
    COMMENT_DELETE_DENIED(5002, "无权删除此评论", HttpStatus.FORBIDDEN),

    // ==================== 最近播放模块 ====================
    RECENT_PLAY_NOT_FOUND(6001, "最近播放记录不存在", HttpStatus.NOT_FOUND),
    RECENT_PLAY_SONG_NOT_FOUND(6002, "歌曲不存在于最近播放列表", HttpStatus.NOT_FOUND),
    RECENT_PLAY_RATE_LIMITED(6003, "请求过于频繁，请稍后再试", HttpStatus.TOO_MANY_REQUESTS),
    RECENT_PLAY_CLEAR_FAILED(6004, "清空最近播放失败", HttpStatus.INTERNAL_SERVER_ERROR);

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

    /**
     * 响应Http状态码
     */
    @Schema(description = "响应Http状态码")
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    /**
     * 根据状态码获取枚举
     */
    public static ErrorCode getByCode(int code) {
        for (ErrorCode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}