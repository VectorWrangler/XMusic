package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "歌词内容VO")
public record LyricContentVO(

        @Schema(description = "歌词格式: lrc/yrc/txt")
        String format,

        @Schema(description = "歌词内容")
        String content
) {
}
