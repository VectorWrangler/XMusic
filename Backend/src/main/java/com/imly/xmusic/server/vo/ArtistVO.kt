package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "艺人公开视图对象")
data class ArtistVO(
    @field:Schema(description = "艺人ID")
    var id: Long? = null,

    @field:Schema(description = "艺人名称")
    var name: String? = null,

    @field:Schema(description = "艺人头像/封面URL")
    var cover: String? = null,

    @field:Schema(description = "多尺寸封面")
    var coverSize: ImageSizeVO? = null,

    @field:Schema(description = "艺人简介")
    var description: String? = null,

    @field:Schema(description = "关联歌曲数量")
    var musicSize: Long? = null,

    @field:Schema(description = "关联专辑数量")
    var albumSize: Long? = null
)
