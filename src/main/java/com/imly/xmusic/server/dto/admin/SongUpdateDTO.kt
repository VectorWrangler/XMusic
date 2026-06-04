package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema

data class SongUpdateDTO(
    @field:Schema(description = "歌曲名称", example = "夜曲")
    val name: String? = null,

    @field:Schema(description = "专辑ID")
    val albumId: Long? = null,

    @field:Schema(description = "音频文件Key")
    val audioKey: String? = null,

    @field:Schema(description = "文件大小（KB）")
    val fileSize: Int? = null,

    @field:Schema(description = "歌曲时长（毫秒）")
    val duration: Int? = null,

    @field:Schema(description = "歌词文件Key")
    val lyricKey: String? = null,

    @field:Schema(description = "歌词格式", example = "lrc")
    val lyricFormat: String? = null,

    @field:Schema(description = "歌词文本")
    val lyricText: String? = null,

    @field:Schema(description = "关联MV ID")
    val mv: Long? = null,

    @field:Schema(description = "艺人ID列表")
    val artistIds: List<Long>? = null
)
