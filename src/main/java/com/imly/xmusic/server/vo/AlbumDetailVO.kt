package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "专辑详情视图对象（含歌曲列表）")
data class AlbumDetailVO(
    @field:Schema(description = "专辑ID")
    var id: Long? = null,

    @field:Schema(description = "专辑名称")
    var name: String? = null,

    @field:Schema(description = "专辑封面URL")
    var cover: String? = null,

    @field:Schema(description = "多尺寸封面")
    var coverSize: ImageSizeVO? = null,

    @field:Schema(description = "艺人名称（斜杠分隔）")
    var artists: String? = null,

    @field:Schema(description = "包含歌曲数")
    var count: Long? = null,

    @field:Schema(description = "创建时间（毫秒时间戳）")
    var createTime: Long? = null,

    @field:Schema(description = "专辑歌曲列表")
    var tracks: List<SongVO>? = null
)
