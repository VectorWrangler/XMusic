package com.imly.xmusic.server.common;

import com.imly.xmusic.server.common.enums.ResultCodeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "全局统一API响应格式")
public class Result<T> {

    @Schema(description = "响应状态码", example = "200")
    private int code;

    @Schema(description = "响应提示信息", example = "操作成功")
    private String msg;

    @Schema(description = "响应业务数据")
    private T data;

    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    private Result() {
    }

    /**
     * 基于枚举的成功响应（默认消息 + 数据）
     */
    public static <T> Result<T> success(T data) {
        ResultCodeEnum successEnum = ResultCodeEnum.SUCCESS;
        return new Result<>(successEnum.getCode(), successEnum.getMessage(), data);
    }

    /**
     * 基于枚举的成功响应（自定义消息 + 数据）
     */
    public static <T> Result<T> success(String msg, T data) {
        ResultCodeEnum successEnum = ResultCodeEnum.SUCCESS;
        return new Result<>(successEnum.getCode(), msg, data);
    }

    /**
     * 基于枚举的错误响应（最推荐：自动匹配码值+消息）
     */
    public static <T> Result<T> error(ResultCodeEnum resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 基于枚举的错误响应（自定义消息，复用码值）
     */
    public static <T> Result<T> error(ResultCodeEnum resultCode, String customMessage) {
        return new Result<>(resultCode.getCode(), customMessage, null);
    }
}
