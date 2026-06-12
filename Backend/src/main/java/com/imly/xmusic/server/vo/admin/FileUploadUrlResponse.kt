package com.imly.xmusic.server.vo.admin

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "文件上传Url响应")
data class FileUploadUrlResponse(
    @field:Schema(description = "保存到数据库")
    val fileKey: String,

    @field:Schema(description = "预签名上传URL")
    val uploadUrl: String,

    @field:Schema(description = "文件访问URL（预签名）")
    val accessUrl: String,

    @field:Schema(description = "过期时间（秒）")
    val expiresIn: Long
)
