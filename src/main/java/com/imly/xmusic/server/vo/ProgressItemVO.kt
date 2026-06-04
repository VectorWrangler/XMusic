package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

/**
 * 播放进度项
 */
@Schema(description = "播放进度项")
data class ProgressItemVO(
    @field:Schema(description = "歌曲ID")
    val songId: Long? = null,

    @field:Schema(description = "歌曲名称")
    val songName: String? = null,

    @field:Schema(description = "歌手列表")
    val artists: List<String>? = null,

    @field:Schema(description = "封面URL")
    val coverUrl: String? = null,

    @field:Schema(description = "播放进度（毫秒）")
    val progress: Int? = null,

    @field:Schema(description = "歌曲总时长（毫秒）")
    val totalDuration: Int? = null,

    @field:Schema(description = "最近播放时间")
    val lastPlayTime: LocalDateTime? = null
)
