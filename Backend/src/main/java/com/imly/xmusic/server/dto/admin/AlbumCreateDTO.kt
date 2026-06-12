package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

data class AlbumCreateDTO(
    @field:NotBlank(message = "专辑名称不能为空")
    @field:Schema(description = "专辑名称", example = "依然范特西")
    val name: String,

    @field:Schema(description = "专辑封面文件Key")
    val coverUrl: String? = null,

    @field:Schema(description = "艺人ID列表")
    val artistIds: List<Long>? = null
)
