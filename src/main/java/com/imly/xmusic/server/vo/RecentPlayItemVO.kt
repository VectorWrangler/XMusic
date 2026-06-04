package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

/**
 * 最近播放列表项
 */
@Schema(description = "最近播放列表项")
data class RecentPlayItemVO(
    @field:Schema(description = "歌曲ID")
    val songId: Long? = null,

    @field:Schema(description = "歌曲名称")
    val songName: String? = null,

    @field:Schema(description = "歌手列表")
    val artists: List<String>? = null,

    @field:Schema(description = "专辑名称")
    val albumName: String? = null,

    @field:Schema(description = "封面URL")
    val coverUrl: String? = null,

    @field:Schema(description = "歌曲总时长（毫秒）")
    val totalDuration: Int? = null,

    @field:Schema(description = "播放进度（毫秒）")
    val progress: Int? = null,

    @field:Schema(description = "累计播放次数")
    val playCount: Int? = null,

    @field:Schema(description = "最近播放时间")
    val playTime: LocalDateTime? = null,

    @field:Schema(description = "播放来源")
    val source: String? = null
)
