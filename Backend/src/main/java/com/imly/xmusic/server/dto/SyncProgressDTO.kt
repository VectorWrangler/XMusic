package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero

/**
 * 同步播放进度请求
 */
@Schema(description = "同步播放进度")
data class SyncProgressDTO(
    @field:NotNull(message = "歌曲ID不能为空")
    @field:Schema(description = "歌曲ID", example = "123456")
    val songId: Long,

    @field:NotNull(message = "播放进度不能为空")
    @field:PositiveOrZero(message = "播放进度不能为负数")
    @field:Schema(description = "播放进度（毫秒）", example = "45000")
    val progress: Int
)
