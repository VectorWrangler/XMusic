package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 播放进度项
 */
@Schema(description = "播放进度项")
public record ProgressItemVO(
        @Schema(description = "歌曲ID")
        Long songId,

        @Schema(description = "歌曲名称")
        String songName,

        @Schema(description = "歌手列表")
        List<String> artists,

        @Schema(description = "封面URL")
        String coverUrl,

        @Schema(description = "播放进度（毫秒）")
        Integer progress,

        @Schema(description = "歌曲总时长（毫秒）")
        Integer totalDuration,

        @Schema(description = "最近播放时间")
        LocalDateTime lastPlayTime
) {
}
