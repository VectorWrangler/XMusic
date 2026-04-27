package com.imly.xmusic.server.vo.admin;

import com.imly.xmusic.server.common.enums.role.RoleCode;
import com.imly.xmusic.server.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "角色管理视图对象")
public record RoleVO(
        @Schema(description = "角色唯一标识ID", example = "1001")
        Long id,

        @Schema(description = "角色名称", example = "普通用户")
        String name,

        @Schema(description = "角色代码", example = "user")
        RoleCode code
) {
    public static RoleVO from(Role role) {
        return new RoleVO(
                role.getId(),
                role.getName(),
                role.getCode()
        );
    }
    public static List<RoleVO> from(List<Role> roles) {
        return roles.stream()
                .map(RoleVO::from)
                .toList();
    }
}
