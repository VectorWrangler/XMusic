package com.imly.xmusic.server.vo.admin

import com.imly.xmusic.server.common.enums.user.UserStatus
import com.imly.xmusic.server.entity.User
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "用户管理视图对象")
data class UserVO(
    @field:Schema(description = "用户唯一标识ID", example = "1001")
    val id: Long? = null,

    @field:Schema(description = "用户登录名", example = "xmusic_1001")
    val username: String? = null,

    @field:Schema(description = "用户昵称", example = "音乐爱好者")
    val nickname: String? = null,

    @field:Schema(description = "用户头像URL", example = "https://xmusic.com/avatar/default.jpg")
    val avatarUrl: String? = null,

    @field:Schema(description = "用户状态")
    val status: UserStatus? = null,

    @field:Schema(description = "用户邮箱", example = "123@a.com")
    val email: String? = null,

    @field:Schema(description = "用户角色列表", example = "[\"user\"]")
    val roleCodes: List<String>? = null,

    @field:Schema(description = "用户注册时间", example = "2020-01-15 10:30:00")
    val registerTime: LocalDateTime? = null,

    @field:Schema(description = "最后登录时间", example = "2024-01-15 10:30:00")
    val lastLoginTime: LocalDateTime? = null
) {
    companion object {
        @JvmStatic
        fun from(user: User): UserVO = UserVO(
            id = user.getId(),
            username = user.getUsername(),
            nickname = user.getNickname(),
            avatarUrl = user.getAvatarUrl(),
            status = user.getStatus(),
            email = user.getEmail(),
            roleCodes = emptyList(),
            registerTime = user.getRegisterTime(),
            lastLoginTime = user.getLastLoginTime()
        )

        @JvmStatic
        fun fromWithRoles(user: User, roleCodes: List<String>): UserVO = UserVO(
            id = user.getId(),
            username = user.getUsername(),
            nickname = user.getNickname(),
            avatarUrl = user.getAvatarUrl(),
            status = user.getStatus(),
            email = user.getEmail(),
            roleCodes = roleCodes,
            registerTime = user.getRegisterTime(),
            lastLoginTime = user.getLastLoginTime()
        )

        @JvmStatic
        fun from(users: List<User>): List<UserVO> =
            users.map { from(it) }
    }
}
