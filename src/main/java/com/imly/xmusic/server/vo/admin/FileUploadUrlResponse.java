package com.imly.xmusic.server.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "文件上传Url响应")
public record FileUploadUrlResponse(
        @Schema(description = "保存到数据库")
        String fileKey,

        @Schema(description = "预签名上传URL")
        String uploadUrl,

        @Schema(description = "文件访问URL（预签名）")
        String accessUrl,

        @Schema(description = "过期时间（秒）")
        Long expiresIn

) {
}
