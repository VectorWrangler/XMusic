package com.imly.xmusic.server.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "文件验证响应")
public record FileVerifyResponse(
        @Schema(description = "文件是否存在")
        Boolean exists,
        @Schema(description = "文件大小(KB)")
        Long fileSize,

        @Schema(description = "内容类型")
        String contentType,

        @Schema(description = "最后修改时间")
        Instant lastModified
) {
}
