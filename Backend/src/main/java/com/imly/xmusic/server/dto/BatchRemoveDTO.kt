package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size

/**
 * 批量移除最近播放记录请求
 */
@Schema(description = "批量移除最近播放记录")
data class BatchRemoveDTO(
    @field:NotEmpty(message = "歌曲ID列表不能为空")
    @field:Size(max = 100, message = "单次最多移除100条记录")
    @field:Schema(description = "歌曲ID列表", example = "[123456, 789012]")
    val songIds: List<Long>
)
