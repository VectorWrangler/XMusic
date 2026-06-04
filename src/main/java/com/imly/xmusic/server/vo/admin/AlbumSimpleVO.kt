package com.imly.xmusic.server.vo.admin

import com.imly.xmusic.server.entity.Album
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "专辑简单视图对象")
data class AlbumSimpleVO(
    @field:Schema(description = "专辑ID")
    val id: Long? = null,

    @field:Schema(description = "专辑名称")
    val name: String? = null,

    @field:Schema(description = "专辑封面")
    val coverUrl: String? = null
) {
    companion object {
        @JvmStatic
        fun from(album: Album): AlbumSimpleVO = AlbumSimpleVO(
            id = album.getId(),
            name = album.getName(),
            coverUrl = album.getCoverUrl()
        )
    }
}
