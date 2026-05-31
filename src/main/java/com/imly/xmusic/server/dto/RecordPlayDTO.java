package com.imly.xmusic.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 上报播放记录请求
 */
@Schema(description = "上报播放记录")
public record RecordPlayDTO(
        @NotNull(message = "歌曲ID不能为空")
        @Schema(description = "歌曲ID", example = "123456")
        Long songId,

        @NotNull(message = "播放时长不能为空")
        @Positive(message = "播放时长必须为正数")
        @Schema(description = "实际播放时长（毫秒）", example = "180000")
        Integer playDuration,

        @Schema(description = "播放来源", example = "daily_recommend")
        String source
) {
}
