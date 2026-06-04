package com.imly.xmusic.server.dto.playlist

import jakarta.validation.constraints.NotEmpty

/**
 * 添加歌曲 DTO
 */
data class AddSongsToPlaylistDTO(
    @field:NotEmpty(message = "歌曲ID列表不能为空")
    val songIds: List<Long>
)