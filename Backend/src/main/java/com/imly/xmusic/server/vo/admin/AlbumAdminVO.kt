package com.imly.xmusic.server.vo.admin

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "专辑管理视图对象")
data class AlbumAdminVO(
    @field:Schema(description = "专辑ID")
    var id: Long? = null,

    @field:Schema(description = "专辑名称")
    var name: String? = null,

    @field:Schema(description = "专辑封面URL")
    var coverUrl: String? = null,

    @field:Schema(description = "艺人列表")
    var artists: List<ArtistSimpleVO>? = null,

    @field:Schema(description = "创建时间")
    var createTime: LocalDateTime? = null
)
