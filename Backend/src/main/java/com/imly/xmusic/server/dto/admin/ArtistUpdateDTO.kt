package com.imly.xmusic.server.dto.admin

import io.swagger.v3.oas.annotations.media.Schema

data class ArtistUpdateDTO(
    @field:Schema(description = "艺人名称", example = "周杰伦")
    val name: String? = null,

    @field:Schema(description = "艺人头像文件Key")
    val avatarUrl: String? = null,

    @field:Schema(description = "艺人简介")
    val intro: String? = null
)
