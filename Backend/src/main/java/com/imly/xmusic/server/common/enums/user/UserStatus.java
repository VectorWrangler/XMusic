package com.imly.xmusic.server.common.enums.user;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.AllArgsConstructor;
import com.baomidou.mybatisplus.annotation.EnumValue;

@Getter
@AllArgsConstructor
public enum UserStatus {

    NORMAL("normal", "正常"),
    DISABLED("disabled", "禁用"),
    BANNED("banned", "封禁"),
    CANCELLED("cancelled", "注销");

    @EnumValue
    @JsonValue
    private final String code;

    private final String desc;

    public static UserStatus fromCode(String code) {
        for (UserStatus status : UserStatus.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return NORMAL;
    }
}
