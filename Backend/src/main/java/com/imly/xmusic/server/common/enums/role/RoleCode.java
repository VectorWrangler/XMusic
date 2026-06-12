package com.imly.xmusic.server.common.enums.role;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色代码枚举
 */
@Getter
@AllArgsConstructor
public enum RoleCode {

    USER("user", "普通用户"),
    ADMIN("admin", "管理员");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;

    public static RoleCode fromCode(String code) {
        for (RoleCode role : RoleCode.values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        return USER;
    }
}
