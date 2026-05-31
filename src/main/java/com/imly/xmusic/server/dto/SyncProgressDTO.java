package com.imly.xmusic.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * 同步播放进度请求
 */
@Schema(description = "同步播放进度")
public record SyncProgressDTO(
        @NotNull(message = "歌曲ID不能为空")
        @Schema(description = "歌曲ID", example = "123456")
        Long songId,

        @NotNull(message = "播放进度不能为空")
        @PositiveOrZero(message = "播放进度不能为负数")
        @Schema(description = "播放进度（毫秒）", example = "45000")
        Integer progress
) {
}
