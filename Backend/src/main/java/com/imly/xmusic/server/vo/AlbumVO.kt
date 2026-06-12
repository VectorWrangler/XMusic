package com.imly.xmusic.server.vo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "专辑公开视图对象")
data class AlbumVO(
    @field:Schema(description = "专辑ID")
    var id: Long? = null,

    @field:Schema(description = "专辑名称")
    var name: String? = null,

    @field:Schema(description = "专辑封面URL")
    var cover: String? = null,

    @field:Schema(description = "多尺寸封面")
    var coverSize: ImageSizeVO? = null,

    @field:Schema(description = "艺人名称（逗号分隔）")
    var artists: String? = null,

    @field:Schema(description = "歌曲数量")
    var count: Long? = null,

    @field:Schema(description = "创建时间（毫秒时间戳）")
    var createTime: Long? = null
)
