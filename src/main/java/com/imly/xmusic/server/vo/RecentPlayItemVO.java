package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 最近播放列表项
 */
@Schema(description = "最近播放列表项")
public record RecentPlayItemVO(
        @Schema(description = "歌曲ID")
        Long songId,

        @Schema(description = "歌曲名称")
        String songName,

        @Schema(description = "歌手列表")
        List<String> artists,

        @Schema(description = "专辑名称")
        String albumName,

        @Schema(description = "封面URL")
        String coverUrl,

        @Schema(description = "歌曲总时长（毫秒）")
        Integer totalDuration,

        @Schema(description = "播放进度（毫秒）")
        Integer progress,

        @Schema(description = "累计播放次数")
        Integer playCount,

        @Schema(description = "最近播放时间")
        LocalDateTime playTime,

        @Schema(description = "播放来源")
        String source
) {
}
