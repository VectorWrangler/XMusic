package io.github.vector_wrangler.xmusic_server.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 验证码类型枚举
 */
@Getter
public enum VerifyCodeTypeEnum {

    REGISTER("注册", "用户注册验证码"),
    LOGIN("登录", "用户登录验证码"),
    SET_PASSWORD("设置密码", "设置密码验证码"),
    RESET_PASSWORD("重置密码", "重置密码验证码");

    /**
     * 业务名称（用于显示）
     */
    private final String businessName;

    /**
     * 描述信息（用于邮件/短信内容）
     */
    private final String description;

    VerifyCodeTypeEnum(String businessName, String description) {
        this.businessName = businessName;
        this.description = description;
    }

    VerifyCodeTypeEnum(String description) {
        this.businessName = description;
        this.description = description + "验证码";
    }

    /**
     * 根据字符串获取枚举
     */
    @JsonCreator
    public static VerifyCodeTypeEnum fromString(String type) {
        if (type == null) return null;
        // 支持英文名称匹配（REGISTER、LOGIN等）
        for (VerifyCodeTypeEnum value : VerifyCodeTypeEnum.values()) {
            if (value.name().equalsIgnoreCase(type)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的验证码类型: " + type);
    }

    /**
     * 序列化时返回的值（可选）
     */
    @JsonValue
    public String toValue() {
        return this.name();
    }

    /**
     * 获取邮件标题
     */
    public String getMailTitle() {
        return "XMusic " + businessName + "验证码";
    }

    /**
     * 获取邮件内容提示
     */
    public String getMailHint() {
        return String.format("您正在进行%s操作，验证码为：", businessName);
    }

    @Override
    public String toString() {
        return businessName;
    }
}
