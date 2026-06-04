package com.imly.xmusic.server.vo.admin

import com.imly.xmusic.server.entity.Artist
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "艺人简单视图对象")
data class ArtistSimpleVO(
    @field:Schema(description = "艺人ID")
    val id: Long? = null,

    @field:Schema(description = "艺人名称")
    val name: String? = null,

    @field:Schema(description = "艺人头像")
    val avatarUrl: String? = null
) {
    companion object {
        @JvmStatic
        fun from(artist: Artist): ArtistSimpleVO = ArtistSimpleVO(
            id = artist.getId(),
            name = artist.getName(),
            avatarUrl = artist.getAvatarUrl()
        )

        @JvmStatic
        fun from(artists: List<Artist>): List<ArtistSimpleVO> =
            artists.map { from(it) }
    }
}
