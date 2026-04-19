package com.imly.xmusic.server.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "分页请求参数")
public class PageDTO {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小为1")
    @Schema(description = "页码", example = "1")
    private Long current = 1L;

    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小最小为1")
    @Max(value = 100, message = "每页大小最大为100")
    @Schema(description = "每页大小", example = "10")
    private Long size = 10L;

    @Schema(description = "排序字段", example = "id")
    private String orderBy;

    @Schema(description = "排序方式", example = "desc")
    private String orderDirection = "desc";
}