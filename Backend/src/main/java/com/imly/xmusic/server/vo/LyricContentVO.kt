package com.imly.xmusic.server.vo

import com.imly.xmusic.server.common.enums.music.LyricFormat
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "歌词内容VO")
data class LyricContentVO(
    @field:Schema(description = "歌词格式: lrc/yrc/txt")
    val format: LyricFormat? = null,

    @field:Schema(description = "歌词内容")
    val content: String? = null
)
