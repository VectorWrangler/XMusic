package com.imly.xmusic.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 批量移除最近播放记录请求
 */
@Schema(description = "批量移除最近播放记录")
public record BatchRemoveDTO(
        @NotEmpty(message = "歌曲ID列表不能为空")
        @Size(max = 100, message = "单次最多移除100条记录")
        @Schema(description = "歌曲ID列表", example = "[123456, 789012]")
        List<Long> songIds
) {
}
