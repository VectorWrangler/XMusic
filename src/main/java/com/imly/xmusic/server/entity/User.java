package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.imly.xmusic.server.common.enums.user.LoginType;
import com.imly.xmusic.server.common.enums.user.UserStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("\"user\"")
public class User  implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String avatarUrl;

    private UserStatus status;

    private String email;

    private String qqOpenid;

    private LoginType loginType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registerTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private LocalDateTime lastLoginTime;

    private String banReason;

    private LocalDateTime banEndTime;

    // 非数据库字段 - 用户角色列表
    @TableField(exist = false)
    private List<Role> roles;

    // 非数据库字段 - 用户角色代码列表
    @TableField(exist = false)
    private List<String> roleCodes;

    // 显式声明 getter，供 Kotlin 编译器可见（Lombok @Data 生成的 getter Kotlin 无法识别）
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNickname() { return nickname; }
    public String getAvatarUrl() { return avatarUrl; }
    public UserStatus getStatus() { return status; }
    public String getEmail() { return email; }
    public LocalDateTime getRegisterTime() { return registerTime; }
    public LocalDateTime getLastLoginTime() { return lastLoginTime; }
}