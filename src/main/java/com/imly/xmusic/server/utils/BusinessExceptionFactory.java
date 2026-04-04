package com.imly.xmusic.server.utils;

import com.imly.xmusic.server.common.enums.ResultCodeEnum;
import com.imly.xmusic.server.common.BusinessException;
import lombok.extern.slf4j.Slf4j;

/**
 * 业务异常工厂类
 * 用于统一创建业务异常，避免在业务代码中直接new BusinessException
 */
@Slf4j
public class BusinessExceptionFactory {

    // ==================== 通用业务异常 ====================

    /**
     * 通用业务异常
     */
    public static BusinessException businessError(String message) {
        return new BusinessException(
                ResultCodeEnum.BUSINESS_ERROR.getCode(),
                message
        );
    }

    /**
     * 通用业务异常（带格式化参数）
     */
    public static BusinessException businessError(String format, Object... args) {
        return new BusinessException(
                ResultCodeEnum.BUSINESS_ERROR.getCode(),
                String.format(format, args)
        );
    }

    /**
     * 参数无效异常
     */
    public static BusinessException invalidParameter(String message) {
        return new BusinessException(
                ResultCodeEnum.INVALID_PARAMETER.getCode(),
                message
        );
    }

    /**
     * 参数无效异常（带格式化参数）
     */
    public static BusinessException invalidParameter(String format, Object... args) {
        return new BusinessException(
                ResultCodeEnum.INVALID_PARAMETER.getCode(),
                String.format(format, args)
        );
    }

    /**
     * 权限不足异常
     */
    public static BusinessException permissionDenied(String message) {
        return new BusinessException(
                ResultCodeEnum.PERMISSION_ERROR.getCode(),
                message
        );
    }

    public static BusinessException loginFail() {
        return new BusinessException(
                ResultCodeEnum.LOGIN_FAIL.getCode(),
                ResultCodeEnum.LOGIN_FAIL.getMessage()
        );
    }

    /**
     * 资源不存在异常
     */
    public static BusinessException resourceNotFound(String message) {
        return new BusinessException(
                ResultCodeEnum.RESOURCE_NOT_FOUND.getCode(),
                message
        );
    }

    /**
     * 资源不存在异常（带格式化参数）
     */
    public static BusinessException resourceNotFound(String format, Object... args) {
        return new BusinessException(
                ResultCodeEnum.RESOURCE_NOT_FOUND.getCode(),
                String.format(format, args)
        );
    }

    public static BusinessException uploadError() {
        return new BusinessException(
                ResultCodeEnum.UPLOAD_ERROR.getCode(),
                ResultCodeEnum.UPLOAD_ERROR.getMessage()
        );
    }

    public static BusinessException tooFrequent() {
        String message = "请求过于频繁，请稍后再试";
        log.warn("请求频率异常: {}", message);
        return new BusinessException(
                ResultCodeEnum.TOO_FREQUENT_REQUEST.getCode(),
                message
        );
    }

    public static BusinessException loginFailTooManyTimes(String message) {
        return new BusinessException(
                ResultCodeEnum.TOO_FREQUENT_REQUEST.getCode(),
                message
        );
    }

    /**
     * 发送太频繁异常
     * @param ttl 剩余等待时间（秒）
     */
    public static BusinessException sendCodeTooFrequent(int ttl) {
        String message = String.format("发送太频繁，请%d秒后再试", ttl);
        log.warn("验证码发送太频繁: {}", message);
        return new BusinessException(
                ResultCodeEnum.TOO_FREQUENT_REQUEST.getCode(),
                message
        );
    }

    /**
     * 发送太频繁异常（带自定义前缀）
     * @param bizName 业务名称（如：注册、登录、重置密码）
     * @param ttl 剩余等待时间（秒）
     */
    public static BusinessException sendCodeTooFrequent(String bizName, int ttl) {
        String message = String.format("%s发送太频繁，请%d秒后再试", bizName, ttl);
        log.warn("{}发送太频繁: {}", bizName, message);
        return new BusinessException(
                ResultCodeEnum.TOO_FREQUENT_REQUEST.getCode(),
                message
        );
    }

    /**
     * 今日发送次数已达上限异常
     * @param email 邮箱地址
     */
    public static BusinessException sendVarifyCodeDailyLimitExceeded(String email) {
        String message = String.format("今日验证码发送次数已达上限，邮箱：%s", email);
        log.warn("验证码发送次数已达上限 - 邮箱: {}", email);
        return new BusinessException(
                ResultCodeEnum.VERIFY_CODE_LIMIT_EXCEEDED.getCode(),
                ResultCodeEnum.VERIFY_CODE_LIMIT_EXCEEDED.getMessage()
        );
    }

    /**
     * 今日发送次数已达上限异常（带业务名称）
     * @param bizName 业务名称（如：注册、登录、重置密码）
     * @param email 邮箱地址
     */
    public static BusinessException sendVarifyCodeDailyLimitExceeded(String bizName, String email) {
        String message = String.format("今日%s验证码发送次数已达上限", bizName);
        String logMessage = String.format("今日%s验证码发送次数已达上限 - 邮箱: %s", bizName, email);
        log.warn(logMessage);
        return new BusinessException(
                ResultCodeEnum.VERIFY_CODE_LIMIT_EXCEEDED.getCode(),
                message
        );
    }

