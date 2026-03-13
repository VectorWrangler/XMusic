package io.github.vector_wrangler.xmusic_server.common.enums.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRoleEnum {

    USER("user", "普通用户"),
    ADMIN("admin", "管理员");

    @EnumValue
    private final String value;
    private final String desc;

    public static UserRoleEnum getByValue(String value) {
        for (UserRoleEnum role : UserRoleEnum.values()) {
            if (role.getValue().equals(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("无效的用户角色值：" + value);
    }
}