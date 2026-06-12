package com.imly.xmusic.server.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "歌曲搜索请求参数")
class SongSearchDTO(
    @field:NotBlank(message = "搜索关键词不能为空")
    @field:Schema(description = "搜索关键词", example = "周杰伦")
    var keyword: String = ""
) : PageDTO()
