package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

@Schema(description = "分页请求参数")
open class PageDTO(
    @field:NotNull(message = "页码不能为空")
    @field:Min(value = 1, message = "页码最小为1")
    @field:Schema(description = "页码", example = "1")
    var current: Long = 1L,

    @field:NotNull(message = "每页大小不能为空")
    @field:Min(value = 1, message = "每页大小最小为1")
    @field:Max(value = 100, message = "每页大小最大为100")
    @field:Schema(description = "每页大小", example = "10")
    var size: Long = 10L,

    @field:Schema(description = "排序字段", example = "id")
    var orderBy: String? = null,

    @field:Schema(description = "排序方式", example = "desc")
    var orderDirection: String? = "desc"
)
