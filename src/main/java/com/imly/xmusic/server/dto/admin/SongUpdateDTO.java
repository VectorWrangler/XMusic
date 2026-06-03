package com.imly.xmusic.server.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record SongUpdateDTO(
        @Schema(description = "歌曲名称", example = "夜曲")
        String name,

        @Schema(description = "专辑ID")
        Long albumId,

        @Schema(description = "音频文件Key")
        String audioKey,

        @Schema(description = "文件大小（KB）")
        Integer fileSize,

        @Schema(description = "歌曲时长（毫秒）")
        Integer duration,

        @Schema(description = "歌词文件Key")
        String lyricKey,

        @Schema(description = "歌词格式", example = "lrc")
        String lyricFormat,

        @Schema(description = "歌词文本")
        String lyricText,

        @Schema(description = "关联MV ID")
        Long mv,

        @Schema(description = "艺人ID列表")
        List<Long> artistIds
) {
}
