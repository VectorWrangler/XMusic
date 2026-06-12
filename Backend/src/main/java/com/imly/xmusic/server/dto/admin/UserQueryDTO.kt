package com.imly.xmusic.server.dto.admin

import com.imly.xmusic.server.dto.PageDTO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "用户查询请求")
class UserQueryDTO(
    @field:Schema(description = "用户名")
    var username: String? = null,

    @field:Schema(description = "昵称")
    var nickname: String? = null,

    @field:Schema(description = "邮箱")
    var email: String? = null,

    @field:Schema(description = "用户状态")
    var status: String? = null
) : PageDTO()
