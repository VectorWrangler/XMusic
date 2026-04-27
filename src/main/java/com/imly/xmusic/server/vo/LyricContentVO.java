package com.imly.xmusic.server.vo;

import com.imly.xmusic.server.common.enums.music.LyricFormat;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "歌词内容VO")
public record LyricContentVO(
        @Schema(description = "歌词格式: lrc/yrc/txt")
        LyricFormat format,

        @Schema(description = "歌词内容")
        String content
) {
}