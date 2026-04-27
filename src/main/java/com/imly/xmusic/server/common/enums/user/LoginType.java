package com.imly.xmusic.server.common.enums.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户登录类型枚举（对应数据库user表的login_type字段）
 */
@Getter
@AllArgsConstructor
public enum LoginType {

    SYSTEM("system", "系统账号登录"),
    QQ("qq", "QQ登录");

    @EnumValue // 标记数据库存储的核心值
    @JsonValue
    private final String code;
    private final String desc;

    public static LoginType fromCode(String code) {
        for (LoginType type : LoginType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return SYSTEM;
    }
}