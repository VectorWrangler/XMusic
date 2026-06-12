package com.imly.xmusic.server.dto.playlist

import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreatePlaylistDTO(
    @field:NotBlank(message = "歌单名称不能为空")
    @field:Size(min = 1, max = 50, message = "歌单名称长度为1-50字符")
    @field:Schema(description = "歌单名称", example = "我的最爱")
    val name: String,

    @field:Size(max = 200, message = "描述不能超过200字符")
    @field:Schema(description = "歌单描述", example = "收集我喜欢的歌曲")
    val description: String? = null,

    @field:Schema(description = "政策，0：公开，1: 仅自己可见，2: 仅粉丝可见", example = "0")
    val privacy: PlaylistPrivacy? = null
)
