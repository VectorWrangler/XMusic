package com.imly.xmusic.server.vo.admin

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(description = "文件验证响应")
data class FileVerifyResponse(
    @field:Schema(description = "文件是否存在")
    val exists: Boolean? = null,

    @field:Schema(description = "文件大小(KB)")
    val fileSize: Long? = null,

    @field:Schema(description = "内容类型")
    val contentType: String? = null,

    @field:Schema(description = "最后修改时间")
    val lastModified: Instant? = null
)
