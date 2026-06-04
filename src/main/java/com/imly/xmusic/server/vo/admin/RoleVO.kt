package com.imly.xmusic.server.vo.admin

import com.imly.xmusic.server.common.enums.role.RoleCode
import com.imly.xmusic.server.entity.Role
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "角色管理视图对象")
data class RoleVO(
    @field:Schema(description = "角色唯一标识ID", example = "1001")
    val id: Long? = null,

    @field:Schema(description = "角色名称", example = "普通用户")
    val name: String? = null,

    @field:Schema(description = "角色代码", example = "user")
    val code: RoleCode? = null
) {
    companion object {
        @JvmStatic
        fun from(role: Role): RoleVO = RoleVO(
            id = role.getId(),
            name = role.getName(),
            code = role.getCode()
        )

        @JvmStatic
        fun from(roles: List<Role>): List<RoleVO> =
            roles.map { from(it) }
    }
}
