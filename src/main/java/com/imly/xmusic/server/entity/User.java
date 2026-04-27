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
}