    /**
     * 验证码错误或已过期异常
     */
    public static BusinessException codeError() {
        return new BusinessException(
                ResultCodeEnum.USER_CODE_ERROR.getCode(),
                ResultCodeEnum.USER_CODE_ERROR.getMessage()
        );
    }

    /**
     * 验证码错误或已过期异常（带自定义信息）
     */
    public static BusinessException codeError(String message) {
        return new BusinessException(
                ResultCodeEnum.USER_CODE_ERROR.getCode(),
                message
        );
    }

    // ==================== 用户模块异常 ====================

    /**
     * 用户不存在异常
     */
    public static BusinessException userNotExist() {
        return new BusinessException(
                ResultCodeEnum.USER_NOT_EXIST.getCode(),
                ResultCodeEnum.USER_NOT_EXIST.getMessage()
        );
    }

    /**
     * 用户不存在异常（带自定义信息）
     */
    public static BusinessException userNotExist(String message) {
        return new BusinessException(
                ResultCodeEnum.USER_NOT_EXIST.getCode(),
                message
        );
    }

    /**
     * 用户已存在异常
     */
    public static BusinessException userAlreadyExist() {
        return new BusinessException(
                ResultCodeEnum.USER_ALREADY_EXIST.getCode(),
                ResultCodeEnum.USER_ALREADY_EXIST.getMessage()
        );
    }

    /**
     * 用户已存在异常（带自定义信息）
     */
    public static BusinessException userAlreadyExist(String message) {
        return new BusinessException(
                ResultCodeEnum.USER_ALREADY_EXIST.getCode(),
                message
        );
    }

    /**
     * 邮箱已存在异常
     */
    public static BusinessException mailAlreadyExist(String email) {
        String message = String.format("邮箱 %s 已被注册", email);
        return new BusinessException(
                ResultCodeEnum.MAIL_ALREADY_EXIST.getCode(),
                message
        );
    }

    /**
     * 密码错误异常
     */
    public static BusinessException passwordError() {
        return new BusinessException(
                ResultCodeEnum.USER_PASSWORD_ERROR.getCode(),
                ResultCodeEnum.USER_PASSWORD_ERROR.getMessage()
        );
    }

    /**
     * 令牌无效异常
     */
    public static BusinessException invalidToken() {
        return new BusinessException(
                ResultCodeEnum.USER_TOKEN_INVALID.getCode(),
                ResultCodeEnum.USER_TOKEN_INVALID.getMessage()
        );
    }

    /**
     * 令牌无效异常（带自定义信息）
     */
    public static BusinessException invalidToken(String message) {
        return new BusinessException(
                ResultCodeEnum.USER_TOKEN_INVALID.getCode(),
                message
        );
    }

    /**
     * 邮件发送失败异常
     */
    public static BusinessException mailSendError(String reason) {
        String message = String.format("邮件发送失败: %s", reason);
        log.error(message);
        return new BusinessException(
                ResultCodeEnum.MAIL_SEND_ERROR.getCode(),
                message
        );
    }

    // ==================== Token 模块异常 ====================

    /**
     * Token 过期异常
     */
    public static BusinessException tokenExpired() {
        return new BusinessException(
                ResultCodeEnum.USER_TOKEN_EXPIRED.getCode(),
                ResultCodeEnum.USER_TOKEN_EXPIRED.getMessage()
        );
    }

    /**
     * Token 过期异常（带自定义信息）
     */
    public static BusinessException tokenExpired(String message) {
        return new BusinessException(
                ResultCodeEnum.USER_TOKEN_EXPIRED.getCode(),
                message
        );
    }

    /**
     * Refresh Token 无效异常
     */
    public static BusinessException refreshTokenInvalid() {
        return new BusinessException(
                ResultCodeEnum.REFRESH_TOKEN_INVALID.getCode(),
                ResultCodeEnum.REFRESH_TOKEN_INVALID.getMessage()
        );
    }

    /**
     * Refresh Token 无效异常（带自定义信息）
     */
    public static BusinessException refreshTokenInvalid(String message) {
        return new BusinessException(
                ResultCodeEnum.REFRESH_TOKEN_INVALID.getCode(),
                message
        );
    }

    // ==================== 条件判断快捷方法 ====================

    /**
     * 条件为真时抛出异常
     * @param condition 条件
     * @param exception 异常
     */
    public static void throwIf(boolean condition, BusinessException exception) {
        if (condition) {
            log.warn("条件触发异常: {}", exception.getMessage());
            throw exception;
        }
    }

    /**
     * 条件为假时抛出异常
     * @param condition 条件
     * @param exception 异常
     */
    public static void throwIfNot(boolean condition, BusinessException exception) {
        if (!condition) {
            log.warn("条件触发异常: {}", exception.getMessage());
            throw exception;
        }
    }

    /**
     * 对象为空时抛出异常
     * @param obj 对象
     * @param exception 异常
     */
    public static void throwIfNull(Object obj, BusinessException exception) {
        if (obj == null) {
            log.warn("对象为空触发异常: {}", exception.getMessage());
            throw exception;
        }
    }
}