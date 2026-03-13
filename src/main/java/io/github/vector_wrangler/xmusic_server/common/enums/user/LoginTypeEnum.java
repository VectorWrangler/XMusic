package io.github.vector_wrangler.xmusic_server.common.enums.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户登录类型枚举（对应数据库user表的login_type字段）
 */
@Getter
@AllArgsConstructor
public enum LoginTypeEnum {

    SYSTEM("system", "系统账号登录"),
    QQ("qq", "QQ登录");

    @EnumValue // 标记数据库存储的核心值
    private final String value;
    private final String desc;

    /**
     * 根据数据库存储值获取枚举
     *
     * @param value 数据库中的登录类型值（如"system"或"qq"）
     * @return 对应的枚举项
     */
    public static LoginTypeEnum getByValue(String value) {
        for (LoginTypeEnum type : LoginTypeEnum.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的用户登录类型值：" + value);
    }
}