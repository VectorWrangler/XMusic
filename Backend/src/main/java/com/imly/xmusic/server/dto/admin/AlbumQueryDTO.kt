package com.imly.xmusic.server.dto.admin

import com.imly.xmusic.server.dto.PageDTO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "专辑查询请求")
class AlbumQueryDTO(
    @field:Schema(description = "专辑名称")
    var name: String? = null
) : PageDTO()
