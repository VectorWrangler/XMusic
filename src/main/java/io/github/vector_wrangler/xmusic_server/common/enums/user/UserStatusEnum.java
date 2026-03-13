package io.github.vector_wrangler.xmusic_server.common.enums.user;

import lombok.Getter;
import lombok.AllArgsConstructor;
import com.baomidou.mybatisplus.annotation.EnumValue;

@Getter
@AllArgsConstructor
public enum UserStatusEnum {

    NORMAL("normal", "正常"),
    DISABLED("disabled", "禁用"),
    BANNED("banned", "封禁"),
    CANCELLED("cancelled", "注销");

    @EnumValue
    private final String value;

    private final String desc;

    public static UserStatusEnum getByValue(String value) {
        for (UserStatusEnum status : UserStatusEnum.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的用户状态值：" + value);
    }
}
