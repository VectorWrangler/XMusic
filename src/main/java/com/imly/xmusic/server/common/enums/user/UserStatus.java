package com.imly.xmusic.server.common.enums.user;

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
    private final String value;

    private final String desc;

    public static UserStatus getByValue(String value) {
        for (UserStatus status : UserStatus.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的用户状态值：" + value);
    }
}
