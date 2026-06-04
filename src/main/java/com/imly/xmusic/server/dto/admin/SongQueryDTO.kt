package com.imly.xmusic.server.dto.admin

import com.imly.xmusic.server.dto.PageDTO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "歌曲查询请求")
class SongQueryDTO(
    @field:Schema(description = "歌曲名称")
    var name: String? = null,

    @field:Schema(description = "艺人ID")
    var artistId: Long? = null,

    @field:Schema(description = "专辑ID")
    var albumId: Long? = null,

    @field:Schema(description = "关键词（搜索歌名、歌词）")
    var keyword: String? = null
) : PageDTO()
