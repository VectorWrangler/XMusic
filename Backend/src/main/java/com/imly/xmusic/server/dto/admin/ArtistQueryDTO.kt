package com.imly.xmusic.server.dto.admin

import com.imly.xmusic.server.dto.PageDTO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "艺人查询请求")
class ArtistQueryDTO(
    @field:Schema(description = "艺人名称")
    var name: String? = null
) : PageDTO()
