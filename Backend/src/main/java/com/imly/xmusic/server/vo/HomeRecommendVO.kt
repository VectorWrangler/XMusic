package com.imly.xmusic.server.vo

import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "首页推荐歌单分组")
data class HomePlaylistSection(
    @field:Schema(description = "分组名称")
    val name: String? = null,

    @field:Schema(description = "歌单列表")
    val list: List<PlaylistDetailVO>? = null
)

@Schema(description = "首页推荐艺人分组")
data class HomeArtistSection(
    @field:Schema(description = "分组名称")
    val name: String? = null,

    @field:Schema(description = "艺人列表")
    val list: List<ArtistVO>? = null
)

@Schema(description = "首页推荐专辑分组")
data class HomeAlbumSection(
    @field:Schema(description = "分组名称")
    val name: String? = null,

    @field:Schema(description = "专辑列表")
    val list: List<AlbumVO>? = null
)

@Schema(description = "首页统一推荐响应")
data class HomeRecommendVO(
    @field:Schema(description = "歌单推荐")
    var playlist: HomePlaylistSection? = null,

    @field:Schema(description = "歌手推荐")
    var artist: HomeArtistSection? = null,

    @field:Schema(description = "新碟上架")
    var album: HomeAlbumSection? = null,

    @field:Schema(description = "系统推荐歌单（精选/流行/民谣/电音/国风）")
    var systemPlaylist: HomePlaylistSection? = null
)
