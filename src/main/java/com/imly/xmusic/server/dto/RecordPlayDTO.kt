package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

/**
 * 上报播放记录请求
 */
@Schema(description = "上报播放记录")
data class RecordPlayDTO(
    @field:NotNull(message = "歌曲ID不能为空")
    @field:Schema(description = "歌曲ID", example = "123456")
    val songId: Long,

    @field:NotNull(message = "播放时长不能为空")
    @field:Positive(message = "播放时长必须为正数")
    @field:Schema(description = "实际播放时长（毫秒）", example = "180000")
    val playDuration: Int,

    @field:Schema(description = "播放来源", example = "daily_recommend")
    val source: String? = null
)
