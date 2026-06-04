package com.imly.xmusic.server.vo.admin

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "歌曲响应VO")
data class SongAdminVO(
    @field:Schema(description = "歌曲ID")
    var id: Long? = null,

    @field:Schema(description = "歌曲名称")
    var name: String? = null,

    @field:Schema(description = "所属专辑ID")
    var albumId: Long? = null,

    @field:Schema(description = "所属专辑名称")
    var albumName: String? = null,

    @field:Schema(description = "艺人列表")
    var artists: List<ArtistSimpleVO>? = null,

    @field:Schema(description = "音频文件Key")
    var audioKey: String? = null,

    @field:Schema(description = "音频文件URL")
    var audioUrl: String? = null,

    @field:Schema(description = "文件大小(KB)")
    var fileSize: Int? = null,

    @field:Schema(description = "歌曲时长(毫秒)")
    var duration: Int? = null,

    @field:Schema(description = "关联MV ID")
    var mv: Long? = null,

    @field:Schema(description = "播放次数")
    var playCount: Int? = null,

    @field:Schema(description = "创建时间")
    var createTime: LocalDateTime? = null,

    @field:Schema(description = "更新时间")
    var updateTime: LocalDateTime? = null
)
