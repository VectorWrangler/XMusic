package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "歌曲歌词VO")
public record SongLyricVO (

        @Schema(description = "原文歌词")
        LyricContentVO original,

        @Schema(description = "翻译歌词")
        LyricContentVO translated
) {
}
