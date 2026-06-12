package com.imly.xmusic.server.vo.admin

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "艺人管理视图对象")
data class ArtistAdminVO(
    @field:Schema(description = "艺人ID")
    var id: Long? = null,

    @field:Schema(description = "艺人名称")
    var name: String? = null,

    @field:Schema(description = "艺人头像URL")
    var avatarUrl: String? = null,

    @field:Schema(description = "艺人简介")
    var intro: String? = null,

    @field:Schema(description = "创建时间")
    var createTime: LocalDateTime? = null
)
