package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "歌曲歌词VO")
data class SongLyricVO(
    @field:Schema(description = "原文歌词")
    val original: LyricContentVO? = null,

    @field:Schema(description = "翻译歌词")
    val translated: LyricContentVO? = null
)
