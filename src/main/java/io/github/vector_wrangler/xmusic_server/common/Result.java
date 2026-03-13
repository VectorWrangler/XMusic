package io.github.vector_wrangler.xmusic_server.common;

import io.github.vector_wrangler.xmusic_server.common.constant.ResultCodeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "全局统一API响应格式")
public class Result<T> {
    @Schema(description = "接口调用是否成功", example = "true")
    private boolean success;

    @Schema(description = "响应状态码", example = "200")
    private int status;

    @Schema(description = "响应提示信息", example = "操作成功")
    private String message;

    @Schema(description = "响应业务数据")
    private T data;

    @Schema(description = "响应时间戳（服务器时间）", example = "2026-03-13T15:30:00")
    private LocalDateTime timestamp;

    // 构造器不变
    public Result(boolean success, int status, String message, T data) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    private Result() {
        this.timestamp = LocalDateTime.now();
    }

    // ========== 核心改造：新增基于枚举的静态方法 ==========
    /**
     * 基于枚举的成功响应（默认消息 + 数据）
     */
    public static <T> Result<T> success(T data) {
        ResultCodeEnum successEnum = ResultCodeEnum.SUCCESS;
        return new Result<>(true, successEnum.getCode(), successEnum.getMessage(), data);
    }

    /**
     * 基于枚举的成功响应（自定义消息 + 数据）
     */
    public static <T> Result<T> success(String message, T data) {
        ResultCodeEnum successEnum = ResultCodeEnum.SUCCESS;
        return new Result<>(true, successEnum.getCode(), message, data);
    }

    /**
     * 基于枚举的错误响应（最推荐：自动匹配码值+消息）
     */
    public static <T> Result<T> error(ResultCodeEnum resultCode) {
        return new Result<>(false, resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 基于枚举的错误响应（自定义消息，复用码值）
     */
    public static <T> Result<T> error(ResultCodeEnum resultCode, String customMessage) {
        return new Result<>(false, resultCode.getCode(), customMessage, null);
    }
}
